"use client";

import type { KeyboardEvent } from "react";
import type { CompetenciaDTO } from "../types";
import type { CompetenciaPuestoItem } from "../types/puesto";
import Button from "./Button";

interface GrillaCompetenciasPuestoProps {
  competenciasDisponibles: CompetenciaDTO[];
  competenciaSeleccionadaId: string;
  ponderacionInput: string;
  caracteristicas: CompetenciaPuestoItem[];
  cargando: boolean;
  deshabilitado: boolean;
  onCambiarCompetencia: (id: string) => void;
  onCambiarPonderacionInput: (valor: string) => void;
  onAgregar: () => void;
  onCambiarPonderacionFila: (competenciaId: number, valor: string) => void;
  onQuitar: (competenciaId: number) => void;
}

const INPUT_CLASE =
  "w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-slate-500 focus:outline-none disabled:bg-slate-100 disabled:text-slate-400";

export default function GrillaCompetenciasPuesto({
  competenciasDisponibles,
  competenciaSeleccionadaId,
  ponderacionInput,
  caracteristicas,
  cargando,
  deshabilitado,
  onCambiarCompetencia,
  onCambiarPonderacionInput,
  onAgregar,
  onCambiarPonderacionFila,
  onQuitar,
}: GrillaCompetenciasPuestoProps) {
  const handleKeyDownPonderacion = (e: KeyboardEvent<HTMLInputElement>) => {
    if (e.key === "Enter") {
      e.preventDefault();
      onAgregar();
    }
  };

  return (
    <div className="space-y-4">
      <div>
        <h3 className="text-sm font-medium text-slate-700">
          Características del Puesto (*)
        </h3>
        <p className="mt-0.5 text-xs text-slate-500">
          Seleccione las competencias requeridas y su ponderación (0 a 10).
        </p>
      </div>

      {/* Selector para agregar competencia + ponderación */}
      <div className="grid gap-3 sm:grid-cols-[1fr_110px_auto] sm:items-end">
        <div>
          <label
            htmlFor="competenciaPuesto"
            className="mb-1 block text-xs font-medium text-slate-600"
          >
            Competencia
          </label>
          <select
            id="competenciaPuesto"
            value={competenciaSeleccionadaId}
            disabled={cargando || deshabilitado || competenciasDisponibles.length === 0}
            onChange={(e) => onCambiarCompetencia(e.target.value)}
            className={INPUT_CLASE}
          >
            <option value="">
              {cargando
                ? "Cargando competencias..."
                : competenciasDisponibles.length === 0
                  ? "No hay más competencias disponibles"
                  : "Seleccione una competencia..."}
            </option>
            {competenciasDisponibles.map((c) => (
              <option key={c.id} value={c.id}>
                {c.nombre}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label
            htmlFor="ponderacionCompetencia"
            className="mb-1 block text-xs font-medium text-slate-600"
          >
            Ponderación
          </label>
          <input
            id="ponderacionCompetencia"
            type="number"
            min={0}
            max={10}
            step={1}
            placeholder="0 - 10"
            value={ponderacionInput}
            disabled={deshabilitado}
            onChange={(e) => onCambiarPonderacionInput(e.target.value)}
            onKeyDown={handleKeyDownPonderacion}
            className={INPUT_CLASE}
          />
        </div>

        <Button
          type="button"
          variant="secondary"
          disabled={deshabilitado || competenciasDisponibles.length === 0}
          onClick={onAgregar}
        >
          Agregar
        </Button>
      </div>

      {/* Tabla de competencias asignadas al puesto */}
      <div className="overflow-hidden rounded-lg border border-slate-200">
        <table className="w-full text-left text-sm">
          <thead className="border-b border-slate-200 bg-slate-50 text-xs font-semibold uppercase text-slate-600">
            <tr>
              <th className="px-3 py-2.5">Competencia</th>
              <th className="w-32 px-3 py-2.5 text-center">Ponderación</th>
              <th className="w-24 px-3 py-2.5 text-center">Acción</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200 bg-white">
            {caracteristicas.length === 0 ? (
              <tr>
                <td
                  colSpan={3}
                  className="px-3 py-6 text-center text-xs text-slate-400"
                >
                  Aún no se agregaron competencias al puesto.
                </td>
              </tr>
            ) : (
              caracteristicas.map((item) => (
                <tr key={item.competenciaId}>
                  <td className="px-3 py-2 font-medium text-slate-800">
                    {item.competenciaNombre}
                  </td>
                  <td className="px-3 py-2 text-center">
                    <input
                      type="number"
                      min={0}
                      max={10}
                      step={1}
                      aria-label={`Ponderación para ${item.competenciaNombre}`}
                      value={item.ponderacion ?? ""}
                      disabled={deshabilitado}
                      onChange={(e) =>
                        onCambiarPonderacionFila(
                          item.competenciaId,
                          e.target.value,
                        )
                      }
                      className="w-20 rounded-md border border-slate-300 px-2 py-1 text-center text-sm text-slate-900 focus:border-slate-500 focus:outline-none"
                    />
                  </td>
                  <td className="px-3 py-2 text-center">
                    <button
                      type="button"
                      disabled={deshabilitado}
                      onClick={() => onQuitar(item.competenciaId)}
                      title="Quitar competencia"
                      aria-label={`Quitar ${item.competenciaNombre}`}
                      className="inline-flex items-center justify-center rounded-md p-1.5 text-red-600 transition-colors hover:bg-red-50 hover:text-red-700 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-red-500 disabled:cursor-not-allowed disabled:text-slate-400 disabled:hover:bg-transparent"
                    >
                      <svg
                        xmlns="http://www.w3.org/2000/svg"
                        viewBox="0 0 24 24"
                        fill="none"
                        stroke="currentColor"
                        strokeWidth={1.8}
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        className="h-4 w-4"
                        aria-hidden="true"
                      >
                        <path d="M3 6h18" />
                        <path d="M8 6V4a1 1 0 0 1 1-1h6a1 1 0 0 1 1 1v2" />
                        <path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6" />
                        <path d="M10 11v6" />
                        <path d="M14 11v6" />
                      </svg>
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}