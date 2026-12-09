package br.edu.utfpr.td.tsi.prejeto_ecommerce;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/cep")
@CrossOrigin(origins = "*")
public class CepController {

    private final List<Endereco> enderecos;

    public CepController() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        Endereco[] array = mapper.readValue(
            new ClassPathResource("enderecos.json").getInputStream(),
            Endereco[].class
        );
        this.enderecos = Arrays.asList(array);
    }

    @GetMapping("/{cep}")
    public ResponseEntity<Endereco> buscarCep(@PathVariable String cep) {
        String cepLimpo = cep.replaceAll("\\D", "");
        return enderecos.stream()
            .filter(e -> e.cep.replaceAll("\\D", "").equals(cepLimpo))
            .findFirst()
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}