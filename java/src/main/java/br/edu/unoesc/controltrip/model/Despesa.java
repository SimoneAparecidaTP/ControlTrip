package br.edu.unoesc.controltrip.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.persistence.*;

/** Lançamento de despesa vinculado a uma viagem e a uma categoria. */
@Entity
@Table(name = "despesa")
public class Despesa {
    /** Cria uma despesa para preenchimento pelo formulário ou pelo JPA. */
    public Despesa() {
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "viagemid", nullable = false)
    private Viagem viagem;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoriaid", nullable = false)
    private Categoria categoria;

    @Column(nullable = false)
    private LocalDate data;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private Pagamento pagamento;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, length = 255)
    private String anexo;

    @Column(nullable = false, length = 80)
    private String observacao;

    /**
     * Consulta identificador do registro.
     * @return identificador do registro
     */
    public Integer getId() {
        return id;
    }
    /**
     * Consulta viagem à qual a despesa pertence.
     * @return viagem à qual a despesa pertence
     */
    public Viagem getViagem() {
        return viagem;
    }
    /**
     * Define viagem à qual a despesa pertence.
     * @param viagem novo valor para viagem à qual a despesa pertence
     */
    public void setViagem(Viagem viagem) {
        this.viagem = viagem;
    }
    /**
     * Consulta categoria que classifica o gasto.
     * @return categoria que classifica o gasto
     */
    public Categoria getCategoria() {
        return categoria;
    }
    /**
     * Define categoria que classifica o gasto.
     * @param categoria novo valor para categoria que classifica o gasto
     */
    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
    /**
     * Consulta data do comprovante.
     * @return data do comprovante
     */
    public LocalDate getData() {
        return data;
    }
    /**
     * Define data do comprovante.
     * @param data novo valor para data do comprovante
     */
    public void setData(LocalDate data) {
        this.data = data;
    }
    /**
     * Consulta forma de pagamento.
     * @return forma de pagamento
     */
    public Pagamento getPagamento() {
        return pagamento;
    }
    /**
     * Define forma de pagamento.
     * @param pagamento novo valor para forma de pagamento
     */
    public void setPagamento(Pagamento pagamento) {
        this.pagamento = pagamento;
    }
    /**
     * Consulta valor monetário exato da despesa.
     * @return valor monetário exato da despesa
     */
    public BigDecimal getValor() {
        return valor;
    }
    /**
     * Define valor monetário exato da despesa.
     * @param valor novo valor para valor monetário exato da despesa
     */
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }
    /**
     * Consulta referência textual do comprovante.
     * @return referência textual do comprovante
     */
    public String getAnexo() {
        return anexo;
    }
    /**
     * Define referência textual do comprovante.
     * @param anexo novo valor para referência textual do comprovante
     */
    public void setAnexo(String anexo) {
        this.anexo = anexo;
    }
    /**
     * Consulta observação do lançamento.
     * @return observação do lançamento
     */
    public String getObservacao() {
        return observacao;
    }
    /**
     * Define observação do lançamento.
     * @param observacao novo valor para observação do lançamento
     */
    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    /**
     * Confere os dados antes da gravação.
     * @throws IllegalArgumentException quando um campo está inválido
     */
    public void validar() {
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Informe um valor maior que zero.");
        }
        if (valor.stripTrailingZeros().scale() > 2
                || valor.compareTo(new BigDecimal("9999999999999.99")) > 0) {
            throw new IllegalArgumentException("Use até 13 dígitos inteiros e duas casas decimais no valor.");
        }
        if (data == null || pagamento == null || categoria == null || categoria.getId() == null) {
            throw new IllegalArgumentException("Informe data, pagamento e categoria.");
        }
        if (anexo == null || anexo.isBlank() || anexo.length() > 255) {
            throw new IllegalArgumentException("Informe uma referência do comprovante com até 255 caracteres.");
        }
        if (observacao == null || observacao.isBlank() || observacao.length() > 80) {
            throw new IllegalArgumentException("Informe uma observação com até 80 caracteres.");
        }
    }

    /**
     * Atualiza os campos do lançamento preservando seu ID e sua viagem.
     * @param dados campos previamente validados do formulário
     */
    public void atualizar(Despesa dados) {
        dados.validar();
        categoria = dados.categoria;
        data = dados.data;
        pagamento = dados.pagamento;
        valor = dados.valor;
        anexo = dados.anexo;
        observacao = dados.observacao;
    }
}
