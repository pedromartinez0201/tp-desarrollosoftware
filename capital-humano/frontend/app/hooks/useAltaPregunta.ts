"use client";

import { useCallback, useEffect, useState } from "react";
import {
  ApiError,
  buscarFactoresPorCompetencia,
  darAltaPregunta,
  generarPreguntaConIA,
  listarCompetencias,
  listarOpcionesActivas,
} from "../services/preguntasApi";
import type {
  CompetenciaDTO,
  FactorDTO,
  ItemOpcionDTO,
  OpcionRespuestaDTO,
  PreguntaDTO,
} from "../types";

export interface AvisoAlta {
  titulo: string;
  detalles: string[];
}

export type CampoPregunta =
  | "competencia"
  | "factor"
  | "nombre"
  | "enunciado"
  | "descripcion"
  | "opcionRespuesta"
  | "ponderaciones";

// Flujos 2.A, 2.B y 2.C: traduce los mensajes del backend a los campos que se marcan en rojo
export function camposDesdeAviso(aviso: AvisoAlta): CampoPregunta[] {
  const campos = new Set<CampoPregunta>();
  const titulo = aviso.titulo.toLowerCase();

  aviso.detalles.forEach((detalle) => {
    if (detalle.startsWith("Factor")) {
      campos.add("competencia");
      campos.add("factor");
    } else if (detalle === "Competencia") {
      campos.add("competencia");
    } else if (detalle.startsWith("Nombre de Pregunta")) {
      campos.add("nombre");
    } else if (detalle === "Pregunta" || detalle.startsWith("Pregunta (")) {
      campos.add("enunciado");
    } else if (detalle.startsWith("Descripción")) {
      campos.add("descripcion");
    } else if (detalle.startsWith("Opción de Respuesta")) {
      campos.add("opcionRespuesta");
    } else if (detalle.startsWith("Ponderación")) {
      campos.add("ponderaciones");
    }
  });

  // 2.C: la pregunta ya existe (por nombre o por enunciado)
  if (titulo.includes("con ese nombre")) campos.add("nombre");
  if (titulo.includes("con ese enunciado")) campos.add("enunciado");
  // Ponderaciones que no suman 10 o incompletas
  if (titulo.includes("ponderaci")) campos.add("ponderaciones");

  return [...campos];
}

interface FormularioAlta {
  competenciaId: string;
  factorId: string;
  nombre: string;
  enunciado: string;
  descripcion: string;
  opcionRespuestaId: string;
}

const FORMULARIO_VACIO: FormularioAlta = {
  competenciaId: "",
  factorId: "",
  nombre: "",
  enunciado: "",
  descripcion: "",
  opcionRespuestaId: "",
};

