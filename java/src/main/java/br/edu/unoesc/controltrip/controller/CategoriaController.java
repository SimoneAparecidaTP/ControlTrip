package br.edu.unoesc.controltrip.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import br.edu.unoesc.controltrip.model.Categoria;
import br.edu.unoesc.controltrip.repository.CategoriaRepository;

/** Disponibiliza as categorias pré-cadastradas para o formulário. */
@RestController
public class CategoriaController {
    /** Cria o controlador de consulta das categorias. */
    public CategoriaController() {
    }

    @Autowired
    private CategoriaRepository categoriaRepository;

    /**
     * Lista categorias pré-cadastradas por nome.
     * @return HTTP 200 com a lista ordenada
     */
    @GetMapping("/api/categorias")
    public ResponseEntity<List<Categoria>> listar() {
        return ResponseEntity.ok(categoriaRepository.findAll(Sort.by("nome")));
    }
}
