package br.edu.unoesc.controltrip.model;

import jakarta.persistence.*;

/** Destino previamente cadastrado da viagem. */
@Entity
@Table(name = "cidade")
public class Cidade {
    /** Cria uma cidade para preenchimento dos dados pelo JPA. */
    public Cidade() {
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
