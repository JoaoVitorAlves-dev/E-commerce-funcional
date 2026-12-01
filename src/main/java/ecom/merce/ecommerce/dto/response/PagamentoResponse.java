package ecom.merce.ecommerce.dto.response;

import ecom.merce.ecommerce.domain.enums.StatusPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(Long id, Long pedidoId, String formaPagamento, BigDecimal valor, StatusPagamento statusPagamento, LocalDateTime dataPagamento) {
}
