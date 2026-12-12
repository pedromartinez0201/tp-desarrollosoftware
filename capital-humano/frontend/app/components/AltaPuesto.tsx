"use client";

import type { ChangeEvent, FormEvent } from "react";
import { useRouter } from "next/navigation";
import { useAltaPuesto } from "../hooks/useAltaPuesto";
import Button from "./Button";
import GrillaCompetenciasPuesto from "./GrillaCompetenciasPuesto";

const INPUT_CLASE =
  "w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-slate-500 focus:outline-none disabled:bg-slate-100 disabled:text-slate-400";

export default function AltaPuesto() {
  const router = useRouter();
  const h = useAltaPuesto(() => router.push("/puestos"));

  // Mantiene el texto en MAYÚSCULAS conservando la posición del cursor
  const handleTextoMayusculas =
    (campo: "codigo" | "nombre" | "descripcion" | "empresa") =>
    (e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
      const el = e.target;
      const inicio = el.selectionStart;
      const fin = el.selectionEnd;
      h.cambiarTexto(campo, el.value);
      requestAnimationFrame(() => {
        try {
          el.setSelectionRange(inicio, fin);
        } catch {
          /* ignora si el elemento perdió el foco */
        }
      });
    };

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault();
    h.aceptar();
  };

  return (
    <div className="min-h-screen bg-slate-50">
      <main className="mx-auto max-w-5xl px-4 py-8 sm:px-6">
        <div className="mb-6">
          <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
            Gestión de Puestos
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            Complete los datos para registrar un nuevo puesto o función en el sistema.
          </p>
        </div>

        <form
          noValidate
          onSubmit={handleSubmit}
          className="rounded-xl border border-slate-200 bg-white shadow-sm"
        >
          <div className="border-b border-slate-100 px-6 py-4">
            <h2 className="text-center text-lg font-medium text-slate-900">
              Alta de Puesto
            </h2>
          </div>

          <div className="px-6 py-8">
            <div className="grid gap-8 md:grid-cols-2">
              {/* Columna izquierda: datos básicos del puesto */}
              <div className="space-y-4">
                <div>
                  <label
                    htmlFor="codigo"
                    className="mb-1 block text-sm font-medium text-slate-700"
                  >
                    Código (*)
                  </label>
                  <input
                    id="codigo"
                    type="text"
                    value={h.form.codigo}
                    disabled={h.guardando}
                    placeholder="EJ: P004"
                    onChange={handleTextoMayusculas("codigo")}
                    className={INPUT_CLASE}
                  />
                </div>

                <div>
                  <label
                    htmlFor="nombre"
                    className="mb-1 block text-sm font-medium text-slate-700"
                  >
                    Nombre del Puesto (*)
                  </label>
                  <input
                    id="nombre"
                    type="text"
                    value={h.form.nombre}
                    disabled={h.guardando}
                    placeholder="EJ: DESARROLLADOR FULL STACK"
                    onChange={handleTextoMayusculas("nombre")}
                    className={INPUT_CLASE}
                  />
                </div>

                <div>
                  <label
                    htmlFor="empresa"
                    className="mb-1 block text-sm font-medium text-slate-700"
                  >
                    Empresa (*)
                  </label>
                  <input
                    id="empresa"
                    type="text"
                    value={h.form.empresa}
                    disabled={h.guardando}
                    placeholder="EJ: TECH SOLUTIONS"
                    onChange={handleTextoMayusculas("empresa")}
                    className={INPUT_CLASE}
                  />
                </div>

                <div>
                  <label
                    htmlFor="descripcion"
                    className="mb-1 block text-sm font-medium text-slate-700"
                  >
                    Descripción (*)
                  </label>
                  <textarea
                    id="descripcion"
                    rows={4}
                    value={h.form.descripcion}
                    disabled={h.guardando}
                    placeholder="INGRESE LA DESCRIPCIÓN DEL PUESTO"
                    onChange={handleTextoMayusculas("descripcion")}
                    className={INPUT_CLASE}
                  />
                </div>
              </div>

              {/* Columna derecha: características del puesto (competencias + ponderación) */}
              <div>
                <GrillaCompetenciasPuesto
                  competenciasDisponibles={h.competenciasDisponibles}
                  competenciaSeleccionadaId={h.competenciaSeleccionadaId}
                  ponderacionInput={h.ponderacionInput}
                  caracteristicas={h.caracteristicas}
                  cargando={h.cargandoCompetencias}
                  deshabilitado={h.guardando}
                  onCambiarCompetencia={h.setCompetenciaSeleccionadaId}
                  onCambiarPonderacionInput={h.setPonderacionInput}
                  onAgregar={h.agregarCompetencia}
                  onCambiarPonderacionFila={h.cambiarPonderacionFila}
                  onQuitar={h.quitarCompetencia}
                />
              </div>
            </div>

            {/* Flujo 2.A / 2.B: mensaje de error sin tapar campos ni botones */}
            {h.aviso && (
              <div
                role="alert"
                className="mt-6 flex items-start justify-between gap-4 rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800"
              >
                <div>
                  <p className="font-medium">{h.aviso.titulo}</p>
                  {h.aviso.detalles.length > 0 && (
                    <ul className="mt-1 list-disc pl-5">
                      {h.aviso.detalles.map((detalle) => (
                        <li key={detalle}>{detalle}</li>
                      ))}
                    </ul>
                  )}
                </div>
                <button
                  type="button"
                  onClick={h.cerrarAviso}
                  aria-label="Cerrar mensaje"
                  className="font-semibold text-red-600 hover:text-red-800"
                >
                  ×
                </button>
              </div>
            )}

            <p className="mt-6 text-xs text-slate-500">
              (*) Todos los campos son obligatorios
            </p>
          </div>

          <footer className="flex items-center justify-end gap-3 border-t border-slate-100 px-6 py-4">
            <Button type="submit" disabled={h.guardando}>
              {h.guardando ? "Guardando..." : "Aceptar"}
            </Button>
            <Button
              type="button"
              variant="secondary"
              disabled={h.guardando}
              onClick={h.cancelar}
            >
              Cancelar
            </Button>
          </footer>
        </form>
      </main>

      {/* Pasos 3, 4 y 5: Cartel de confirmación tras crear el puesto */}
      {h.puestoCreado && (
        <div
          role="dialog"
          aria-modal="true"
          aria-labelledby="titulo-puesto-creado"
          className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-4"
        >
          <div className="w-full max-w-md rounded-xl border border-slate-200 bg-white p-6 shadow-lg">
            <h3
              id="titulo-puesto-creado"
              className="text-lg font-semibold text-slate-900"
            >
              Puesto registrado
            </h3>
            <p className="mt-2 text-sm text-slate-600">
              El puesto{" "}
              <span className="font-semibold text-slate-900">
                {h.puestoCreado}
              </span>{" "}
              se ha creado correctamente. ¿Desea cargar otro?
            </p>
            <div className="mt-6 flex justify-end gap-3">
              <Button
                type="button"
                variant="secondary"
                onClick={h.cancelar}
              >
                NO
              </Button>
              <Button
                type="button"
                autoFocus
                onClick={h.confirmarCargarOtro}
              >
                SÍ
              </Button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}