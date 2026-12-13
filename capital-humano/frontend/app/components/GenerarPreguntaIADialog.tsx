"use client";

import { useEffect, useRef, useState, type FormEvent } from "react";
import {
  ApiError,
  buscarFactoresPorCompetencia,
} from "../services/preguntasApi";
import { emitirAlertaSonora } from "../services/alertaSonora";
import type { CompetenciaDTO, FactorDTO } from "../types";
import AvisoDialog from "./AvisoDialog";
import Button from "./Button";
import DialogBase from "./dialogos/DialogBase";

/** CU033 4.A: texto exacto del enunciado. */
const MENSAJE_ERROR_SERVICIO =
  "Ocurrió un error al comunicarse con el servicio de IA. Intente nuevamente más tarde";

const SELECT_CLASE =
  "block w-full rounded-lg border px-3 py-2 text-sm text-slate-900 shadow-sm focus:outline-none focus:ring-2 disabled:bg-slate-100 disabled:text-slate-400";
const BORDE_NORMAL =
  "border-slate-300 bg-white focus:border-blue-500 focus:ring-blue-500/20";
const BORDE_ERROR =
  "border-red-300 bg-red-50 focus:border-red-400 focus:ring-red-500/20";

type Campo = "competencia" | "factor";

interface Aviso {
  titulo: string;
  detalles: string[];
}

interface GenerarPreguntaIADialogProps {
  competencias: CompetenciaDTO[];
  /** Competencia y factor ya elegidos en el alta (CU021): se precargan en la ventana. */
  competenciaInicialId: string;
  factorInicialId: string;
  factoresIniciales: FactorDTO[];
  generando: boolean;
  /** Pasos 3 a 5: invoca la IA y carga el resultado en el alta. Lanza el error si falla. */
  onGenerar: (
    competenciaId: string,
    factorId: string,
    factores: FactorDTO[],
  ) => Promise<void>;
  onCancelar: () => void;
}

