package br.edu.utfpr.td.tsi.prejeto_ecommerce;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class LojaController {

    private final MongoTemplate mongoTemplate;

    public LojaController(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @PostMapping
    public Document criarPedido(@RequestBody PedidoRequest req) {
        Document doc = new Document();
        doc.put("produto", req.produto);
        doc.put("valorTotal", req.valorTotal);
        doc.put("cep", req.cep);
        doc.put("endereco", req.endereco);
        doc.put("cartao", req.cartao);
        doc.put("status", "AGUARDANDO_PAGAMENTO");

        Document salvo = mongoTemplate.insert(doc, "pedidos");
        salvo.put("_id", salvo.getObjectId("_id").toHexString());
        return salvo;
    }

    @GetMapping
    public List<Document> listarPedidos() {
        List<Document> lista = mongoTemplate.findAll(Document.class, "pedidos");
        lista.forEach(d -> d.put("_id", d.getObjectId("_id").toHexString()));
        return lista;
    }
}