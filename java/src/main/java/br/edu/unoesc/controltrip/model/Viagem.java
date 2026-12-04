package br.edu.unoesc.controltrip.model;

import jakarta.persistence.*;

/** Viagem pré-cadastrada, consultada pelo MVP para vincular as despesas. */
@Entity
@Table(name = "viagem")
public class Viagem {
    /** Cria uma viagem para preenchimento dos dados pelo JPA. */
    public Viagem() {
    }

    @Id
    private Integer id;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false, length = 255)
    private String justificativa;

    @ManyToOne(optional = false)
    @JoinColumn(name = "funcionarioid", nullable = false)
    private Funcionario funcionario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cidadeid", nullable = false)
    private Cidade cidade;

    @ManyToOne(optional = false)
    @JoinColumn(name = "moedaid", nullable = false)
    private Moeda moeda;

    /**
     * Consulta identificador do registro.
     * @return identificador do registro
     */
    public Integer getId() {
        return id;
    }
    /**
     * Consulta estado atual da viagem.
     * @return estado atual da viagem
     */
    public String getStatus() {
        return status;
    }
    /**
     * Consulta justificativa do deslocamento.
     * @return justificativa do deslocamento
     */
    public String getJustificativa() {
        return justificativa;
    }
    /**
     * Consulta colaborador responsável.
     * @return colaborador responsável
     */
    public Funcionario getFuncionario() {
        return funcionario;
    }
    /**
     * Consulta cidade de destino.
     * @return cidade de destino
     */
    public Cidade getCidade() {
        return cidade;
    }
    /**
     * Consulta moeda da viagem.
     * @return moeda da viagem
     */
    public Moeda getMoeda() {
        return moeda;
    }

    /**
     * Verifica se a viagem permite alterações de despesas no recorte do MVP.
     * @return verdadeiro para viagens aprovadas com moeda BRL
     */
    public boolean isPermiteAlterarDespesas() {
        return "APROVADO".equals(status) && "BRL".equals(moeda.getUnidade());
    }
}
