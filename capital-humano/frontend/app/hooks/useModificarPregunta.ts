"use client";

import { useCallback, useEffect, useRef, useState } from 'react';
import { camposDesdeAviso, type CampoPregunta } from './useAltaPregunta';
import {
    ApiError,
    listarOpcionesActivas,
    modificarPregunta,
    obtenerPreguntaPorId,
} from "../services/preguntasApi";
import type {
    ItemOpcionDTO,
    OpcionRespuestaDTO,
    PreguntaDTO,
} from "../types";

export interface AvisoModificar {
    titulo: string;
    detalles: string[];
}

interface FormularioModificar {
    nombre: string;
    enunciado: string;
    descripcion: string;
    opcionRespuestaId: string;
}

const FORMULARIO_INICIAL: FormularioModificar = {
    nombre: "",
    enunciado: "",
    descripcion: "",
    opcionRespuestaId: "",
};

function extraerAviso(error: unknown, fallback: string): AvisoModificar {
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

// Se reutiliza el mismo traductor de mensajes del alta (CU021) para marcar los campos en rojo
export type { CampoPregunta };

export function useModificarPregunta(id: number, onVolver: () => void) {
    const [form, setForm] = useState<FormularioModificar>(FORMULARIO_INICIAL);
    const [competenciaNombre, setCompetenciaNombre] = useState("");
    const [factorNombre, setFactorNombre] = useState("");
    const [factorId, setFactorId] = useState<number | null>(null);

    const [opciones, setOpciones] = useState<OpcionRespuestaDTO[]>([]);
    const [items, setItems] = useState<ItemOpcionDTO[]>([]);
    const opcionOriginalRef = useRef<OpcionRespuestaDTO | null>(null);

    const [cargando, setCargando] = useState(true);
    const [errorCarga, setErrorCarga] = useState<string | null>(null);
    const [guardando, setGuardando] = useState(false);

    const [aviso, setAviso] = useState<AvisoModificar | null>(null);
    const [operacionExitosa, setOperacionExitosa] = useState(false);
    const [enfocarNombreTrigger, setEnfocarNombreTrigger] = useState(0);
    // Campos que se marcan en rojo (flujos 2.A, 2.B y 2.C)
    const [camposConError, setCamposConError] = useState<CampoPregunta[]>([]);

    // Al corregir un campo, deja de marcarse en rojo
    const limpiarError = useCallback((...campos: CampoPregunta[]) => {
        setCamposConError((prev) => prev.filter((c) => !campos.includes(c)));
    }, []);

    // Paso 1: cargar la pregunta a modificar y las opciones de respuesta activas
    useEffect(() => {
        let cancelado = false;

        async function cargarDatos() {
            if (!Number.isFinite(id) || id <= 0) {
                setErrorCarga("El identificador de la pregunta no es válido.");
                setCargando(false);
                return;
            }

            setCargando(true);
            setErrorCarga(null);
            try {
                const [pregunta, opsActivas] = await Promise.all([
                    obtenerPreguntaPorId(id),
                    listarOpcionesActivas(),
                ]);
                if (cancelado) return;

                setCompetenciaNombre((pregunta.competenciaNombre ?? "").toUpperCase());
                setFactorNombre((pregunta.factorNombre ?? "").toUpperCase());
                setFactorId(pregunta.factorId ?? null);

                const opActual = pregunta.opcionRespuesta ?? null;
                opcionOriginalRef.current = opActual;

                // Si la opción actual fue dada de baja luego de crear la pregunta, la incluimos para no perderla en el select
                const catalogoOpciones =
                    opActual && !opsActivas.some((o) => o.id === opActual.id)
                        ? [opActual, ...opsActivas]
                        : opsActivas;
                setOpciones(catalogoOpciones);

                setForm({
                    nombre: (pregunta.nombre ?? "").toUpperCase(),
                    enunciado: (pregunta.enunciado ?? "").toUpperCase(),
                    descripcion: (pregunta.descripcion ?? "").toUpperCase(),
                    opcionRespuestaId: opActual ? String(opActual.id) : "",
                });

                if (opActual) {
                    const ponderacionesGuardadas = new Map<number, number | null>(
                        (opActual.items ?? []).map((it) => [it.id, it.ponderacion ?? null]),
                    );
                    const opCatalogo =
                        catalogoOpciones.find((o) => o.id === opActual.id) ?? opActual;

                    const ordenados = [...opCatalogo.items]
                        .sort((a, b) => a.orden - b.orden)
                        .map((it) => ({
                            ...it,
                            ponderacion: ponderacionesGuardadas.has(it.id)
                                ? (ponderacionesGuardadas.get(it.id) ?? null)
                                : null,
                        }));
                    setItems(ordenados);
                } else {
                    setItems([]);
                }
            } catch (error) {
                if (cancelado) return;
                const info = extraerAviso(
                    error,
                    "No se pudo cargar la pregunta solicitada.",
                );
                setErrorCarga(info.titulo);
            } finally {
                if (!cancelado) setCargando(false);
            }
        }

        void cargarDatos();
        return () => {
            cancelado = true;
        };
    }, [id]);

    // Requerimiento especial: ingreso literal SIEMPRE en mayúsculas
    const cambiarTexto = useCallback(
        (campo: "nombre" | "enunciado" | "descripcion", valor: string) => {
            setForm((prev) => ({ ...prev, [campo]: valor.toUpperCase() }));
            setAviso(null);
            limpiarError(campo);
        },
        [limpiarError],
    );

    // Al cambiar opción de respuesta, arma la grilla (restaura ponderaciones si vuelve a la original)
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

            const original = opcionOriginalRef.current;
            const esOriginal = original && original.id === seleccionada.id;
            const ponderacionesOriginales = esOriginal
                ? new Map<number, number | null>(
                    (original.items ?? []).map((it) => [it.id, it.ponderacion ?? null]),
                )
                : null;

            const ordenados = [...seleccionada.items]
                .sort((a, b) => a.orden - b.orden)
                .map((it) => ({
                    ...it,
                    ponderacion: ponderacionesOriginales
                        ? (ponderacionesOriginales.get(it.id) ?? null)
                        : null,
                }));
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

    // Paso 2 y 3: presiona Aceptar -> GestorPregunta.modificar(id, dto)
    const aceptar = useCallback(async () => {
        if (guardando || cargando) return;
        setAviso(null);
        setCamposConError([]);

        const opcionSeleccionada = opciones.find(
            (o) => o.id === Number(form.opcionRespuestaId),
        );

        const dto: PreguntaDTO = {
            id,
            factorId,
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
            await modificarPregunta(id, dto);
            setOperacionExitosa(true);
        } catch (error) {
            const avisoError = extraerAviso(
                error,
                "No se pudo modificar la pregunta. Verifique los datos e intente nuevamente.",
            );
            setAviso(avisoError);
            setCamposConError(camposDesdeAviso(avisoError));
            // Flujo 2.C.2: ante duplicado (HTTP 409), volver al punto 2 con foco en el campo Nombre
            if (error instanceof ApiError && error.status === 409) {
                setEnfocarNombreTrigger((n) => n + 1);
            }
        } finally {
            setGuardando(false);
        }
    }, [cargando, factorId, form, guardando, id, items, opciones]);

    const finalizarConExito = useCallback(() => {
        setOperacionExitosa(false);
        onVolver();
    }, [onVolver]);

    const cancelar = useCallback(() => {
        onVolver();
    }, [onVolver]);

    return {
        form,
        competenciaNombre,
        factorNombre,
        opciones,
        items,
        cargando,
        errorCarga,
        guardando,
        aviso,
        operacionExitosa,
        camposConError,
        enfocarNombreTrigger,
        cambiarTexto,
        seleccionarOpcionRespuesta,
        cambiarPonderacion,
        aceptar,
        finalizarConExito,
        cancelar,
        cerrarAviso: () => setAviso(null),
    };
}