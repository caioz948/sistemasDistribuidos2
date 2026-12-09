package br.edu.utfpr.td.tsi.prejeto_ecommerce;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Bean
    public Queue filaPagamentoDLQ() {
        return QueueBuilder.durable("fila.pagamento.dlq").build();
    }

    @Bean
    public Queue filaPagamento() {
        return QueueBuilder.durable("fila.pagamento")
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", "fila.pagamento.dlq")
                .build();
    }

    @Bean
    public Queue filaEmail() {
        return QueueBuilder.durable("fila.email").build();
    }

    @Bean
    public Queue filaFiscal() {
        return QueueBuilder.durable("fila.fiscal").build();
    }

    @Bean
    public Queue filaEstoque() {
        return QueueBuilder.durable("fila.estoque").build();
    }

    @Bean
    public Queue filaEntrega() {
        return QueueBuilder.durable("fila.entrega").build();
    }

    @Bean
    public Queue filaCompraConcluida() {
        return QueueBuilder.durable("fila.compra.concluida").build();
    }
}