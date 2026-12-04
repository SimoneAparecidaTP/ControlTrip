package br.edu.unoesc.controltrip.relatorio;

import java.io.StringWriter;
import com.opencsv.CSVWriter;
import br.edu.unoesc.controltrip.model.LinhaRelatorio;
import br.edu.unoesc.controltrip.repository.RelatorioRepository;

/** Exporta o relatório com OpenCSV, conforme o exercício de arquivos da disciplina. */
public class RelatorioCsv extends RelatorioDespesas<String> {
    /**
     * Constrói a saída de relatório com o repositório compartilhado.
     * @param repository consulta de leitura da view de despesas
     */
    public RelatorioCsv(RelatorioRepository repository) {
        super(repository);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected String formatar(ResumoDespesas resumo) {
        StringWriter texto = new StringWriter();
        CSVWriter csv = new CSVWriter(texto, ';', CSVWriter.DEFAULT_QUOTE_CHARACTER,
                CSVWriter.DEFAULT_ESCAPE_CHARACTER, "\r\n");
        csv.writeNext(new String[]{"ID", "Viagem", "Data", "Categoria", "Pagamento", "Moeda",
                "Valor", "Comprovante", "Observação"});
        for (LinhaRelatorio despesa : resumo.getDespesas()) {
            csv.writeNext(new String[]{despesa.getId().toString(), despesa.getViagemId().toString(),
                    despesa.getData().toString(), protegerCelula(despesa.getCategoria()),
                    despesa.getPagamento(), despesa.getMoeda(),
                    despesa.getValor().toPlainString().replace('.', ','),
                    protegerCelula(despesa.getAnexo()), protegerCelula(despesa.getObservacao())});
        }
        csv.writeNext(new String[]{"", "", "", "", "", "TOTAL",
                resumo.getTotal().toPlainString().replace('.', ','), "", ""});
        return "\uFEFF" + texto;
    }

    /** Evita que textos fornecidos no formulário sejam interpretados como fórmulas. */
    private String protegerCelula(String texto) {
        if (texto != null && texto.matches("(?s)^(\\s*[=+@\\-]|[\\t\\r\\n]).*")) {
            return "'" + texto;
        }
        return texto;
    }
}
