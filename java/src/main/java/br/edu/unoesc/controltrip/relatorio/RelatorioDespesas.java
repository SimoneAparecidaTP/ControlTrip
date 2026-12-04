package br.edu.unoesc.controltrip.relatorio;

import br.edu.unoesc.controltrip.repository.RelatorioRepository;

/**
 * Compartilha a consulta e o cálculo do relatório entre as saídas JSON e CSV.
 * @param <T> tipo da saída do relatório
 */
public abstract class RelatorioDespesas<T> {
    private final RelatorioRepository repository;

    /**
     * Inicializa a consulta compartilhada pelas saídas do relatório.
     * @param repository repositório de leitura das despesas por viagem
     */
    protected RelatorioDespesas(RelatorioRepository repository) {
        this.repository = repository;
    }

    /**
     * Obtém as despesas e despacha a formatação para a implementação concreta.
     * @param viagemId identificador da viagem previamente conferido pelo controller
     * @return saída produzida para a viagem
     */
    public final T gerar(Integer viagemId) {
        return formatar(new ResumoDespesas(repository.buscarPorViagem(viagemId)));
    }

    /**
     * Produz a representação específica do relatório.
     * @param resumo despesas consultadas e total calculado
     * @return representação definida pela subclasse
     */
    protected abstract T formatar(ResumoDespesas resumo);
}
