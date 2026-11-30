package br.edu.unoesc.controltrip.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.persistence.*;

/** Linha de leitura da view com junções usada pelo relatório e pelo CSV. */
@Entity
@Table(name = "vw_despesas_por_viagem")
public class LinhaRelatorio {
    /** Cria uma linha para o mapeamento dos dados da view. */
    public LinhaRelatorio() {
    }

    @Id
    private Integer id;
    @Column(name = "viagemid")
    private Integer viagemId;
    @Column(name = "categoriaid")
    private Integer categoriaId;
    private String categoria;
    private LocalDate data;
    private String pagamento;
    @Column(precision = 15, scale = 2)
    private BigDecimal valor;
    private String moeda;
    private String anexo;
    private String observacao;

    /**
     * Consulta identificador do registro.
     * @return identificador do registro
     */
    public Integer getId() {
        return id;
    }
    /**
     * Consulta identificador da viagem.
     * @return identificador da viagem
     */
    public Integer getViagemId() {
        return viagemId;
    }
    /**
     * Consulta identificador da categoria.
     * @return identificador da categoria
     */
    public Integer getCategoriaId() {
        return categoriaId;
    }
    /**
     * Consulta categoria que classifica o gasto.
     * @return categoria que classifica o gasto
     */
    public String getCategoria() {
        return categoria;
    }
    /**
     * Consulta data do comprovante.
     * @return data do comprovante
     */
    public LocalDate getData() {
        return data;
    }
    /**
     * Consulta forma de pagamento.
     * @return forma de pagamento
     */
    public String getPagamento() {
        return pagamento;
    }
    /**
     * Consulta valor monetário exato da despesa.
     * @return valor monetário exato da despesa
     */
    public BigDecimal getValor() {
        return valor;
    }
    /**
     * Consulta moeda da viagem.
     * @return moeda da viagem
     */
    public String getMoeda() {
        return moeda;
    }
    /**
     * Consulta referência textual do comprovante.
     * @return referência textual do comprovante
     */
    public String getAnexo() {
        return anexo;
    }
    /**
     * Consulta observação do lançamento.
     * @return observação do lançamento
     */
    public String getObservacao() {
        return observacao;
    }
}
