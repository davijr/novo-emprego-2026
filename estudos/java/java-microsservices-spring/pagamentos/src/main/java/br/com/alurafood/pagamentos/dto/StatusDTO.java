package br.com.alurafood.pagamentos.dto;

import br.com.alurafood.pagamentos.model.StatusEnum;
import jakarta.validation.constraints.NotNull;

public record StatusDTO(@NotNull StatusEnum status) {
}
