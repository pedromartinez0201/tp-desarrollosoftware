"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { listarCompetencias } from "../services/preguntasApi";
import { ApiError, darAltaPuesto } from "../services/puestosApi";
import type { CompetenciaDTO } from "../types";
import type { CompetenciaPuestoItem } from "../types/puesto";

export interface AvisoAltaPuesto {
  titulo: string;
  detalles: string[];
}

interface FormularioAltaPuesto {
  codigo: string;
  nombre: string;
  descripcion: string;
  empresa: string;
}

const FORMULARIO_VACIO: FormularioAltaPuesto = {
  codigo: "",
  nombre: "",
  descripcion: "",
  empresa: "",
};

function extraerAviso(error: unknown, fallback: string): AvisoAltaPuesto {
  if (error instanceof ApiError) {
    return {
      titulo: error.message,
      detalles: error.detalles,
    };
  }
  return {
    titulo: fallback,
    detalles: [],
  };
}

export function useAltaPuesto(onVolver: () => void) {
  const [form, setForm] = useState<FormularioAltaPuesto>(FORMULARIO_VACIO);
  const [competenciasCatalogo, setCompetenciasCatalogo] = useState<CompetenciaDTO[]>([]);
  const [competenciaSeleccionadaId, setCompetenciaSeleccionadaId] = useState("");
  const [ponderacionInput, setPonderacionInput] = useState("");
  const [caracteristicas, setCaracteristicas] = useState<CompetenciaPuestoItem[]>([]);

  const [cargandoCompetencias, setCargandoCompetencias] = useState(false);
  const [guardando, setGuardando] = useState(false);
  const [aviso, setAviso] = useState<AvisoAltaPuesto | null>(null);
  const [puestoCreado, setPuestoCreado] = useState<string | null>(null);

  // Paso 1: cargar catálogo de competencias activas
  const cargarCompetencias = useCallback(async () => {
    setCargandoCompetencias(true);
    try {
      const lista = await listarCompetencias();
      setCompetenciasCatalogo(lista);
    } catch (error) {
      setAviso(
        extraerAviso(
          error,
          "No se pudieron cargar las competencias disponibles.",
        ),
      );
    } finally {
      setCargandoCompetencias(false);
    }
  }, []);

  useEffect(() => {
    cargarCompetencias();
  }, [cargarCompetencias]);

  // Observación CU009: cada competencia puede existir una sola vez por puesto
  const competenciasDisponibles = useMemo(() => {
    const usadas = new Set(caracteristicas.map((c) => c.competenciaId));
    return competenciasCatalogo.filter((c) => !usadas.has(c.id));
  }, [competenciasCatalogo, caracteristicas]);

  // Requerimiento especial: ingreso literal SIEMPRE en mayúsculas
  const cambiarTexto = useCallback(
    (campo: keyof FormularioAltaPuesto, valor: string) => {
      setForm((prev) => ({ ...prev, [campo]: valor.toUpperCase() }));
      setAviso(null);
    },
    [],
  );

  const agregarCompetencia = useCallback(() => {
    setAviso(null);
    const errores: string[] = [];

    if (!competenciaSeleccionadaId) {
      errores.push("Debe seleccionar una competencia.");
    }

    const valorTrim = ponderacionInput.trim();
    const num = Number(valorTrim);
    if (
      valorTrim === "" ||
      !Number.isInteger(num) ||
      num < 0 ||
      num > 10
    ) {
      errores.push("La ponderación debe ser un número entero entre 0 y 10.");
    }

    if (errores.length > 0) {
      setAviso({
        titulo: "No se pudo agregar la competencia:",
        detalles: errores,
      });
      return;
    }

    const compId = Number(competenciaSeleccionadaId);
    if (caracteristicas.some((c) => c.competenciaId === compId)) {
      setAviso({
        titulo: "Competencia duplicada",
        detalles: ["Cada competencia puede existir una sola vez para el puesto."],
      });
      return;
    }

    const comp = competenciasCatalogo.find((c) => c.id === compId);
    if (!comp) return;

    setCaracteristicas((prev) => [
      ...prev,
      {
        competenciaId: comp.id,
        competenciaNombre: comp.nombre,
        ponderacion: num,
      },
    ]);
    setCompetenciaSeleccionadaId("");
    setPonderacionInput("");
  }, [
    caracteristicas,
    competenciaSeleccionadaId,
    competenciasCatalogo,
    ponderacionInput,
  ]);

  const cambiarPonderacionFila = useCallback(
    (competenciaId: number, valor: string) => {
      const ponderacion = valor === "" ? null : Number(valor);
      setCaracteristicas((prev) =>
        prev.map((item) =>
          item.competenciaId === competenciaId ? { ...item, ponderacion } : item,
        ),
      );
      setAviso(null);
    },
    [],
  );

  const quitarCompetencia = useCallback((competenciaId: number) => {
    setCaracteristicas((prev) =>
      prev.filter((item) => item.competenciaId !== competenciaId),
    );
    setAviso(null);
  }, []);

  // Paso 2: presiona Aceptar -> GestorPuesto.darAlta(dto)
  const aceptar = useCallback(async () => {
    if (guardando) return;
    setAviso(null);

    setGuardando(true);
    try {
      const creado = await darAltaPuesto({
        codigo: form.codigo.trim(),
        nombre: form.nombre.trim(),
        descripcion: form.descripcion.trim(),
        empresa: form.empresa.trim(),
        competencias: caracteristicas.map((c) => ({
          competenciaId: c.competenciaId,
          ponderacion: c.ponderacion,
        })),
      });
      setPuestoCreado(creado.nombre);
    } catch (error) {
      setAviso(
        extraerAviso(
          error,
          "No se pudo registrar el puesto. Verifique los datos e intente nuevamente.",
        ),
      );
    } finally {
      setGuardando(false);
    }
  }, [caracteristicas, form, guardando]);

  // Paso 5.A: El actor elige "SÍ" -> vuelve al paso 1 con pantalla limpia
  const confirmarCargarOtro = useCallback(() => {
    setPuestoCreado(null);
    setAviso(null);
    setForm(FORMULARIO_VACIO);
    setCompetenciaSeleccionadaId("");
    setPonderacionInput("");
    setCaracteristicas([]);
    cargarCompetencias();
  }, [cargarCompetencias]);

  // Paso 5 ("NO") y Cancelar -> vuelve a CU008
  const cancelar = useCallback(() => {
    onVolver();
  }, [onVolver]);

  return {
    form,
    competenciasDisponibles,
    competenciaSeleccionadaId,
    ponderacionInput,
    caracteristicas,
    cargandoCompetencias,
    guardando,
    aviso,
    puestoCreado,
    setCompetenciaSeleccionadaId,
    setPonderacionInput,
    cambiarTexto,
    agregarCompetencia,
    cambiarPonderacionFila,
    quitarCompetencia,
    aceptar,
    confirmarCargarOtro,
    cancelar,
    cerrarAviso: () => setAviso(null),
  };
}