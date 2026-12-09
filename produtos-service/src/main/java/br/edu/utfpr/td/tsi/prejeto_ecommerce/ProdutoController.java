package br.edu.utfpr.td.tsi.prejeto_ecommerce;

import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/produtos")
@CrossOrigin(origins = "*")
public class ProdutoController {

    private final List<Produto> produtos;

    public ProdutoController() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        Produto[] array = mapper.readValue(
            new ClassPathResource("produtos.json").getInputStream(),
            Produto[].class
        );
        this.produtos = Arrays.asList(array);
    }

    @GetMapping
    public List<Produto> listarProdutos() {
        return produtos;
    }
}