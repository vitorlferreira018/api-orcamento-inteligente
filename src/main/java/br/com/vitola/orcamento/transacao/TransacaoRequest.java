package br.com.vitola.orcamento.transacao;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoRequest(
        @NotBlank @Size(max = 120) String descricao,
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 12, fraction = 2) BigDecimal valor,
        @NotNull TipoTransacao tipo,
        @NotBlank @Size(max = 80) String categoria,
        @NotNull LocalDate data
) {}
