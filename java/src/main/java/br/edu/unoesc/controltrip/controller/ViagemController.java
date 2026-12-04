package br.edu.unoesc.controltrip.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import br.edu.unoesc.controltrip.model.Viagem;
import br.edu.unoesc.controltrip.repository.ViagemRepository;

/** Lista as viagens existentes para seleção na página. */
@RestController
public class ViagemController {
    /** Cria o controlador de consulta das viagens. */
    public ViagemController() {
    }

    @Autowired
    private ViagemRepository viagemRepository;

    /**
     * Lista viagens pré-cadastradas por identificador.
     * @return HTTP 200 com a lista ordenada
     */
    @GetMapping("/api/viagens")
    public ResponseEntity<List<Viagem>> listar() {
        return ResponseEntity.ok(viagemRepository.findAll(Sort.by("id")));
    }
}
