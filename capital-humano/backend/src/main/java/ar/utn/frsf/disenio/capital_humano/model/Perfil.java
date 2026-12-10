package ar.utn.frsf.disenio.capital_humano.model;

import java.util.List;

/** Perfiles del sistema y las funcionalidades que habilita cada uno (autorización del CU001). */
public enum Perfil {

    CONSULTOR(List.of("PREGUNTAS_GESTIONAR", "EVALUAR_CANDIDATOS", "ORDEN_MERITO")),
    CANDIDATO(List.of("CUESTIONARIO_COMPLETAR"));

    private final List<String> permisos;

    Perfil(List<String> permisos) {
        this.permisos = permisos;
    }

    public List<String> getPermisos() {
        return permisos;
    }
}