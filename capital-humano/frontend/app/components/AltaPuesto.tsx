"use client";

import type { ChangeEvent, FormEvent } from "react";
import { useRouter } from "next/navigation";
import { useAltaPuesto, type CampoPuesto } from "../hooks/useAltaPuesto";
import Button from "./Button";
import CargarOtroDialog from "./CargarOtroDialog";
import GrillaCompetenciasPuesto from "./GrillaCompetenciasPuesto";

const INPUT_BASE =
  "w-full rounded-lg border px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:outline-none disabled:bg-slate-100 disabled:text-slate-400";
const BORDE_NORMAL = "border-slate-300 bg-white focus:border-slate-500";
const BORDE_ERROR = "border-red-500 bg-red-50 focus:border-red-600";

export default function AltaPuesto() {
  const router = useRouter();
  const h = useAltaPuesto(() => router.push("/puestos"));

  // Flujos 2.A / 2.B: los campos con error se muestran con borde rojo
  const tieneError = (campo: CampoPuesto) => h.camposConError.includes(campo);
  const claseCampo = (campo: CampoPuesto) =>
    `${INPUT_BASE} ${tieneError(campo) ? BORDE_ERROR : BORDE_NORMAL}`;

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
                    aria-invalid={tieneError("codigo")}
                    className={claseCampo("codigo")}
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
                    aria-invalid={tieneError("nombre")}
                    className={claseCampo("nombre")}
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
                    aria-invalid={tieneError("empresa")}
                    className={claseCampo("empresa")}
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
                    aria-invalid={tieneError("descripcion")}
                    className={claseCampo("descripcion")}
                  />
                </div>
              </div>

              {/* Columna derecha: características del puesto (competencias + ponderación) */}
              {/* Características del puesto: si faltan o tienen errores, se marca el bloque en rojo */}
              <div
                className={
                  tieneError("caracteristicas")
                    ? "rounded-lg p-2 ring-2 ring-red-500"
                    : ""
                }
              >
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
      <CargarOtroDialog
        abierto={Boolean(h.puestoCreado)}
        titulo="Puesto registrado"
        resaltar="registrado"
        prefijo="El puesto"
        nombre={h.puestoCreado ?? ""}
        pregunta="¿Desea cargar otro?"
        onSi={h.confirmarCargarOtro}
        onNo={h.cancelar}
      />
    </div>
  );
}