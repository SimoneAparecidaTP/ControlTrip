package br.edu.unoesc.controltrip.relatorio;

import br.edu.unoesc.controltrip.repository.RelatorioRepository;

/** Produz o objeto serializado em JSON pelo Spring, para exibição na página. */
public class RelatorioParaApi extends RelatorioDespesas<ResumoDespesas> {
    /**
     * Constrói a saída de relatório com o repositório compartilhado.
     * @param repository consulta de leitura da view de despesas
     */
    public RelatorioParaApi(RelatorioRepository repository) {
        super(repository);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected ResumoDespesas formatar(ResumoDespesas resumo) {
        return resumo;
    }
}