function extraerAviso(error: unknown, fallback: string): AvisoAlta {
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

export function useAltaPregunta(onVolver: () => void) {
  const [form, setForm] = useState<FormularioAlta>(FORMULARIO_VACIO);
  const [competencias, setCompetencias] = useState<CompetenciaDTO[]>([]);
  const [factores, setFactores] = useState<FactorDTO[]>([]);
  const [opciones, setOpciones] = useState<OpcionRespuestaDTO[]>([]);
  const [items, setItems] = useState<ItemOpcionDTO[]>([]);

  const [cargandoCatalogos, setCargandoCatalogos] = useState(false);
  const [cargandoFactores, setCargandoFactores] = useState(false);
  const [guardando, setGuardando] = useState(false);
  const [generandoIA, setGenerandoIA] = useState(false);
  const [dialogoIAAbierto, setDialogoIAAbierto] = useState(false);

  const [aviso, setAviso] = useState<AvisoAlta | null>(null);
  const [preguntaCreada, setPreguntaCreada] = useState<string | null>(null);
  // Campos que se marcan en rojo (flujos 2.A, 2.B y 2.C)
  const [camposConError, setCamposConError] = useState<CampoPregunta[]>([]);

  // Al corregir un campo, deja de marcarse en rojo
  const limpiarError = useCallback((...campos: CampoPregunta[]) => {
    setCamposConError((prev) => prev.filter((c) => !campos.includes(c)));
  }, []);

  // Pasos 1 y 2: cargar competencias y opciones de respuesta activas (con sus ítems)
  const cargarCatalogos = useCallback(async () => {
    setCargandoCatalogos(true);
    try {
      const [comps, ops] = await Promise.all([
        listarCompetencias(),
        listarOpcionesActivas(),
      ]);
      setCompetencias(comps);
      setOpciones(ops);
    } catch (error) {
      setAviso(
        extraerAviso(
          error,
          "No se pudieron cargar las competencias y opciones de respuesta.",
        ),
      );
    } finally {
      setCargandoCatalogos(false);
    }
  }, []);

  useEffect(() => {
    cargarCatalogos();
  }, [cargarCatalogos]);

  // Pasos 3 y 4: al elegir competencia, cargar sus factores
  const seleccionarCompetencia = useCallback(async (competenciaId: string) => {
    setForm((prev) => ({ ...prev, competenciaId, factorId: "" }));
    setFactores([]);
    setAviso(null);
    limpiarError("competencia");
    if (!competenciaId) return;

    setCargandoFactores(true);
    try {
      const lista = await buscarFactoresPorCompetencia(Number(competenciaId));
      setFactores(lista);
    } catch (error) {
      setAviso(
        extraerAviso(
          error,
          "No se pudieron cargar los factores de la competencia seleccionada.",
        ),
      );
    } finally {
      setCargandoFactores(false);
    }
  }, [limpiarError]);

  const seleccionarFactor = useCallback((factorId: string) => {
    setForm((prev) => ({ ...prev, factorId }));
    setAviso(null);
    limpiarError("factor");
  }, [limpiarError]);

  // Requerimiento especial: ingreso literal SIEMPRE en mayúsculas
  const cambiarTexto = useCallback(
    (campo: "nombre" | "enunciado" | "descripcion", valor: string) => {
      setForm((prev) => ({ ...prev, [campo]: valor.toUpperCase() }));
      setAviso(null);
      limpiarError(campo);
    },
    [limpiarError],
  );

  // Opt 4.A: al elegir opción de respuesta, arma la grilla desde el catálogo ya cargado
  const seleccionarOpcionRespuesta = useCallback(
    (opcionRespuestaId: string) => {
      setForm((prev) => ({ ...prev, opcionRespuestaId }));
      setAviso(null);
      limpiarError("opcionRespuesta", "ponderaciones");

      const seleccionada = opciones.find(
        (o) => o.id === Number(opcionRespuestaId),
      );
      if (!seleccionada) {
        setItems([]);
        return;
      }

      const ordenados = [...seleccionada.items]
        .sort((a, b) => a.orden - b.orden)
        .map((it) => ({ ...it, ponderacion: null }));
      setItems(ordenados);
    },
    [opciones, limpiarError],
  );

  const cambiarPonderacion = useCallback(
    (itemId: number, valor: string) => {
      const ponderacion = valor === "" ? null : Number(valor);
      setItems((prev) =>
        prev.map((it) => (it.id === itemId ? { ...it, ponderacion } : it)),
      );
      setAviso(null);
      limpiarError("ponderaciones");
    },
    [limpiarError],
  );

  // Opt 1.A: "Generar con IA" -> abre la ventana del CU033
  const abrirDialogoIA = useCallback(() => {
    if (guardando) return;
    setAviso(null);
    setDialogoIAAbierto(true);
  }, [guardando]);

  const cerrarDialogoIA = useCallback(() => {
    setDialogoIAAbierto(false);
  }, []);

  // CU033 pasos 3 a 5: pide la pregunta a la IA, carga los datos en el alta y vuelve al paso 2.
  // Si falla, relanza el error para que la ventana muestre el mensaje que corresponda (2.A o 4.A).
  const generarConIA = useCallback(
    async (
      competenciaId: string,
      factorId: string,
      factoresDeCompetencia: FactorDTO[],
    ) => {
      setGenerandoIA(true);
      try {
        const sugerida = await generarPreguntaConIA(
          Number(competenciaId),
          Number(factorId),
        );
        const opCatalogo = opciones.find(
          (o) => o.id === sugerida.opcionRespuesta?.id,
        );

        setFactores(factoresDeCompetencia);
        setForm({
          competenciaId,
          factorId,
          nombre: (sugerida.nombre ?? "").toUpperCase(),
          enunciado: (sugerida.enunciado ?? "").toUpperCase(),
          descripcion: (sugerida.descripcion ?? "").toUpperCase(),
          opcionRespuestaId: opCatalogo ? String(opCatalogo.id) : "",
        });

        if (opCatalogo) {
          const itemsSugeridos = sugerida.opcionRespuesta?.items ?? [];
          const combinados = [...opCatalogo.items]
            .sort((a, b) => a.orden - b.orden)
            .map((it) => {
              const match = itemsSugeridos.find((x) => x.id === it.id);
              return {
                ...it,
                ponderacion: match?.ponderacion ?? null,
              };
            });
          setItems(combinados);
        } else {
          setItems([]);
        }

        setAviso(null);
        setCamposConError([]);
        setDialogoIAAbierto(false);
      } finally {
        setGenerandoIA(false);
      }
    },
    [opciones],
  );

  // Paso 5: presiona Aceptar -> GestorPregunta.darAlta(dto)
  const aceptar = useCallback(async () => {
    if (guardando || generandoIA) return;
    setAviso(null);
    setCamposConError([]);

    const opcionSeleccionada = opciones.find(
      (o) => o.id === Number(form.opcionRespuestaId),
    );

    const dto: PreguntaDTO = {
      id: null,
      factorId: form.factorId ? Number(form.factorId) : null,
      nombre: form.nombre.trim(),
      enunciado: form.enunciado.trim(),
      descripcion: form.descripcion.trim() ? form.descripcion.trim() : null,
      tipo: null,
      opcionRespuesta: opcionSeleccionada
        ? {
            id: opcionSeleccionada.id,
            nombre: opcionSeleccionada.nombre,
            descripcion: opcionSeleccionada.descripcion,
            items,
          }
        : null,
    };

    setGuardando(true);
    try {
      const creada = await darAltaPregunta(dto);
      setPreguntaCreada(creada.nombre);
    } catch (error) {
      const avisoError = extraerAviso(
        error,
        "No se pudo registrar la pregunta. Verifique los datos e intente nuevamente.",
      );
      setAviso(avisoError);
      setCamposConError(camposDesdeAviso(avisoError));
    } finally {
      setGuardando(false);
    }
  }, [form, generandoIA, guardando, items, opciones]);

  // Paso 8.B: El actor selecciona "SÍ" -> vuelve al paso 1
  const confirmarCargarOtra = useCallback(() => {
    setPreguntaCreada(null);
    setAviso(null);
    setCamposConError([]);
    setForm(FORMULARIO_VACIO);
    setFactores([]);
    setItems([]);
    cargarCatalogos();
  }, [cargarCatalogos]);

  // Paso 8.A ("NO") y Break ("Cancelar") -> vuelve a CU020
  const cancelar = useCallback(() => {
    onVolver();
  }, [onVolver]);

  return {
    form,
    competencias,
    factores,
    opciones,
    items,
    cargandoCatalogos,
    cargandoFactores,
    guardando,
    generandoIA,
    dialogoIAAbierto,
    aviso,
    preguntaCreada,
    camposConError,
    seleccionarCompetencia,
    seleccionarFactor,
    cambiarTexto,
    seleccionarOpcionRespuesta,
    cambiarPonderacion,
    abrirDialogoIA,
    cerrarDialogoIA,
    generarConIA,
    aceptar,
    confirmarCargarOtra,
    cancelar,
    cerrarAviso: () => setAviso(null),
  };
}