"use client";

import { useRef } from "react";
import { useImportarCandidatos } from "../hooks/useImportarCandidatos";

export default function ImportarCandidatos() {
  const inputRef = useRef<HTMLInputElement | null>(null);
  const {
    archivo,
    cargando,
    errorGeneral,
    erroresDetalle,
    estadistica,
    seleccionarArchivo,
    importar,
    volverAlMenu,
  } = useImportarCandidatos();

  return (
    <main className="mx-auto max-w-4xl px-4 py-10 sm:px-6">
      <div className="mb-6">
        <span className="text-xs font-semibold uppercase tracking-wide text-blue-600">
          CU006
        </span>
        <h1 className="mt-1 text-2xl font-semibold tracking-tight text-slate-900">
          Importar Candidatos
        </h1>
        <p className="mt-1 text-sm text-slate-500">
          Seleccione el archivo CSV generado por el sistema de Gestión de Candidatos y CV
          (campos separados por punto y coma <code>;</code>).
        </p>
      </div>

      {errorGeneral && (
        <div
          role="alert"
          className="mb-6 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-800"
        >
          <p className="font-semibold">{errorGeneral}</p>
          {erroresDetalle.length > 0 && (
            <ul className="mt-2 list-disc space-y-1 pl-5 text-xs text-red-700">
              {erroresDetalle.map((detalle, idx) => (
                <li key={idx}>{detalle}</li>
              ))}
            </ul>
          )}
        </div>
      )}

      {!estadistica ? (
        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
          {/* Sin archivo o con extensión inválida: el recuadro de selección se marca en rojo */}
          <div
            className={`rounded-lg border-2 border-dashed p-6 text-center ${
              errorGeneral && !archivo ? "border-red-500 bg-red-50" : "border-slate-300 bg-slate-50"
            }`}
          >
            <label
              htmlFor="archivo-csv"
              className="block text-sm font-medium text-slate-700"
            >
              Archivo CSV de candidatos
            </label>
            <p className="mt-1 text-xs text-slate-500">
              Columnas esperadas: Nro candidato; Apellido; Nombre; Nro documento; Tipo
              documento; Fecha de nacimiento; Género; Nacionalidad; Email; Escolaridad;
              Eliminado
            </p>

            <div className="mt-4 flex flex-col items-center justify-center gap-2">
              <input
                ref={inputRef}
                id="archivo-csv"
                type="file"
                accept=".csv,text/csv"
                disabled={cargando}
                onChange={(e) => seleccionarArchivo(e.target.files?.[0] ?? null)}
                className="block w-full max-w-md text-sm text-slate-700 file:mr-4 file:cursor-pointer file:rounded-lg file:border-0 file:bg-blue-600 file:px-4 file:py-2 file:text-sm file:font-semibold file:text-white hover:file:bg-blue-700 disabled:opacity-50"
              />
              {archivo && (
                <p className="text-xs text-slate-600">
                  Archivo seleccionado:{" "}
                  <span className="font-semibold text-slate-900">{archivo.name}</span> (
                  {(archivo.size / 1024).toFixed(1)} KB)
                </p>
              )}
            </div>
          </div>

          {cargando && (
            <div className="mt-5 space-y-2" aria-live="polite">
              <div className="flex justify-between text-xs font-medium text-blue-700">
                <span>Procesando registros e importando candidatos...</span>
                <span>En curso</span>
              </div>
              <div className="h-2.5 w-full overflow-hidden rounded-full bg-blue-100">
                <div className="h-2.5 w-full animate-pulse rounded-full bg-blue-600" />
              </div>
            </div>
          )}

          <div className="mt-6 flex items-center justify-end gap-3 border-t border-slate-100 pt-4">
            <button
              type="button"
              onClick={volverAlMenu}
              className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
            >
              Cancelar
            </button>
            <button
              type="button"
              onClick={importar}
              disabled={cargando || !archivo}
              className="rounded-lg bg-blue-600 px-5 py-2 text-sm font-semibold text-white shadow-sm transition hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
            >
              {cargando ? "Importando..." : "Importar"}
            </button>
          </div>
        </section>
      ) : (
        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
          <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-4 text-emerald-900">
            <h2 className="text-base font-semibold">
              Importación de candidatos realizada con éxito
            </h2>
            <p className="mt-1 text-xs text-emerald-800">
              Resumen de operaciones aplicadas sobre la base de datos:
            </p>

            <div className="mt-4 grid gap-4 sm:grid-cols-3">
              <div className="rounded-lg border border-emerald-200 bg-white p-4 text-center">
                <span className="block text-2xl font-bold text-emerald-700">
                  {estadistica.candidatosCreados}
                </span>
                <span className="mt-1 block text-xs font-medium text-slate-600">
                  Candidatos creados
                </span>
              </div>

              <div className="rounded-lg border border-blue-200 bg-white p-4 text-center">
                <span className="block text-2xl font-bold text-blue-700">
                  {estadistica.candidatosActualizados}
                </span>
                <span className="mt-1 block text-xs font-medium text-slate-600">
                  Candidatos actualizados
                </span>
              </div>

              <div className="rounded-lg border border-amber-200 bg-white p-4 text-center">
                <span className="block text-2xl font-bold text-amber-700">
                  {estadistica.candidatosEliminados}
                </span>
                <span className="mt-1 block text-xs font-medium text-slate-600">
                  Candidatos eliminados
                </span>
              </div>
            </div>
          </div>

          <div className="mt-6 flex justify-end">
            <button
              type="button"
              onClick={volverAlMenu}
              className="rounded-lg bg-blue-600 px-6 py-2 text-sm font-semibold text-white shadow-sm transition hover:bg-blue-700"
            >
              Aceptar
            </button>
          </div>
        </section>
      )}
    </main>
  );
}