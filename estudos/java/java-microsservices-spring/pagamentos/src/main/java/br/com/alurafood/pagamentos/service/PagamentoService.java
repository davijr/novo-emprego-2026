package br.com.alurafood.pagamentos.service;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import br.com.alurafood.pagamentos.dto.PagamentoDTO;
import br.com.alurafood.pagamentos.model.Pagamento;
import br.com.alurafood.pagamentos.model.StatusEnum;
import br.com.alurafood.pagamentos.repository.PagamentoRepository;
import jakarta.persistence.EntityNotFoundException;

@Service 
public class PagamentoService {

    // INJEÇÃO DE DEPENDÊNCIA
    @Autowired 
    private PagamentoRepository repository;

    @Autowired 
    private ModelMapper modelMapper;

    public Page<PagamentoDTO> obterTodos(Pageable paginacao) {
        return this.repository
            .findAll(paginacao)
            .map(p -> this.modelMapper.map(p, PagamentoDTO.class));
    }

    public PagamentoDTO obterPorId(Long id) {
        // tentei fazer sozinho, mas o .map do JPA Repository não atende ao caso de retornar somente 1
        // até porque pode ser que nem encontre né?
        // então tem que tratar este cenário com .orElseThrow()
        // return this.repository
        //     .findById(id)
        //     .map(p -> this.modelMapper(p, PagamentoDTO.class));

        Pagamento p = this.repository.findById(id).orElseThrow(() -> new EntityNotFoundException());
        return this.modelMapper.map(p, PagamentoDTO.class);
    }

    public PagamentoDTO criar(PagamentoDTO dto) {
        Pagamento pagamento = this.modelMapper.map(dto, Pagamento.class);
        pagamento.setStatus(StatusEnum.CRIADO);
        pagamento = this.repository.save(pagamento);
        return this.modelMapper.map(pagamento, PagamentoDTO.class);
    }

    public PagamentoDTO atualizar(PagamentoDTO dto) {
        // obs: não entendi porque ela anotou o atualizar(id, dto), passando o ID separado
        // se o DTO já tem o atributo ID .... ?!
        Pagamento pagamento = this.modelMapper.map(dto, Pagamento.class);
        pagamento = this.repository.save(pagamento);
        return this.modelMapper.map(pagamento, PagamentoDTO.class);
    }

    public PagamentoDTO atualizarStatus(Long id, StatusEnum status) {
        Pagamento pagamento = this.repository.findById(id).orElseThrow(() -> new EntityNotFoundException());
        pagamento.setStatus(status);
        pagamento = this.repository.save(pagamento);
        return this.modelMapper.map(pagamento, PagamentoDTO.class);
    }

    public Page<PagamentoDTO> buscarPorStatusEFormaDePagamento(StatusEnum status, Long formaDePagamentoId, Pageable paginacao) {
        return this.repository
            .findByStatusAndFormaDePagamentoId(status, formaDePagamentoId, paginacao)
            .map(p -> this.modelMapper.map(p, PagamentoDTO.class));
    }

    public void excluir(Long id) {
        this.repository.deleteById(id);
    }

}
