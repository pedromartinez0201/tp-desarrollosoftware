"use client";

import { useCallback, useRef, useState } from "react";
import { CONSULTOR_POR_DEFECTO } from "../config/navigation";
import { useSession } from "../context/SessionContext";
import {
  ApiError,
  buscarPuestos,
  eliminarPuesto,
} from "../services/puestosApi";
import type { Mensaje } from "../types";
import {
  CRITERIOS_PUESTO_VACIOS,
  type CriteriosBusquedaPuesto,
  type PuestoDTO,
} from "../types/puesto";

function textoDeError(error: unknown): string {
  if (error instanceof ApiError) return error.message;
  return "No se pudo conectar con el servidor. Verifique su conexión e intente nuevamente.";
}

export function useGestionPuestos() {
  const { sesion } = useSession();
  const [criterios, setCriterios] = useState<CriteriosBusquedaPuesto>(
    CRITERIOS_PUESTO_VACIOS,
  );
  // null = vista "Búsqueda"; array = vista "Resultados de búsqueda"
  const [resultados, setResultados] = useState<PuestoDTO[] | null>(null);
  const [seleccionadaId, setSeleccionadaId] = useState<number | null>(null);
  const [cargando, setCargando] = useState(false);
  const [eliminando, setEliminando] = useState(false);
  const [confirmandoBaja, setConfirmandoBaja] = useState(false);
  const [mensaje, setMensaje] = useState<Mensaje | null>(null);
  const ultimosCriterios = useRef<CriteriosBusquedaPuesto | null>(null);

  const puedeBuscar = Object.values(criterios).some((v) => v.trim() !== "");
  const seleccionado =
    resultados?.find((p) => p.id === seleccionadaId) ?? null;

  const ejecutarBusqueda = useCallback(async (c: CriteriosBusquedaPuesto) => {
    setCargando(true);
    try {
      const data = await buscarPuestos(c);
      ultimosCriterios.current = c;
      setResultados(data);
      setSeleccionadaId(null);
    } catch (error) {
      setMensaje({ tipo: "error", texto: textoDeError(error) });
    } finally {
      setCargando(false);
    }
  }, []);

  const cambiarCriterio = useCallback(
    (campo: keyof CriteriosBusquedaPuesto, valor: string) => {
      setCriterios((prev) => ({ ...prev, [campo]: valor }));
      setMensaje((prev) => (prev?.tipo === "error" ? null : prev));
    },
    [],
  );

  const buscar = useCallback(async () => {
    if (cargando) return;
    if (!puedeBuscar) {
      setMensaje({
        tipo: "error",
        texto: "Debe ingresar al menos un dato para realizar la búsqueda.",
      });
      return;
    }

    setMensaje(null);
    await ejecutarBusqueda({ ...criterios });
  }, [cargando, puedeBuscar, criterios, ejecutarBusqueda]);

  const nuevaBusqueda = useCallback(() => {
    setResultados(null);
    setSeleccionadaId(null);
    setMensaje(null);
  }, []);

  const solicitarBaja = useCallback(() => {
    if (seleccionadaId !== null) setConfirmandoBaja(true);
  }, [seleccionadaId]);

  const cancelarBaja = useCallback(() => setConfirmandoBaja(false), []);

  // CU011: elimina lógicamente el puesto, registra auditoría y actualiza la grilla
  const confirmarBaja = useCallback(async () => {
    if (!seleccionado || seleccionado.id == null) return;
    setEliminando(true);
    try {
      const usuarioActual = sesion?.nombre ?? CONSULTOR_POR_DEFECTO;
      await eliminarPuesto(seleccionado.id, usuarioActual);
      setConfirmandoBaja(false);
      setMensaje({
        tipo: "exito",
        texto: `Los datos del puesto ${seleccionado.nombre} han sido eliminados del sistema.`,
      });
      if (ultimosCriterios.current) {
        await ejecutarBusqueda(ultimosCriterios.current);
      }
    } catch (error) {
      setConfirmandoBaja(false);
      setMensaje({ tipo: "error", texto: textoDeError(error) });
    } finally {
      setEliminando(false);
    }
  }, [seleccionado, sesion, ejecutarBusqueda]);

  return {
    criterios,
    resultados,
    seleccionado,
    seleccionadaId,
    cargando,
    eliminando,
    confirmandoBaja,
    mensaje,
    puedeBuscar,
    cambiarCriterio,
    buscar,
    nuevaBusqueda,
    seleccionar: setSeleccionadaId,
    solicitarBaja,
    cancelarBaja,
    confirmarBaja,
    cerrarMensaje: () => setMensaje(null),
  };
}