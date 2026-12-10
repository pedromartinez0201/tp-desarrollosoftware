package ar.utn.frsf.disenio.capital_humano.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

/**
 * Competencia (tecnica o actitudinal) que se evalua en los cuestionarios.
 * Se compone de factores, y cada factor agrupa las preguntas.
 */
@Entity
@Table(name = "competencias")
@Getter
@Setter
@NoArgsConstructor
public class Competencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Codigo unico de la competencia (CU013). */
    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false, unique = true)
    private String nombre;

    private String descripcion;

    @Column(nullable = false)
    private Boolean activa = true;

    @OneToMany(mappedBy = "competencia", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Factor> factores;

    /**
     * Crea una competencia activa (CU013 - Dar de alta Competencia).
     *
     * @param codigo      codigo unico
     * @param nombre      nombre unico
     * @param descripcion descripcion de la competencia
     */
    public Competencia(String codigo, String nombre, String descripcion) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activa = true;
    }
}
