"use client";

import { useCallback, useState } from "react";
import { ApiError, buscarPuestos } from "../services/puestosApi";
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
  const [criterios, setCriterios] = useState<CriteriosBusquedaPuesto>(
    CRITERIOS_PUESTO_VACIOS,
  );
  // null = vista "Búsqueda"; array = vista "Resultados de búsqueda"
  const [resultados, setResultados] = useState<PuestoDTO[] | null>(null);
  const [seleccionadaId, setSeleccionadaId] = useState<number | null>(null);
  const [cargando, setCargando] = useState(false);
  const [mensaje, setMensaje] = useState<Mensaje | null>(null);

  const puedeBuscar = Object.values(criterios).some((v) => v.trim() !== "");
  const seleccionado =
    resultados?.find((p) => p.id === seleccionadaId) ?? null;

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
    setCargando(true);
    try {
      const data = await buscarPuestos(criterios);
      setResultados(data);
      setSeleccionadaId(null);
    } catch (error) {
      setMensaje({ tipo: "error", texto: textoDeError(error) });
    } finally {
      setCargando(false);
    }
  }, [cargando, puedeBuscar, criterios]);

  const nuevaBusqueda = useCallback(() => {
    setResultados(null);
    setSeleccionadaId(null);
    setMensaje(null);
  }, []);

  return {
    criterios,
    resultados,
    seleccionado,
    seleccionadaId,
    cargando,
    mensaje,
    puedeBuscar,
    cambiarCriterio,
    buscar,
    nuevaBusqueda,
    seleccionar: setSeleccionadaId,
    cerrarMensaje: () => setMensaje(null),
  };
}