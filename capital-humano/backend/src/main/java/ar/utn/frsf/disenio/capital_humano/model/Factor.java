package ar.utn.frsf.disenio.capital_humano.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Factor de una competencia. Agrupa las preguntas y tiene un nro de orden
 * unico dentro de su competencia.
 */
@Entity
@Table(name = "factores")
@Getter
@Setter
@NoArgsConstructor
public class Factor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Codigo unico del factor (CU017). */
    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    private String descripcion;

    /** Posicion del factor dentro de su competencia (CU017 - flujo 2.C). */
    @Column(name = "nro_orden", nullable = false)
    private Integer nroOrden;

    @Column(nullable = false)
    private Boolean activo = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competencia_id", nullable = false)
    private Competencia competencia;

    /**
     * Crea un factor activo (CU017 - Dar de alta Factor).
     *
     * @param codigo      codigo unico
     * @param nombre      nombre unico
     * @param descripcion descripcion del factor
     * @param nroOrden    orden dentro de la competencia
     * @param competencia competencia a la que pertenece
     */
    public Factor(String codigo, String nombre, String descripcion, Integer nroOrden, Competencia competencia) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.nroOrden = nroOrden;
        this.competencia = competencia;
        this.activo = true;
    }
}