/** CU033 - Generar pregunta con IA: ventana emergente con Competencia y Factor (paso 1). */
export default function GenerarPreguntaIADialog({
  competencias,
  competenciaInicialId,
  factorInicialId,
  factoresIniciales,
  generando,
  onGenerar,
  onCancelar,
}: GenerarPreguntaIADialogProps) {
  const [competenciaId, setCompetenciaId] = useState(competenciaInicialId);
  const [factorId, setFactorId] = useState(factorInicialId);
  const [factores, setFactores] = useState<FactorDTO[]>(factoresIniciales);
  const [cargandoFactores, setCargandoFactores] = useState(false);
  const [aviso, setAviso] = useState<Aviso | null>(null);
  const [camposConError, setCamposConError] = useState<Campo[]>([]);
  const [errorServicio, setErrorServicio] = useState(false);
  const competenciaRef = useRef<HTMLSelectElement>(null);

  useEffect(() => {
    competenciaRef.current?.focus();
  }, []);

  const borde = (campo: Campo) =>
    camposConError.includes(campo) ? BORDE_ERROR : BORDE_NORMAL;

  // Observación: al seleccionar una Competencia se cargan todos sus Factores
  const seleccionarCompetencia = async (id: string) => {
    setCompetenciaId(id);
    setFactorId("");
    setFactores([]);
    setAviso(null);
    setCamposConError((prev) => prev.filter((c) => c !== "competencia"));
    if (!id) return;

    setCargandoFactores(true);
    try {
      setFactores(await buscarFactoresPorCompetencia(Number(id)));
    } catch {
      setAviso({
        titulo: "No se pudieron cargar los factores de la competencia seleccionada.",
        detalles: [],
      });
    } finally {
      setCargandoFactores(false);
    }
  };

  // Paso 2: presiona "Generar pregunta"
  const generar = async (e: FormEvent) => {
    e.preventDefault();
    if (generando) return;

    // 2.A: detallar TODAS las omisiones y emitir una suave alerta auditiva
    const faltantes: Campo[] = [];
    if (!competenciaId) faltantes.push("competencia");
    if (!factorId) faltantes.push("factor");
    if (faltantes.length > 0) {
      setAviso({
        titulo: "Debe completar todos los campos obligatorios:",
        detalles: faltantes.map((c) =>
          c === "competencia" ? "Competencia" : "Factor",
        ),
      });
      setCamposConError(faltantes);
      emitirAlertaSonora();
      return;
    }

    setAviso(null);
    setCamposConError([]);
    try {
      await onGenerar(competenciaId, factorId, factores);
    } catch (error) {
      // Errores de validación del backend (400/404): se muestran en la ventana, como 2.A
      if (
        error instanceof ApiError &&
        (error.status === 400 || error.status === 404)
      ) {
        setAviso({ titulo: error.message, detalles: error.detalles });
        emitirAlertaSonora();
        return;
      }
      // 4.A: sin conexión con el servicio de IA (503, red caída, etc.)
      setErrorServicio(true);
    }
  };

  return (
    <>
      <DialogBase
        rol="dialog"
        variante="info"
        titulo="Generar pregunta con IA"
        resaltar="IA"
        onSubmit={generar}
        onEscape={generando || errorServicio ? undefined : onCancelar}
        claseCuerpo="text-left"
        botones={
          <>
            <Button variant="secondary" onClick={onCancelar} disabled={generando}>
              Cancelar
            </Button>
            <Button type="submit" disabled={generando}>
              {generando ? "Generando…" : "Generar pregunta"}
            </Button>
          </>
        }
      >
        <p className="text-center">
          Seleccione la competencia y el factor. La IA completará los datos de
          la pregunta para que los revise antes de registrarla.
        </p>

        <div className="mt-5 space-y-4">
          <div>
            <label
              htmlFor="ia-competencia"
              className="mb-1.5 block text-sm font-medium text-slate-700"
            >
              Competencia <span className="text-red-600">*</span>
            </label>
            <select
              id="ia-competencia"
              ref={competenciaRef}
              value={competenciaId}
              disabled={generando}
              onChange={(e) => seleccionarCompetencia(e.target.value)}
              aria-invalid={camposConError.includes("competencia")}
              className={`${SELECT_CLASE} ${borde("competencia")}`}
            >
              <option value="">Seleccione una competencia...</option>
              {competencias.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.nombre}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label
              htmlFor="ia-factor"
              className="mb-1.5 block text-sm font-medium text-slate-700"
            >
              Factor <span className="text-red-600">*</span>
            </label>
            <select
              id="ia-factor"
              value={factorId}
              disabled={!competenciaId || cargandoFactores || generando}
              onChange={(e) => {
                setFactorId(e.target.value);
                setAviso(null);
                setCamposConError((prev) => prev.filter((c) => c !== "factor"));
              }}
              aria-invalid={camposConError.includes("factor")}
              className={`${SELECT_CLASE} ${borde("factor")}`}
            >
              <option value="">
                {cargandoFactores ? "Cargando factores..." : "Seleccione un factor..."}
              </option>
              {factores.map((f) => (
                <option key={f.id} value={f.id}>
                  {f.nombre}
                </option>
              ))}
            </select>
          </div>

          {/* 2.A.1: mensaje dentro de la ventana, sin tapar campos ni botones */}
          {aviso && (
            <div
              role="alert"
              className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800"
            >
              <p className="font-medium">{aviso.titulo}</p>
              {aviso.detalles.length > 0 && (
                <ul className="mt-1 list-disc pl-5">
                  {aviso.detalles.map((detalle) => (
                    <li key={detalle}>{detalle}</li>
                  ))}
                </ul>
              )}
            </div>
          )}

          {generando && (
            <p role="status" className="text-xs text-slate-500">
              Generando la pregunta, esto puede tardar unos segundos...
            </p>
          )}
        </div>
      </DialogBase>

      {/* 4.A: mensaje emergente; al aceptar vuelve a la ventana para reintentar */}
      <AvisoDialog
        abierto={errorServicio}
        variante="error"
        titulo="Servicio de IA no disponible"
        resaltar="no disponible"
        mensaje={MENSAJE_ERROR_SERVICIO}
        onAceptar={() => setErrorServicio(false)}
      />
    </>
  );
}
