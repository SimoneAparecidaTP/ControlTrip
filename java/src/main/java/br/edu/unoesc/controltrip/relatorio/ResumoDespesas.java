package br.edu.unoesc.controltrip.relatorio;

import java.math.BigDecimal;
import java.util.List;
import br.edu.unoesc.controltrip.model.LinhaRelatorio;

/** Resultado de uma única consulta, com as linhas e o total exato da viagem. */
public class ResumoDespesas {
    private final List<LinhaRelatorio> despesas;
    private final BigDecimal total;

    /**
     * Copia as linhas e calcula o total com BigDecimal.
     * @param despesas linhas da viagem, sem misturar moedas
     */
    public ResumoDespesas(List<LinhaRelatorio> despesas) {
        this.despesas = List.copyOf(despesas);
        BigDecimal soma = BigDecimal.ZERO.setScale(2);
        for (LinhaRelatorio despesa : despesas) {
            soma = soma.add(despesa.getValor());
        }
        total = soma;
    }

    /**
     * Consulta lista imutável de linhas do relatório.
     * @return lista imutável de linhas do relatório
     */
    public List<LinhaRelatorio> getDespesas() {
        return despesas;
    }
    /**
     * Consulta soma das despesas na moeda original.
     * @return soma das despesas na moeda original
     */
    public BigDecimal getTotal() {
        return total;
    }
}
