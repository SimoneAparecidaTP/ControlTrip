package br.edu.unoesc.controltrip.model;

import jakarta.persistence.*;

/** Moeda de acerto da viagem no esquema legado. */
@Entity
@Table(name = "moeda")
public class Moeda {
    /** Cria uma moeda para preenchimento dos dados pelo JPA. */
    public Moeda() {
    }

    @Id
    private Integer id;

    @Column(name = "unidade_monetaria", nullable = false, length = 5)
    private String unidade;

    /**
     * Consulta identificador do registro.
     * @return identificador do registro
     */
    public Integer getId() {
        return id;
    }
    /**
     * Consulta código da unidade monetária.
     * @return código da unidade monetária
     */
    public String getUnidade() {
        return unidade;
    }
}
