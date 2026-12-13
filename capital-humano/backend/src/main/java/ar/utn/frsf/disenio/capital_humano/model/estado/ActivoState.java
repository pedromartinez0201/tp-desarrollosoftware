package ar.utn.frsf.disenio.capital_humano.model.estado;

import ar.utn.frsf.disenio.capital_humano.model.Cuestionario;
import ar.utn.frsf.disenio.capital_humano.model.EstadoCuestionario;
import java.time.LocalDateTime;

final class ActivoState extends EstadoCuestionarioBase {

    @Override
    public EstadoCuestionario getEstado() {
        return EstadoCuestionario.ACTIVO;
    }

    @Override
    public boolean permiteNuevaEvaluacion() {
        return false;
    }

    @Override
    public void iniciar(Cuestionario cuestionario, LocalDateTime ahora) {
        cuestionario.setFechaInicio(ahora);
        cuestionario.transicionarA(EstadoCuestionario.EN_PROCESO, ahora);
    }

    /** CU026 1.B: tiempo máximo para estar activo superado. Si no, la cantidad máxima de accesos lo pasa a INCOMPLETO. */
    @Override
    public void vencer(Cuestionario cuestionario, LocalDateTime ahora) {
        if (cuestionario.superoTiempoMaximoActivo(ahora)) {
            cuestionario.transicionarA(EstadoCuestionario.SIN_CONTESTAR, ahora);
        } else if (cuestionario.superoCantidadMaximaAccesos()) {
            cuestionario.transicionarA(EstadoCuestionario.INCOMPLETO, ahora);
        }
    }
}