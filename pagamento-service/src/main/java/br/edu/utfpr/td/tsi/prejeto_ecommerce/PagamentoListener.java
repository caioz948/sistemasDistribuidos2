package br.edu.utfpr.td.tsi.prejeto_ecommerce;

import org.bson.Document;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class PagamentoListener {

    private final RabbitTemplate rabbitTemplate;

    public PagamentoListener(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = "fila.pagamento")
    public void processarPagamento(String mensagemJson) {
        Document pedido = Document.parse(mensagemJson);
        String pedidoId = pedido.getString("pedidoId");
        double valorTotal = ((Number) pedido.get("valorTotal")).doubleValue();

        // Simulação de erro exigida pelo enunciado (valor negativo -> DLQ)
        if (valorTotal < 0) {
            System.out.println("[Pagamento] ERRO! Valor negativo (" + valorTotal + ") no pedido " + pedidoId);
            rabbitTemplate.convertAndSend("fila.email", "Pedido #" + pedidoId + ": Pagamento RECUSADO (valor inválido).");
            throw new AmqpRejectAndDontRequeueException("Valor negativo: enviando para fila.pagamento.dlq");
        }

        System.out.println("[Pagamento] Pagamento de R$ " + valorTotal + " APROVADO para o pedido " + pedidoId);
        // Passo 8
        rabbitTemplate.convertAndSend("fila.email", "Pedido #" + pedidoId + ": Pagamento APROVADO!");
        // Passos 9 e 12 (Coreografia)
        rabbitTemplate.convertAndSend("fila.fiscal", mensagemJson);
        rabbitTemplate.convertAndSend("fila.estoque", mensagemJson);
        rabbitTemplate.convertAndSend("fila.entrega", mensagemJson);
    }
}