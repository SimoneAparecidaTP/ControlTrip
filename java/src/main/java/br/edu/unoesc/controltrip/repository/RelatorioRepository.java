package br.edu.unoesc.controltrip.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import br.edu.unoesc.controltrip.model.LinhaRelatorio;

/** Consulta de leitura do relatório com SQL nativo parametrizado. */
public interface RelatorioRepository extends Repository<LinhaRelatorio, Integer> {
    /**
     * Busca as linhas da view de uma única viagem.
     * @param viagemId identificador da viagem
     * @return linhas ordenadas por data e identificador
     */
    @Query(value = "SELECT * FROM vw_despesas_por_viagem WHERE viagemid = :viagemId ORDER BY data, id",
            nativeQuery = true)
    List<LinhaRelatorio> buscarPorViagem(@Param("viagemId") Integer viagemId);
}
