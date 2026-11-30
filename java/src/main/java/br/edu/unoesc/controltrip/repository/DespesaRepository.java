package br.edu.unoesc.controltrip.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.unoesc.controltrip.model.Despesa;

/** Operações de persistência dos lançamentos de despesas. */
public interface DespesaRepository extends JpaRepository<Despesa, Integer> {
    /**
     * Localiza uma despesa apenas dentro da viagem da rota.
     * @param id identificador da despesa
     * @param viagemId identificador da viagem
     * @return despesa encontrada ou Optional vazio
     */
    Optional<Despesa> findByIdAndViagem_Id(Integer id, Integer viagemId);
}
