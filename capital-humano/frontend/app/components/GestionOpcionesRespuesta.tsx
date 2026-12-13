"use client";

import type { ChangeEvent, FormEvent } from "react";
import { useRouter } from "next/navigation";
import { useGestionOpcionesRespuesta } from "../hooks/useGestionOpcionesRespuesta";
import Button from "./Button";

const INPUT_CLASE =
    "w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-slate-500 focus:outline-none disabled:bg-slate-100 disabled:text-slate-400";

// CU024 - Gestionar Opciones de Respuestas
export default function GestionOpcionesRespuesta() {
    const router = useRouter();
    const g = useGestionOpcionesRespuesta();
    const enResultados = g.resultados !== null;

    // Pasa el texto a mayúsculas sin que el cursor salte al final.
    const handleNombreChange = (e: ChangeEvent<HTMLInputElement>) => {
        const el = e.target;
        const inicio = el.selectionStart;
        const fin = el.selectionEnd;
        g.cambiarNombreFiltro(el.value);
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
        g.buscar();
    };

    return (
        <div className="min-h-screen bg-slate-50">
            <main className="mx-auto max-w-5xl px-4 py-8 sm:px-6">
                <div className="mb-6">
                    <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
                        Gestión de Opciones de Respuestas
                    </h1>
                    <p className="mt-1 text-sm text-slate-500">
                        Busque, registre, modifique o elimine las opciones de respuesta del sistema.
                    </p>
                </div>

                {g.error && (
                    <div
                        role="alert"
                        className="mb-4 flex items-start justify-between gap-4 rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800"
                    >
                        <p className="font-medium">{g.error}</p>
                        <button
                            type="button"
                            onClick={g.cerrarError}
                            aria-label="Cerrar mensaje"
                            className="font-semibold text-red-600 hover:text-red-800"
                        >
                            ×
                        </button>
                    </div>
                )}

                <section className="rounded-xl border border-slate-200 bg-white shadow-sm">
                    <div className="border-b border-slate-100 px-6 py-4">
                        <h2 className="text-center text-lg font-medium text-slate-900">
                            {enResultados ? "Resultados de búsqueda" : "Búsqueda"}
                        </h2>
                    </div>

                    <div className="px-6 py-8">
                        {!enResultados ? (
                            // Paso 2: pantalla en blanco con el criterio Nombre
                            <form onSubmit={handleSubmit} className="mx-auto max-w-xl space-y-6">
                                <div>
                                    <label
                                        htmlFor="nombre-opcion"
                                        className="mb-1 block text-sm font-medium text-slate-700"
                                    >
                                        Nombre
                                    </label>
                                    <input
                                        id="nombre-opcion"
                                        type="text"
                                        autoFocus
                                        value={g.nombreFiltro}
                                        disabled={g.cargando}
                                        placeholder="INGRESE EL NOMBRE DE LA OPCIÓN (O DEJE VACÍO PARA LISTAR TODAS)"
                                        onChange={handleNombreChange}
                                        className={INPUT_CLASE}
                                    />
                                    <p className="mt-2 text-xs text-slate-500">
                                        La búsqueda trae las opciones cuyo nombre contenga el texto indicado.
                                    </p>
                                </div>

                                <div className="flex justify-center">
                                    <Button type="submit" disabled={g.cargando}>
                                        {g.cargando ? "Buscando..." : "Buscar"}
                                    </Button>
                                </div>
                            </form>
                        ) : (
                            // Paso 4: grilla con Nombre y Descripción
                            <div className="space-y-6">
                                <div>
                                    {g.resultados!.length > 0 && (
                                        <p className="mb-2 text-xs text-slate-500">
                                            {g.resultados!.length}{" "}
                                            {g.resultados!.length === 1 ? "resultado" : "resultados"} ·
                                            seleccione una opción de respuesta para modificarla o eliminarla
                                        </p>
                                    )}
                                    <div className="overflow-x-auto rounded-lg border border-slate-200">
                                        <table className="min-w-full divide-y divide-slate-200 text-left text-sm">
                                            <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-600">
                                            <tr>
                                                <th className="px-4 py-3">Nombre</th>
                                                <th className="px-4 py-3">Descripción</th>
                                            </tr>
                                            </thead>
                                            <tbody className="divide-y divide-slate-100 bg-white">
                                            {g.resultados!.length === 0 ? (
                                                <tr>
                                                    <td
                                                        colSpan={2}
                                                        className="px-4 py-6 text-center text-slate-500"
                                                    >
                                                        No se encontraron opciones de respuesta para la búsqueda realizada.
                                                    </td>
                                                </tr>
                                            ) : (
                                                g.resultados!.map((opcion) => {
                                                    const seleccionada = g.seleccionadaId === opcion.id;
                                                    return (
                                                        // Paso 5: el actor selecciona una opción de la grilla
                                                        <tr
                                                            key={opcion.id}
                                                            onClick={() => g.seleccionar(opcion.id)}
                                                            className={`cursor-pointer transition-colors ${
                                                                seleccionada
                                                                    ? "bg-slate-100 font-medium text-slate-900"
                                                                    : "text-slate-700 hover:bg-slate-50"
                                                            }`}
                                                        >
                                                            <td className="whitespace-nowrap px-4 py-3">
                                                                {opcion.nombre}
                                                            </td>
                                                            <td className="px-4 py-3 text-slate-600">
                                                                {opcion.descripcion}
                                                            </td>
                                                        </tr>
                                                    );
                                                })
                                            )}
                                            </tbody>
                                        </table>
                                    </div>
                                </div>

                                <div className="flex justify-center gap-3">
                                    <Button
                                        disabled={g.seleccionadaId === null}
                                        // 5.A - CU030 Modificar Opción de Respuesta
                                        onClick={() =>
                                            g.seleccionadaId !== null &&
                                            router.push(`/opciones-respuesta/${g.seleccionadaId}/editar`)
                                        }
                                    >
                                        Modificar
                                    </Button>
                                    <Button
                                        variant="danger"
                                        disabled={g.seleccionadaId === null}
                                        // 5.B - CU031 Dar de Baja Opción de Respuesta
                                        onClick={() =>
                                            g.seleccionadaId !== null &&
                                            router.push(`/opciones-respuesta/${g.seleccionadaId}/eliminar`)
                                        }
                                    >
                                        Eliminar
                                    </Button>
                                </div>
                            </div>
                        )}
                    </div>

                    <footer className="flex items-center justify-between gap-3 border-t border-slate-100 px-6 py-4">
                        {enResultados ? (
                            <Button variant="secondary" onClick={g.nuevaBusqueda}>
                                Nueva búsqueda
                            </Button>
                        ) : (
                            /* 3.A - CU029 Dar de alta Opción de Respuesta */
                            <Button onClick={() => router.push("/opciones-respuesta/nueva")}>
                                Nuevo
                            </Button>
                        )}
                        {/* Observación: Salir cierra la pantalla sin guardar cambios */}
                        <Button variant="secondary" onClick={() => router.push("/")}>
                            Salir
                        </Button>
                    </footer>
                </section>
            </main>
        </div>
    );
}
