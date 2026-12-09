package br.edu.utfpr.td.tsi.prejeto_ecommerce;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class EstoqueListener {

    private final RabbitTemplate rabbitTemplate;

    public EstoqueListener(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Bean
    public Queue filaEstoque() {
        return QueueBuilder.durable("fila.estoque").build();
    }

    @Bean
    public Queue filaCompraConcluida() {
        return QueueBuilder.durable("fila.compra.concluida").build();
    }

    @RabbitListener(queues = "fila.estoque")
    public void baixarEstoque(String mensagemJson) {
        System.out.println("[Produtos Service] Baixa de estoque simulada: " + mensagemJson);
        rabbitTemplate.convertAndSend("fila.compra.concluida", mensagemJson);
        System.out.println("[Produtos Service] Enviado para fila.compra.concluida!");
    }
}