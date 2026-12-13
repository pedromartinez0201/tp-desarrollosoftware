package ar.utn.frsf.disenio.capital_humano.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ar.utn.frsf.disenio.capital_humano.exception.TransicionInvalidaException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CuestionarioEstadoTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 5, 1, 10, 0);

    private Cuestionario cuestionario;

    @BeforeEach
    void crearCuestionarioActivo() {
        cuestionario = new Cuestionario();
        cuestionario.setTiempoMaximoActivo(72);
        cuestionario.setTiempoMaximoCompletar(90);
        cuestionario.setCantidadMaximaAccesos(3);
        cuestionario.activar(T0);
    }

    @Test
    void activoYEnProcesoImpidenNuevaEvaluacion() {
        assertThat(cuestionario.permiteNuevaEvaluacion()).isFalse();
        cuestionario.iniciar(T0.plusHours(1));
        assertThat(cuestionario.getEstado()).isEqualTo(EstadoCuestionario.EN_PROCESO);
        assertThat(cuestionario.permiteNuevaEvaluacion()).isFalse();
    }

    @Test
    void iniciarRegistraFechaDeInicio() {
        LocalDateTime inicio = T0.plusHours(2);
        cuestionario.iniciar(inicio);
        assertThat(cuestionario.getFechaInicio()).isEqualTo(inicio);
        assertThat(cuestionario.getFechaCambioEstado()).isEqualTo(inicio);
    }

    @Test
    void activoVencidoPasaASinContestar() {
        cuestionario.vencer(T0.plusHours(73));
        assertThat(cuestionario.getEstado()).isEqualTo(EstadoCuestionario.SIN_CONTESTAR);
        assertThat(cuestionario.permiteNuevaEvaluacion()).isTrue();
    }

    @Test
    void activoDentroDelPlazoNoCambia() {
        cuestionario.vencer(T0.plusHours(72));
        assertThat(cuestionario.getEstado()).isEqualTo(EstadoCuestionario.ACTIVO);
    }

    @Test
    void registrarAccesoSumaUnoYGuardaElUltimoIngreso() {
        LocalDateTime ingreso = T0.plusHours(1);
        cuestionario.registrarAcceso(ingreso);
        assertThat(cuestionario.getCantidadAccesos()).isEqualTo(1);
        assertThat(cuestionario.getUltimoIngreso()).isEqualTo(ingreso);
    }

    @Test
    void activoConLaCantidadMaximaDeAccesosNoCambia() {
        for (int i = 0; i < 3; i++) cuestionario.registrarAcceso(T0.plusHours(1));
        cuestionario.vencer(T0.plusHours(1));
        assertThat(cuestionario.getEstado()).isEqualTo(EstadoCuestionario.ACTIVO);
        assertThat(cuestionario.superoCantidadMaximaAccesos()).isFalse();
    }

    @Test
    void activoQueSuperaLosAccesosPasaAIncompleto() {
        for (int i = 0; i < 4; i++) cuestionario.registrarAcceso(T0.plusHours(1));
        cuestionario.vencer(T0.plusHours(1));
        assertThat(cuestionario.getEstado()).isEqualTo(EstadoCuestionario.INCOMPLETO);
    }

    @Test
    void activoVencidoYConAccesosExcedidosPasaASinContestar() {
        for (int i = 0; i < 4; i++) cuestionario.registrarAcceso(T0.plusHours(1));
        cuestionario.vencer(T0.plusHours(73));
        assertThat(cuestionario.getEstado()).isEqualTo(EstadoCuestionario.SIN_CONTESTAR);
    }

    @Test
    void enProcesoQueSuperaLosAccesosPasaAIncompleto() {
        cuestionario.iniciar(T0.plusHours(1));
        for (int i = 0; i < 4; i++) cuestionario.registrarAcceso(T0.plusHours(1));
        cuestionario.vencer(T0.plusHours(1).plusMinutes(10));
        assertThat(cuestionario.getEstado()).isEqualTo(EstadoCuestionario.INCOMPLETO);
    }

    @Test
    void enProcesoVencidoPasaAIncompleto() {
        cuestionario.iniciar(T0.plusHours(1));
        cuestionario.vencer(T0.plusHours(1).plusMinutes(91));
        assertThat(cuestionario.getEstado()).isEqualTo(EstadoCuestionario.INCOMPLETO);
    }

    @Test
    void completarDesdeEnProcesoPasaACompleto() {
        cuestionario.iniciar(T0.plusHours(1));
        LocalDateTime fin = T0.plusHours(1).plusMinutes(30);
        cuestionario.completar(fin);
        assertThat(cuestionario.getEstado()).isEqualTo(EstadoCuestionario.COMPLETO);
        assertThat(cuestionario.getFechaFin()).isEqualTo(fin);
        assertThat(cuestionario.permiteNuevaEvaluacion()).isTrue();
    }

    @Test
    void completarUnCuestionarioActivoEsInvalido() {
        assertThatThrownBy(() -> cuestionario.completar(T0.plusHours(1)))
                .isInstanceOf(TransicionInvalidaException.class);
    }

    @Test
    void unEstadoFinalNoPermiteIniciar() {
        cuestionario.vencer(T0.plusHours(100));
        assertThatThrownBy(() -> cuestionario.iniciar(T0.plusHours(101)))
                .isInstanceOf(TransicionInvalidaException.class);
    }
}