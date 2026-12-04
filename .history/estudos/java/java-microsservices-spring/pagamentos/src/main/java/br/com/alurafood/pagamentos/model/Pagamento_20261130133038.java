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

    
    private BigDecimal valor;
    private String nome;
    private String numero;
    private String expiracao;
    private String codigo;
    private Status status;
    private Long pedidoId;
    private Long formaDePagamentoId;
}
