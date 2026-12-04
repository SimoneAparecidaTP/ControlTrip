package br.edu.unoesc.controltrip.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.unoesc.controltrip.model.Viagem;

/** Consultas das viagens pré-cadastradas, conforme o exemplo de Repository da aula. */
public interface ViagemRepository extends JpaRepository<Viagem, Integer> {
}
