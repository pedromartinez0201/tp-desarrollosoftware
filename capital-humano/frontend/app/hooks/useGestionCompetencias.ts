"use client";

import { useCallback, useRef, useState } from "react";
import { CONSULTOR_POR_DEFECTO } from "../config/navigation";
import { useSession } from "../context/SessionContext";
import {
    ApiError,
    buscarCompetencias,
    eliminarCompetencia,
} from "../services/competenciasApi";
import type { CompetenciaDTO, Mensaje } from "../types";

export function useGestionCompetencias() {
    const { sesion } = useSession();
    const [nombreFiltro, setNombreFiltro] = useState("");
    const [resultados, setResultados] = useState<CompetenciaDTO[] | null>(null);
    const [seleccionadaId, setSeleccionadaId] = useState<number | null>(null);
    const [cargando, setCargando] = useState(false);
    const [eliminando, setEliminando] = useState(false);
    const [confirmandoBaja, setConfirmandoBaja] = useState(false);
    const [mensaje, setMensaje] = useState<Mensaje | null>(null);
    const ultimoFiltro = useRef<string>("");

    const seleccionada =
        resultados?.find((c) => c.id === seleccionadaId) ?? null;

    const cambiarNombreFiltro = (valor: string) => {
        setMensaje((prev) => (prev?.tipo === "error" ? null : prev));
        setNombreFiltro(valor.toUpperCase());
    };

    const cerrarMensaje = () => setMensaje(null);

    const ejecutarBusqueda = useCallback(async (filtro: string) => {
        try {
            setCargando(true);
            const lista = await buscarCompetencias(filtro);
            ultimoFiltro.current = filtro;
            setResultados(lista);
            setSeleccionadaId(null);
        } catch (err) {
            const texto =
                err instanceof ApiError || err instanceof Error
                    ? err.message
                    : "Ocurrió un error al buscar las competencias.";
            setMensaje({ tipo: "error", texto });
        } finally {
            setCargando(false);
        }
    }, []);

    const buscar = async () => {
        setMensaje(null);
        await ejecutarBusqueda(nombreFiltro);
    };

    const nuevaBusqueda = () => {
        setResultados(null);
        setSeleccionadaId(null);
        setMensaje(null);
    };

    const seleccionar = (id: number) => {
        setSeleccionadaId((prev) => (prev === id ? null : id));
    };

    const solicitarBaja = () => {
        if (seleccionadaId !== null) setConfirmandoBaja(true);
    };

    const cancelarBaja = () => {
        if (!eliminando) setConfirmandoBaja(false);
    };

    // CU015: elimina lógicamente la competencia, registra auditoría y actualiza la grilla
    const confirmarBaja = async () => {
        if (!seleccionada) return;
        setEliminando(true);
        try {
            const usuarioActual = sesion?.nombre ?? CONSULTOR_POR_DEFECTO;
            await eliminarCompetencia(seleccionada.id, usuarioActual);
            setConfirmandoBaja(false);
            setMensaje({
                tipo: "exito",
                texto: `Los datos de la competencia ${seleccionada.nombre} han sido eliminados del sistema.`,
            });
            await ejecutarBusqueda(ultimoFiltro.current);
        } catch (err) {
            setConfirmandoBaja(false);
            const texto =
                err instanceof ApiError || err instanceof Error
                    ? err.message
                    : "Ocurrió un error al eliminar la competencia.";
            setMensaje({ tipo: "error", texto });
        } finally {
            setEliminando(false);
        }
    };

    return {
        nombreFiltro,
        resultados,
        seleccionada,
        seleccionadaId,
        cargando,
        eliminando,
        confirmandoBaja,
        mensaje,
        cambiarNombreFiltro,
        cerrarMensaje,
        buscar,
        nuevaBusqueda,
        seleccionar,
        solicitarBaja,
        cancelarBaja,
        confirmarBaja,
    };
}