package br.edu.utfpr.td.tsi.prejeto_ecommerce;

import org.bson.Document;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class EntregaListener {

    private final RabbitTemplate rabbitTemplate;

    public EntregaListener(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = "fila.entrega")
    public void despacharEntrega(String mensagemJson) {
        String pedidoId = Document.parse(mensagemJson).getString("pedidoId");
        System.out.println("[Entrega Service] Produtos separados para entrega do pedido: " + pedidoId);
        // Passo 13
        rabbitTemplate.convertAndSend("fila.email", "Pedido #" + pedidoId + ": Seus produtos já estão com a transportadora!");
    }
}