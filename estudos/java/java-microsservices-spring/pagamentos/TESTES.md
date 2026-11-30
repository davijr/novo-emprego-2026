# Guia: testes unitários e de integração no projeto `pagamentos` (100% de cobertura)

Stack: Spring Boot 4.2, Java 25, Maven, JUnit 5, Mockito, MockMvc, JaCoCo.

## Conceitos (2 minutos)

| Tipo | O que testa | Ferramentas | Sobe o Spring? | Velocidade |
|---|---|---|---|---|
| Unitário | 1 classe isolada (ex.: `PagamentoService`) | JUnit 5 + Mockito | Não | Muito rápido |
| Fatiado (slice) | 1 camada (Controller ou Repository) | `@WebMvcTest`, `@DataJpaTest` | Parcial | Rápido |
| Integração | Fluxo completo HTTP → Service → banco | `@SpringBootTest` + MockMvc + H2 | Sim | Mais lento |

Pirâmide: muitos unitários, alguns slices, poucos de integração.

## Boas práticas (siga sempre)

- Padrão **AAA**: Arrange (prepara), Act (executa), Assert (verifica).
- Nome do método diz o cenário: `obterPorId_quandoNaoExiste_lancaEntityNotFound`.
- 1 comportamento por teste; testes independentes (sem ordem).
- Mock apenas dependências externas (repository, mapper); nunca a classe testada.
- Teste caminho feliz **e** caminhos de erro/validação.
- Sem acesso ao MySQL real nos testes (use H2).
- 100% de cobertura é meta de **linhas/branches úteis**, não de assertivas vazias: todo teste precisa de `assert`.

---

## Etapa 1 — Dependências no `pom.xml`

Já existem os starters `*-test` (JUnit, Mockito, MockMvc, AssertJ). Falta o **H2** (banco em memória) e o **JaCoCo**.

Em `<dependencies>`:

```xml
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
</dependency>
```

Em `<build><plugins>`:

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.13</version> <!-- use a versão mais recente (Java 25 exige JaCoCo recente) -->
    <configuration>
        <excludes>
            <exclude>**/PagamentosApplication.class</exclude>
        </excludes>
    </configuration>
    <executions>
        <execution>
            <goals><goal>prepare-agent</goal></goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>verify</phase>
            <goals><goal>report</goal></goals>
        </execution>
        <execution>
            <id>check</id>
            <phase>verify</phase>
            <goals><goal>check</goal></goals>
            <configuration>
                <rules>
                    <rule>
                        <element>BUNDLE</element>
                        <limits>
                            <limit>
                                <counter>LINE</counter>
                                <value>COVEREDRATIO</value>
                                <minimum>1.00</minimum>
                            </limit>
                            <limit>
                                <counter>BRANCH</counter>
                                <value>COVEREDRATIO</value>
                                <minimum>1.00</minimum>
                            </limit>
                        </limits>
                    </rule>
                </rules>
            </configuration>
        </execution>
    </executions>
</plugin>
```

`check` quebra o build se a cobertura for < 100%.

## Etapa 2 — Ignorar código gerado pelo Lombok

Crie `lombok.config` na raiz do projeto (ao lado do `pom.xml`):

```
lombok.addLombokGeneratedAnnotation = true
```

JaCoCo passa a ignorar getters/setters/construtores gerados (senão a cobertura nunca chega a 100%).

## Etapa 3 — Configuração do ambiente de teste

Crie `src/test/resources/application.properties`:

```properties
spring.datasource.url=jdbc:h2:mem:pagamentos;MODE=MySQL;DB_CLOSE_DELAY=-1
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.hibernate.ddl-auto=create-drop
spring.flyway.enabled=false
```

Os testes usam H2 em memória, sem tocar no MySQL.

## Etapa 4 — Estrutura de pastas

Espelhe o pacote de produção em `src/test/java/br/com/alurafood/pagamentos/`:

```
controller/PagamentoControllerTest.java      (slice: @WebMvcTest)
service/PagamentoServiceTest.java            (unitário: Mockito)
repository/PagamentoRepositoryTest.java      (slice: @DataJpaTest)
integracao/PagamentoIntegracaoTest.java      (@SpringBootTest)
PagamentosApplicationTests.java              (já existe: contextLoads)
```

## Etapa 5 — Teste unitário do Service

`PagamentoServiceTest.java`:

```java
@ExtendWith(MockitoExtension.class)
class PagamentoServiceTest {

    @Mock PagamentoRepository repository;
    @Mock ModelMapper modelMapper;
    @InjectMocks PagamentoService service;

    @Test
    void obterPorId_quandoExiste_retornaDto() {
        Pagamento entidade = new Pagamento();
        PagamentoDTO dto = new PagamentoDTO();
        when(repository.findById(1L)).thenReturn(Optional.of(entidade));
        when(modelMapper.map(entidade, PagamentoDTO.class)).thenReturn(dto);

        PagamentoDTO resultado = service.obterPorId(1L);

        assertThat(resultado).isSameAs(dto);
    }

