"use client";

import type { ChangeEvent, FormEvent } from "react";
import { useRouter } from "next/navigation";
import { useAltaOpcionRespuesta } from "../hooks/useAltaOpcionRespuesta";
import Button from "./Button";

const INPUT_CLASE =
    "w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-slate-500 focus:outline-none disabled:bg-slate-100 disabled:text-slate-400";

export default function AltaOpcionRespuesta() {
    const router = useRouter();
    const h = useAltaOpcionRespuesta();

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

    const volverAGestion = () => {
        router.push("/opciones-respuesta");
    };

    return (
        <div className="min-h-screen bg-slate-50">
            <main className="mx-auto max-w-5xl px-4 py-8 sm:px-6">
                <div className="mb-6">
                    <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
                        Gestión de Opciones de Respuestas
                    </h1>
                    <p className="mt-1 text-sm text-slate-500">
                        Complete los datos para registrar una nueva opción de respuesta en el sistema.
                    </p>
                </div>

                <form
                    noValidate
                    onSubmit={handleSubmit}
                    className="rounded-xl border border-slate-200 bg-white shadow-sm"
                >
                    <div className="border-b border-slate-100 px-6 py-4">
                        <h2 className="text-center text-lg font-medium text-slate-900">
                            Alta de Opción de Respuesta
                        </h2>
                    </div>

                    <div className="px-6 py-8">
                        <div className="grid gap-8 md:grid-cols-2">
                            <div className="space-y-4">
                                <div>
                                    <label
                                        htmlFor="nombre"
                                        className="mb-1 block text-sm font-medium text-slate-700"
                                    >
                                        Nombre (*)
                                    </label>
                                    <input
                                        id="nombre"
                                        type="text"
                                        value={h.nombre}
                                        disabled={h.enviando}
                                        placeholder="INGRESE EL NOMBRE DE LA OPCIÓN DE RESPUESTA"
                                        onChange={handleTextoMayusculas(h.actualizarNombre)}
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
                                        value={h.descripcion}
                                        disabled={h.enviando}
                                        placeholder="INGRESE UNA DESCRIPCIÓN PARA LA OPCIÓN DE RESPUESTA"
                                        onChange={handleTextoMayusculas(h.actualizarDescripcion)}
                                        className={INPUT_CLASE}
                                    />
                                </div>
                            </div>

                            <div className="space-y-3">
                                <div className="flex items-center justify-between">
                  <span className="text-sm font-medium text-slate-700">
                    Lista de Opciones (*)
                  </span>
                                    <Button
                                        type="button"
                                        variant="secondary"
                                        disabled={h.enviando}
                                        onClick={h.agregarItem}
                                    >
                                        + Agregar opción
                                    </Button>
                                </div>

                                <div className="overflow-hidden rounded-lg border border-slate-200">
                                    <table className="min-w-full divide-y divide-slate-200 text-sm">
                                        <thead className="bg-slate-50 text-left text-xs font-medium uppercase text-slate-500">
                                        <tr>
                                            <th className="w-24 px-3 py-2">Orden (*)</th>
                                            <th className="px-3 py-2">Descripción (*)</th>
                                            <th className="w-16 px-3 py-2 text-center">Quitar</th>
                                        </tr>
                                        </thead>
                                        <tbody className="divide-y divide-slate-200 bg-white">
                                        {h.items.length === 0 ? (
                                            <tr>
                                                <td
                                                    colSpan={3}
                                                    className="px-3 py-6 text-center text-xs text-slate-400"
                                                >
                                                    No hay opciones cargadas. Presione &quot;+ Agregar opción&quot;.
                                                </td>
                                            </tr>
                                        ) : (
                                            h.items.map((item, idx) => (
                                                <tr key={item.tempId}>
                                                    <td className="px-3 py-2">
                                                        <input
                                                            type="number"
                                                            min={1}
                                                            step={1}
                                                            aria-label={`Orden de visualización fila ${idx + 1}`}
                                                            value={item.orden === 0 ? "" : item.orden}
                                                            disabled={h.enviando}
                                                            onChange={(e) =>
                                                                h.actualizarOrdenItem(item.tempId, e.target.value)
                                                            }
                                                            className={INPUT_CLASE}
                                                        />
                                                    </td>
                                                    <td className="px-3 py-2">
                                                        <input
                                                            type="text"
                                                            aria-label={`Descripción fila ${idx + 1}`}
                                                            value={item.descripcion}
                                                            disabled={h.enviando}
                                                            placeholder="DESCRIPCIÓN DE LA OPCIÓN"
                                                            onChange={handleTextoMayusculas((val) =>
                                                                h.actualizarDescripcionItem(item.tempId, val)
                                                            )}
                                                            className={INPUT_CLASE}
                                                        />
                                                    </td>
                                                    <td className="px-3 py-2 text-center">
                                                        <button
                                                            type="button"
                                                            disabled={h.enviando}
                                                            aria-label={`Quitar opción ${idx + 1}`}
                                                            onClick={() => h.eliminarItem(item.tempId)}
                                                            className="rounded px-2 py-1 text-xs font-medium text-red-600 hover:bg-red-50 disabled:opacity-40"
                                                        >
                                                            ×
                                                        </button>
                                                    </td>
                                                </tr>
                                            ))
                                        )}
                                        </tbody>
                                    </table>
                                </div>
                            </div>
                        </div>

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
                            (*) Campos obligatorios
                        </p>
                    </div>

                    <footer className="flex flex-wrap items-center justify-end gap-3 border-t border-slate-100 px-6 py-4">
                        <Button type="submit" disabled={h.enviando}>
                            {h.enviando ? "Guardando..." : "Aceptar"}
                        </Button>
                        <Button
                            type="button"
                            variant="secondary"
                            disabled={h.enviando}
                            onClick={volverAGestion}
                        >
                            Cancelar
                        </Button>
                    </footer>
                </form>
            </main>

            {h.opcionCreadaNombre && (
                <div
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-opcion-creada"
                    className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-4"
                >
                    <div className="w-full max-w-md rounded-xl border border-slate-200 bg-white p-6 shadow-lg">
                        <h3
                            id="titulo-opcion-creada"
                            className="text-lg font-semibold text-slate-900"
                        >
                            Opción de respuesta registrada
                        </h3>
                        <p className="mt-2 text-sm text-slate-600">
                            La opción{" "}
                            <span className="font-semibold text-slate-900">
                {h.opcionCreadaNombre}
              </span>{" "}
                            se ha creado correctamente. ¿Desea cargar otra?
                        </p>
                        <div className="mt-6 flex justify-end gap-3">
                            <Button
                                type="button"
                                variant="secondary"
                                onClick={volverAGestion}
                            >
                                NO
                            </Button>
                            <Button
                                type="button"
                                autoFocus
                                onClick={h.reiniciarFormulario}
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
