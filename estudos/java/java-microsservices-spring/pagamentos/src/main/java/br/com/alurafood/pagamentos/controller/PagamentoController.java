package br.com.alurafood.pagamentos.controller;

import java.net.URI;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import br.com.alurafood.pagamentos.dto.FiltroPagamentoDTO;
import br.com.alurafood.pagamentos.dto.PagamentoDTO;
import br.com.alurafood.pagamentos.dto.StatusDTO;
import br.com.alurafood.pagamentos.service.PagamentoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@RestController 
@RequestMapping("/pagamentos")
public class PagamentoController {

    @Autowired 
    private PagamentoService service;

    @GetMapping 
    public Page<PagamentoDTO> obterTodos(@PageableDefault(size = 10) Pageable paginacao) {
        return this.service.obterTodos(paginacao);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PagamentoDTO> obterPorId(@PathVariable @NotNull Long id) {
        PagamentoDTO dto = this.service.obterPorId(id);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<PagamentoDTO> criar( @RequestBody @Valid PagamentoDTO dto, UriComponentsBuilder uriBuilder) {
        PagamentoDTO response = this.service.criar(dto);
        
        // pelo que entendi, essa linha monta uma URL completa para confirmar para o usuário que o pagamento foi criado
        URI endereco = uriBuilder.path("").buildAndExpand(response.getId()).toUri();

        return ResponseEntity.created(endereco).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PagamentoDTO> atualizar(@PathVariable @NotNull Long id, @RequestBody @Valid PagamentoDTO dto) {
        dto.setId(id);
        PagamentoDTO response = this.service.atualizar(dto);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PagamentoDTO> atualizarStatus(@PathVariable @NotNull Long id, @RequestBody @Valid StatusDTO dto) {
        return ResponseEntity.ok(this.service.atualizarStatus(id, dto.status()));
    }

    // HTTP QUERY (RFC 10008): busca idempotente com corpo; Spring Framework 7.1+
    /*@RequestMapping(method = RequestMethod.QUERY, path = "/busca")
    public Page<PagamentoDTO> buscar(@RequestBody @Valid FiltroPagamentoDTO filtro, @PageableDefault(size = 10) Pageable paginacao) {
        return this.service.buscarPorStatusEFormaDePagamento(filtro.status(), filtro.formaDePagamentoId(), paginacao);
    }*/

    @DeleteMapping("/{id}")
    public ResponseEntity<PagamentoDTO> excluir(@PathVariable @NotNull Long id) {
        this.service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/confirmar")
    @CircuitBreaker(name = "atualizaPedido", fallbackMethod = "pagamentoAutorizadoIntegracaoPendente")
    public void confirmar(@PathVariable @NotNull Long id) {
        this.service.confirmarPagamento(id);
    }

    public void pagamentoAutorizadoIntegracaoPendente(Long id, Exception e) {
        this.service.pagamentoAutorizadoIntegracaoPendente(id);
    }

}