    @Test
    void obterPorId_quandoNaoExiste_lancaEntityNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.obterPorId(99L));
    }

    @Test
    void criar_definePagamentoComoCriadoESalva() {
        PagamentoDTO entrada = new PagamentoDTO();
        Pagamento entidade = new Pagamento();
        when(modelMapper.map(entrada, Pagamento.class)).thenReturn(entidade);
        when(repository.save(entidade)).thenReturn(entidade);
        when(modelMapper.map(entidade, PagamentoDTO.class)).thenReturn(new PagamentoDTO());

        service.criar(entrada);

        assertThat(entidade.getStatus()).isEqualTo(StatusEnum.CRIADO);
        verify(repository).save(entidade);
    }

    // Complete: obterTodos (Page), atualizar e excluir (verify deleteById).
}
```

Imports principais: `org.mockito.junit.jupiter.MockitoExtension`, `org.mockito.Mockito.*`, `org.assertj.core.api.Assertions.assertThat`, `org.junit.jupiter.api.Assertions.assertThrows`.

## Etapa 6 — Teste do Controller (slice)

`PagamentoControllerTest.java` — sobe só a camada web, com o Service simulado:

```java
@WebMvcTest(PagamentoController.class)
class PagamentoControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean PagamentoService service;   // Spring Boot 4: substitui o antigo @MockBean

    @Test
    void obterPorId_retorna200() throws Exception {
        PagamentoDTO dto = new PagamentoDTO();
        dto.setId(1L);
        when(service.obterPorId(1L)).thenReturn(dto);

        mockMvc.perform(get("/pagamentos/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void criar_comBodyInvalido_retorna400() throws Exception {
        mockMvc.perform(post("/pagamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
               .andExpect(status().isBadRequest());
    }

    @Test
    void excluir_retorna204() throws Exception {
        mockMvc.perform(delete("/pagamentos/1"))
               .andExpect(status().isNoContent());
    }
}
```

> Em Spring Boot 4 os pacotes das anotações de teste mudaram (ex.: `@WebMvcTest` em `org.springframework.boot.webmvc.test.autoconfigure`, `@DataJpaTest` em `org.springframework.boot.data.jpa.test.autoconfigure`). Deixe a IDE importar e confira.

## Etapa 7 — Teste do Repository (slice)

`PagamentoRepositoryTest.java`:

```java
@DataJpaTest
class PagamentoRepositoryTest {

    @Autowired PagamentoRepository repository;

    @Test
    void salvar_e_buscarPorId() {
        Pagamento p = new Pagamento();
        p.setValor(new BigDecimal("10.00"));
        p.setNome("Fulano");
        p.setNumero("1234");
        p.setExpiracao("12/2030");
        p.setCodigo("123");
        p.setStatus(StatusEnum.CRIADO);
        p.setPedidoId(1L);
        p.setFormaDePagamentoId(1L);

        Pagamento salvo = repository.save(p);

        assertThat(repository.findById(salvo.getId())).isPresent();
    }
}
```

Como o repository só estende `JpaRepository` (sem métodos próprios), este teste é opcional para a cobertura, mas ensina o fluxo e valida o mapeamento da entidade.

## Etapa 8 — Teste de integração (fluxo completo)

`PagamentoIntegracaoTest.java` — Spring inteiro + H2 + HTTP simulado:

```java
@SpringBootTest
@AutoConfigureMockMvc
class PagamentoIntegracaoTest {

    @Autowired MockMvc mockMvc;

    @Test
    void criarEBuscarPagamento() throws Exception {
        String json = """
            {"valor":10.00,"nome":"Fulano","numero":"1234","expiracao":"12/2030",
             "codigo":"123","pedidoId":1,"formaDePagamentoId":1}
            """;

        mockMvc.perform(post("/pagamentos")
                .contentType(MediaType.APPLICATION_JSON).content(json))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.status").value("CRIADO"));

        mockMvc.perform(get("/pagamentos"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.content").isNotEmpty());
    }
}
```

Se `@AutoConfigureMockMvc` não resolver, o pacote também mudou no Boot 4: importe pela IDE.

## Etapa 9 — Rodar e medir

```powershell
./mvnw clean verify
```

Relatório HTML: `target/site/jacoco/index.html`. Verde = coberto, amarelo = branch parcial, vermelho = não coberto.

Se o build falhar com `Rule violated`, abra o relatório, veja as linhas vermelhas e escreva o teste que cobre aquele caminho.

## Etapa 10 — Cobrir o que falta (checklist para 100%)

- [ ] Service: `obterTodos`, `obterPorId` (existe / não existe), `criar`, `atualizar`, `excluir`.
- [ ] Controller: GET lista, GET por id, POST válido e inválido, PUT, DELETE.
- [ ] Todo `if`/`orElseThrow`/lambda tem teste para cada lado.
- [ ] `StatusEnum` (enum): cobertura vem automática ao usar `CRIADO`; se ficar vermelho, chame `StatusEnum.values()`.
- [ ] `PagamentosApplication`: já excluída no JaCoCo (etapa 1); `contextLoads` continua valendo.

## Atenção: bugs no código atual que os testes vão revelar

1. `PagamentoController.atualizar`: `@PutMapping` sem `"/{id}"` — `@PathVariable id` nunca é resolvido (PUT retorna erro). Corrija para `@PutMapping("/{id}")`.
2. `PagamentoController.criar`: `uriBuilder.path("")` não inclui `/pagamentos/{id}`; o `Location` fica errado. Corrija para `path("/pagamentos/{id}")`.
3. `obterPorId`/`excluir` com `EntityNotFoundException` sem handler retornam 500. Boa prática: criar `@RestControllerAdvice` que devolve 404 (e testá-lo também).
4. `PagamentoDTO` não tem validações (`@NotNull` etc.), então `@Valid` não barra `{}`. O teste de 400 da etapa 6 só passará depois de adicionar anotações ao DTO.

Ao corrigir, escreva o teste **antes** (TDD): ele falha (vermelho), você corrige (verde).

## Próximos passos (depois de dominar o básico)

- Trocar H2 por **Testcontainers + MySQL** para testar com o banco real e as migrations Flyway.
- Rodar `./mvnw verify` no CI para barrar PR com cobertura abaixo de 100%.
- Usar `@ParameterizedTest` para reduzir testes repetitivos de validação.
