import { useState } from "react";
import type { FactorDTO } from "../types";
import { ApiError } from "../services/competenciasApi";
import { buscarFactores } from "../services/factoresApi";

export function useGestionFactores() {
    const [nombreCompetenciaFiltro, setNombreCompetenciaFiltro] = useState("");
    const [nombreFactorFiltro, setNombreFactorFiltro] = useState("");
    const [resultados, setResultados] = useState<FactorDTO[] | null>(null);
    const [seleccionadoId, setSeleccionadoId] = useState<number | null>(null);
    const [cargando, setCargando] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const cambiarNombreCompetenciaFiltro = (valor: string) => {
        setError(null);
        setNombreCompetenciaFiltro(valor.toUpperCase());
    };

    const cambiarNombreFactorFiltro = (valor: string) => {
        setError(null);
        setNombreFactorFiltro(valor.toUpperCase());
    };

    const cerrarError = () => setError(null);

    const buscar = async () => {
        setError(null);
        try {
            setCargando(true);
            const lista = await buscarFactores(nombreCompetenciaFiltro, nombreFactorFiltro);
            setResultados(lista);
            setSeleccionadoId(null);
        } catch (err) {
            if (err instanceof ApiError) {
                setError(err.message);
            } else if (err instanceof Error) {
                setError(err.message);
            } else {
                setError("Ocurrió un error al buscar los factores.");
            }
        } finally {
            setCargando(false);
        }
    };

    const nuevaBusqueda = () => {
        setResultados(null);
        setSeleccionadoId(null);
        setError(null);
    };

    const seleccionar = (id: number) => {
        setSeleccionadoId((prev) => (prev === id ? null : id));
    };

    return {
        nombreCompetenciaFiltro,
        nombreFactorFiltro,
        resultados,
        seleccionadoId,
        cargando,
        error,
        cambiarNombreCompetenciaFiltro,
        cambiarNombreFactorFiltro,
        cerrarError,
        buscar,
        nuevaBusqueda,
        seleccionar,
    };
}