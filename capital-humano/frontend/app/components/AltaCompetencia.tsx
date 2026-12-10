"use client";

import type { ChangeEvent, FormEvent } from "react";
import { useRouter } from "next/navigation";
import { useAltaCompetencia, type CampoCompetencia } from "../hooks/useAltaCompetencia";
import Button from "./Button";

const INPUT_CLASE =
    "w-full rounded-lg border bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:outline-none disabled:bg-slate-100 disabled:text-slate-400";

const BORDE_NORMAL = "border-slate-300 focus:border-slate-500";
const BORDE_ERROR = "border-red-500 bg-red-50 focus:border-red-600";

// CU013 - Dar de alta Competencia
export default function AltaCompetencia() {
    const router = useRouter();
    const h = useAltaCompetencia();

    // Flujos 2.A / 2.B: los campos con error se muestran con borde rojo
    const claseCampo = (campo: CampoCompetencia) =>
        `${INPUT_CLASE} ${h.camposConError.includes(campo) ? BORDE_ERROR : BORDE_NORMAL}`;

    const handleTextoMayusculas =
        (actualizar: (valor: string) => void) =>
            (e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
                const el = e.target;
                const inicio = el.selectionStart;
                const fin = el.selectionEnd;
                actualizar(el.value);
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
        h.confirmarAlta();
    };

    // "Cancelar" o "NO": el CU termina y vuelve a la pantalla principal
    const volverAlInicio = () => {
        router.push("/");
    };

    return (
        <div className="min-h-screen bg-slate-50">
            <main className="mx-auto max-w-3xl px-4 py-8 sm:px-6">
                <div className="mb-6">
                    <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
                        Gestión de Competencias
                    </h1>
                    <p className="mt-1 text-sm text-slate-500">
                        Complete los datos para registrar una nueva competencia en el sistema.
                    </p>
                </div>

                <form
                    noValidate
                    onSubmit={handleSubmit}
                    className="rounded-xl border border-slate-200 bg-white shadow-sm"
                >
                    <div className="border-b border-slate-100 px-6 py-4">
                        <h2 className="text-center text-lg font-medium text-slate-900">
                            Alta de Competencia
                        </h2>
                    </div>

                    {/* Paso 1: pantalla de alta con Código, Nombre y Descripción */}
                    <div className="space-y-4 px-6 py-8">
                        <div>
                            <label htmlFor="codigo" className="mb-1 block text-sm font-medium text-slate-700">
                                Código (*)
                            </label>
                            <input
                                id="codigo"
                                type="text"
                                autoFocus
                                value={h.codigo}
                                disabled={h.enviando}
                                placeholder="INGRESE EL CÓDIGO DE LA COMPETENCIA"
                                onChange={handleTextoMayusculas(h.actualizarCodigo)}
                                aria-invalid={h.camposConError.includes("codigo")}
                                className={claseCampo("codigo")}
                            />
                        </div>

                        <div>
                            <label htmlFor="nombre" className="mb-1 block text-sm font-medium text-slate-700">
                                Nombre (*)
                            </label>
                            <input
                                id="nombre"
                                type="text"
                                value={h.nombre}
                                disabled={h.enviando}
                                placeholder="INGRESE EL NOMBRE DE LA COMPETENCIA"
                                onChange={handleTextoMayusculas(h.actualizarNombre)}
                                aria-invalid={h.camposConError.includes("nombre")}
                                className={claseCampo("nombre")}
                            />
                        </div>

                        <div>
                            <label htmlFor="descripcion" className="mb-1 block text-sm font-medium text-slate-700">
                                Descripción (*)
                            </label>
                            <textarea
                                id="descripcion"
                                rows={4}
                                value={h.descripcion}
                                disabled={h.enviando}
                                placeholder="INGRESE UNA DESCRIPCIÓN PARA LA COMPETENCIA"
                                onChange={handleTextoMayusculas(h.actualizarDescripcion)}
                                aria-invalid={h.camposConError.includes("descripcion")}
                                className={claseCampo("descripcion")}
                            />
                        </div>

                        {/* Flujos 2.A y 2.B: mensaje de error sin tapar campos ni botones */}
                        {h.aviso && (
                            <div
                                role="alert"
                                className="flex items-start justify-between gap-4 rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800"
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

                        <p className="text-xs text-slate-500">(*) Campos obligatorios</p>
                    </div>

                    <footer className="flex flex-wrap items-center justify-end gap-3 border-t border-slate-100 px-6 py-4">
                        <Button type="submit" disabled={h.enviando}>
                            {h.enviando ? "Guardando..." : "Aceptar"}
                        </Button>
                        <Button type="button" variant="secondary" disabled={h.enviando} onClick={volverAlInicio}>
                            Cancelar
                        </Button>
                    </footer>
                </form>
            </main>

            {/* Pasos 3, 4 y 5: "¿Desea cargar otra?" con botones SÍ / NO */}
            {h.competenciaCreadaNombre && (
                <div
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-competencia-creada"
                    className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-4"
                >
                    <div className="w-full max-w-md rounded-xl border border-slate-200 bg-white p-6 shadow-lg">
                        <h3 id="titulo-competencia-creada" className="text-lg font-semibold text-slate-900">
                            Competencia registrada
                        </h3>
                        <p className="mt-2 text-sm text-slate-600">
                            La competencia{" "}
                            <span className="font-semibold text-slate-900">{h.competenciaCreadaNombre}</span>{" "}
                            se ha creado correctamente. ¿Desea cargar otra?
                        </p>
                        <div className="mt-6 flex justify-end gap-3">
                            <Button type="button" variant="secondary" onClick={volverAlInicio}>
                                NO
                            </Button>
                            <Button type="button" autoFocus onClick={h.reiniciarFormulario}>
                                SÍ
                            </Button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}
