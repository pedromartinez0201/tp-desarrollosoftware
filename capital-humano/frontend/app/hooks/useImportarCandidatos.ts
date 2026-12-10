"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import {
  CandidatosApiError,
  importarCandidatosCsv,
} from "../services/candidatosApi";
import type { EstadisticaImportacionDTO } from "../types/candidato";

export function useImportarCandidatos() {
  const router = useRouter();

  const [archivo, setArchivo] = useState<File | null>(null);
  const [cargando, setCargando] = useState(false);
  const [errorGeneral, setErrorGeneral] = useState<string | null>(null);
  const [erroresDetalle, setErroresDetalle] = useState<string[]>([]);
  const [estadistica, setEstadistica] = useState<EstadisticaImportacionDTO | null>(null);

  const seleccionarArchivo = (file: File | null) => {
    setErrorGeneral(null);
    setErroresDetalle([]);
    setEstadistica(null);

    if (!file) {
      setArchivo(null);
      return;
    }

    if (!file.name.toLowerCase().endsWith(".csv")) {
      setArchivo(null);
      setErrorGeneral("El archivo seleccionado debe tener extensión .csv.");
      return;
    }

    setArchivo(file);
  };

  const importar = async () => {
    if (!archivo) {
      setErrorGeneral("Debe seleccionar un archivo CSV antes de presionar Importar.");
      return;
    }

    setCargando(true);
    setErrorGeneral(null);
    setErroresDetalle([]);

    try {
      const resultado = await importarCandidatosCsv(archivo);
      setEstadistica(resultado);
    } catch (err) {
      if (err instanceof CandidatosApiError) {
        setErrorGeneral(err.message);
        setErroresDetalle(err.detalles);
      } else {
        setErrorGeneral(
          err instanceof Error
            ? err.message
            : "No se pudo completar la importación de candidatos."
        );
      }
    } finally {
      setCargando(false);
    }
  };

  const volverAlMenu = () => {
    router.push("/");
  };

  return {
    archivo,
    cargando,
    errorGeneral,
    erroresDetalle,
    estadistica,
    seleccionarArchivo,
    importar,
    volverAlMenu,
  };
}