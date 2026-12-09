package br.edu.utfpr.td.tsi.prejeto_ecommerce;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EmailListener {

    @RabbitListener(queues = "fila.email")
    public void enviarEmail(String mensagem) {
        System.out.println("=========================================");
        System.out.println("[EMAIL SERVICE] Enviando e-mail -> " + mensagem);
        System.out.println("=========================================");
    }
}