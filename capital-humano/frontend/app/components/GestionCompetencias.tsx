"use client";

import type { ChangeEvent, FormEvent } from "react";
import { useRouter } from "next/navigation";
import { useGestionCompetencias } from "../hooks/useGestionCompetencias";
import Button from "./Button";

const INPUT_CLASE =
    "w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-slate-500 focus:outline-none disabled:bg-slate-100 disabled:text-slate-400";

// CU012 - Gestionar Competencias
export default function GestionCompetencias() {
    const router = useRouter();
    const g = useGestionCompetencias();
    const enResultados = g.resultados !== null;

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
                        Gestión de Competencias
                    </h1>
                    <p className="mt-1 text-sm text-slate-500">
                        Busque, registre, modifique o elimine las competencias del sistema.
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
                            <form onSubmit={handleSubmit} className="mx-auto max-w-xl space-y-6">
                                <div>
                                    <label
                                        htmlFor="nombre-competencia"
                                        className="mb-1 block text-sm font-medium text-slate-700"
                                    >
                                        Nombre
                                    </label>
                                    <input
                                        id="nombre-competencia"
                                        type="text"
                                        autoFocus
                                        value={g.nombreFiltro}
                                        disabled={g.cargando}
                                        placeholder="INGRESE EL NOMBRE DE LA COMPETENCIA (O DEJE VACÍO PARA LISTAR TODAS)"
                                        onChange={handleNombreChange}
                                        className={INPUT_CLASE}
                                    />
                                </div>

                                <div className="flex justify-center">
                                    <Button type="submit" disabled={g.cargando}>
                                        {g.cargando ? "Buscando..." : "Buscar"}
                                    </Button>
                                </div>
                            </form>
                        ) : (
                            <div className="space-y-6">
                                <div>
                                    {g.resultados!.length > 0 && (
                                        <p className="mb-2 text-xs text-slate-500">
                                            {g.resultados!.length}{" "}
                                            {g.resultados!.length === 1 ? "resultado" : "resultados"} ·
                                            seleccione una competencia para modificarla o eliminarla
                                        </p>
                                    )}
                                    <div className="overflow-x-auto rounded-lg border border-slate-200">
                                        <table className="min-w-full divide-y divide-slate-200 text-left text-sm">
                                            <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-600">
                                            <tr>
                                                <th className="px-4 py-3">Código</th>
                                                <th className="px-4 py-3">Nombre</th>
                                                <th className="px-4 py-3">Descripción</th>
                                            </tr>
                                            </thead>
                                            <tbody className="divide-y divide-slate-100 bg-white">
                                            {g.resultados!.length === 0 ? (
                                                <tr>
                                                    <td
                                                        colSpan={3}
                                                        className="px-4 py-6 text-center text-slate-500"
                                                    >
                                                        No se encontraron competencias para la búsqueda realizada.
                                                    </td>
                                                </tr>
                                            ) : (
                                                g.resultados!.map((comp) => {
                                                    const seleccionada = g.seleccionadaId === comp.id;
                                                    return (
                                                        <tr
                                                            key={comp.id}
                                                            onClick={() => g.seleccionar(comp.id)}
                                                            className={`cursor-pointer transition-colors ${
                                                                seleccionada
                                                                    ? "bg-slate-100 font-medium text-slate-900"
                                                                    : "text-slate-700 hover:bg-slate-50"
                                                            }`}
                                                        >
                                                            <td className="whitespace-nowrap px-4 py-3 font-mono text-xs">
                                                                {comp.codigo}
                                                            </td>
                                                            <td className="whitespace-nowrap px-4 py-3">
                                                                {comp.nombre}
                                                            </td>
                                                            <td className="px-4 py-3 text-slate-600">
                                                                {comp.descripcion}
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
                                        // CU014 - Modificar Competencia
                                        onClick={() =>
                                            g.seleccionadaId !== null &&
                                            router.push(`/competencias/${g.seleccionadaId}/editar`)
                                        }
                                    >
                                        Modificar
                                    </Button>
                                    <Button
                                        variant="danger"
                                        disabled={g.seleccionadaId === null}
                                        // CU015 - Dar de baja Competencia
                                        onClick={() =>
                                            g.seleccionadaId !== null &&
                                            router.push(`/competencias/${g.seleccionadaId}/eliminar`)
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
                            /* CU013 - Dar de alta Competencia */
                            <Button onClick={() => router.push("/competencias/nueva")}>
                                Nuevo
                            </Button>
                        )}
                        <Button variant="secondary" onClick={() => router.push("/")}>
                            Salir
                        </Button>
                    </footer>
                </section>
            </main>
        </div>
    );
}