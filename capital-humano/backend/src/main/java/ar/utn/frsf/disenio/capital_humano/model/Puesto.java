package ar.utn.frsf.disenio.capital_humano.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Entity
@Table(name = "puestos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Puesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false)
    private String empresa;

    @Builder.Default
    private boolean eliminado = false;

    // Relación con las competencias del puesto a través de la tabla intermedia
    @OneToMany(mappedBy = "puesto", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    private List<PuestoCompetencia> competenciasPuesto = new ArrayList<>();

    public void agregarCompetenciaRequerida(Competencia competencia, Integer ponderacion) {
        PuestoCompetencia pc = PuestoCompetencia.builder()
                .puesto(this)
                .competencia(competencia)
                .ponderacion(ponderacion)
                .build();
        competenciasPuesto.add(pc);
    }
}