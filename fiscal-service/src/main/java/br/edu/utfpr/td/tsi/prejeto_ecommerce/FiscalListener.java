package br.edu.utfpr.td.tsi.prejeto_ecommerce;

import org.bson.Document;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class FiscalListener {

    private final RabbitTemplate rabbitTemplate;

    public FiscalListener(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = "fila.fiscal")
    public void emitirNotaFiscal(String mensagemJson) {
        String pedidoId = Document.parse(mensagemJson).getString("pedidoId");
        System.out.println("[Fiscal Service] Nota Fiscal gerada para o pedido: " + pedidoId);
        // Passo 11
        rabbitTemplate.convertAndSend("fila.email", "Pedido #" + pedidoId + ": Sua Nota Fiscal Eletrônica (NF-e) foi emitida!");
    }
}