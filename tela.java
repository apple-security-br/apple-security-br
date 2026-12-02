package com.applesecurity.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
public class PedidoController {

    public record ItemPedido(String produtoId, String nome, String cor, String versao, int quantidade, BigDecimal precoOriginal) {}
    public record PedidoRequest(List<ItemPedido> itens) {}

    @PostMapping("/calcular")
    public ResponseEntity> calcularComDesconto(@RequestBody PedidoRequest request) {
        BigDecimal totalOriginal = BigDecimal.ZERO;
        for (ItemPedido item : request.itens()) {
            BigDecimal subtotal = item.precoOriginal().multiply(BigDecimal.valueOf(item.quantidade()));
            totalOriginal = totalOriginal.add(subtotal);
        }

        // Aplica 10% de desconto (x 0.90)
        BigDecimal totalComDesconto = totalOriginal
                .multiply(BigDecimal.valueOf(0.90))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal economia = totalOriginal.subtract(totalComDesconto).setScale(2, RoundingMode.HALF_UP);

        return ResponseEntity.ok(Map.of(
                "loja", "Apple Security",
                "descontoPercentual", 10,
                "totalOriginal", totalOriginal.setScale(2, RoundingMode.HALF_UP),
                "economia", economia,
                "totalFinal", totalComDesconto
        ));
    }
}