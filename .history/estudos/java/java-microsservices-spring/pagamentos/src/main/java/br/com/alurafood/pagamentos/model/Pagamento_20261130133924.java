package main.java.br.com.alurafood.pagamentos.model;

import java.math.BigDecimal;

@Entity // JPA, para fazer o bing com o banco =)
@Table(name = "pagamentos")
@Getter // lombok
@Setter // lombok
@AllArgsConstructor // lombok
@NoArgsConstructor // lombok
public class Pagamento {

    @Id
    @GaneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Positive
    @Column(nullable = false)
    private BigDecimal valor;

    @NotBlank
    @Size(max = 100)
    private String nome;

    @NotBlank
    @Size(max = 19)
    private String numero;

    @NotBlank
    @Size(max = 7)
    private String expiracao;

    @NotBlank
    @Size(min = 3, max = 3)
    private String codigo;

    @NotNull
    @Enumerated(EnumType.STRING)
    private Status status;

    @NotNull
    private Long pedidoId;

    @NotNull
    private Long formaDePagamentoId;
}
