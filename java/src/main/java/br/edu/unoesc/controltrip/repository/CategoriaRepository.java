package br.edu.unoesc.controltrip.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.unoesc.controltrip.model.Categoria;

/** Categorias disponíveis para os lançamentos. */
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
}
