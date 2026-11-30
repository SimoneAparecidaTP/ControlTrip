package br.edu.unoesc.controltrip.model;

import jakarta.persistence.*;

/** Dados do responsável utilizados na consulta de viagens do MVP. */
@Entity
@Table(name = "funcionario")
public class Funcionario {
    /** Cria um funcionário para preenchimento dos dados pelo JPA. */
    public Funcionario() {
    }

    @Id
    private Integer id;

    @Column(nullable = false, length = 60)
    private String nome;

    /**
     * Consulta identificador do registro.
     * @return identificador do registro
     */
    public Integer getId() {
        return id;
    }
    /**
     * Consulta nome do cadastro.
     * @return nome do cadastro
     */
    public String getNome() {
        return nome;
    }
}
