package br.edu.utfpr.td.tsi.prejeto_ecommerce;

import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.changestream.ChangeStreamDocument;
import jakarta.annotation.PostConstruct;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executors;

@Service
public class GerenciadorEventosService {

    private final MongoTemplate mongoTemplate;
    private final RabbitTemplate rabbitTemplate;

    public GerenciadorEventosService(MongoTemplate mongoTemplate, RabbitTemplate rabbitTemplate) {
        this.mongoTemplate = mongoTemplate;
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostConstruct
    public void iniciarChangeStream() {
        Executors.newSingleThreadExecutor().submit(() -> {
            List<Bson> pipeline = Collections.singletonList(
                Aggregates.match(Filters.eq("operationType", "insert"))
            );

            System.out.println("[Gerenciador] Change Stream ativo na coleção 'pedidos'...");

            try (MongoCursor<ChangeStreamDocument<Document>> cursor = mongoTemplate.getCollection("pedidos").watch(pipeline).iterator()) {
                while (cursor.hasNext()) {
                    ChangeStreamDocument<Document> evento = cursor.next();
                    Document pedido = evento.getFullDocument();
                    if (pedido != null) {
                        String id = pedido.getObjectId("_id").toHexString();
                        pedido.put("pedidoId", id);
                        String json = pedido.toJson();

                        System.out.println("[Gerenciador] Novo pedido detectado no MongoDB: " + id);

                        // Passo 6: E-mail de confirmação da compra
                        rabbitTemplate.convertAndSend("fila.email", "Pedido #" + id + " recebido com sucesso! Aguardando pagamento.");

                        // Passo 7: Envia para processamento de pagamento
                        rabbitTemplate.convertAndSend("fila.pagamento", json);
                    }
                }
            } catch (Exception e) {
                System.err.println("[Gerenciador] Erro no Change Stream: " + e.getMessage());
            }
        });
    }

    // Passo 10 (Caminho de Sucesso)
    @RabbitListener(queues = "fila.compra.concluida")
    public void finalizarCompra(String mensagemJson) {
        Document doc = Document.parse(mensagemJson);
        String pedidoId = doc.getString("pedidoId");

        mongoTemplate.updateFirst(
            Query.query(Criteria.where("_id").is(new ObjectId(pedidoId))),
            Update.update("status", "CONCLUIDA"),
            "pedidos"
        );
        System.out.println("[Gerenciador] Status atualizado para CONCLUIDA no MongoDB -> Pedido: " + pedidoId);
    }

    // Passo 10 (Caminho de Erro via DLQ)
    @RabbitListener(queues = "fila.pagamento.dlq")
    public void tratarErroPagamento(String mensagemJson) {
        Document doc = Document.parse(mensagemJson);
        String pedidoId = doc.getString("pedidoId");

        mongoTemplate.updateFirst(
            Query.query(Criteria.where("_id").is(new ObjectId(pedidoId))),
            Update.update("status", "PAGAMENTO_RECUSADO"),
            "pedidos"
        );
        System.out.println("[Gerenciador - DLQ] Status atualizado para PAGAMENTO_RECUSADO -> Pedido: " + pedidoId);
    }
}