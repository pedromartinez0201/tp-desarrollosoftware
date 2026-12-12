import { useState } from 'react';
import type { CompetenciaDTO } from "../types";
import { ApiError, buscarCompetencias } from "../services/competenciasApi";

export function useGestionCompetencias() {
    const [nombreFiltro, setNombreFiltro] = useState("");
    const [resultados, setResultados] = useState<CompetenciaDTO[] | null>(null);
    const [seleccionadaId, setSeleccionadaId] = useState<number | null>(null);
    const [cargando, setCargando] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const cambiarNombreFiltro = (valor: string) => {
        setError(null);
        setNombreFiltro(valor.toUpperCase());
    };

    const cerrarError = () => setError(null);

    const buscar = async () => {
        setError(null);
        try {
            setCargando(true);
            const lista = await buscarCompetencias(nombreFiltro);
            setResultados(lista);
            setSeleccionadaId(null);
        } catch (err) {
            if (err instanceof ApiError) {
                setError(err.message);
            } else if (err instanceof Error) {
                setError(err.message);
            } else {
                setError("Ocurrió un error al buscar las competencias.");
            }
        } finally {
            setCargando(false);
        }
    };

    const nuevaBusqueda = () => {
        setResultados(null);
        setSeleccionadaId(null);
        setError(null);
    };

    const seleccionar = (id: number) => {
        setSeleccionadaId((prev) => (prev === id ? null : id));
    };

    return {
        nombreFiltro,
        resultados,
        seleccionadaId,
        cargando,
        error,
        cambiarNombreFiltro,
        cerrarError,
        buscar,
        nuevaBusqueda,
        seleccionar,
    };
}