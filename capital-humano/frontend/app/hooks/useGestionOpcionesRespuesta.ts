import { useState } from "react";
import { listarOpcionesRespuesta } from "../services/opcionesRespuestaApi";
import type { OpcionRespuestaResponse } from "../types/opcionRespuesta";

// CU024 - Gestionar Opciones de Respuestas
export function useGestionOpcionesRespuesta() {
    const [nombreFiltro, setNombreFiltro] = useState("");
    // null = vista "Búsqueda"; array = vista "Resultados de búsqueda"
    const [resultados, setResultados] = useState<OpcionRespuestaResponse[] | null>(null);
    const [seleccionadaId, setSeleccionadaId] = useState<number | null>(null);
    const [cargando, setCargando] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const cambiarNombreFiltro = (valor: string) => {
        setError(null);
        setNombreFiltro(valor.toUpperCase());
    };

    const cerrarError = () => setError(null);

    // Paso 3: con el nombre vacío no es un error, el backend devuelve todas las opciones activas.
    const buscar = async () => {
        if (cargando) return;
        setError(null);
        try {
            setCargando(true);
            const lista = await listarOpcionesRespuesta(nombreFiltro);
            setResultados(lista);
            setSeleccionadaId(null);
        } catch (err) {
            if (err instanceof Error) {
                setError(err.message);
            } else {
                setError("Ocurrió un error al buscar las opciones de respuesta.");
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

    // Paso 5: un segundo click sobre la misma fila la deselecciona.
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
