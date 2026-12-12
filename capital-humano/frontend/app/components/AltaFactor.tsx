"use client";

import type { ChangeEvent, FormEvent } from "react";
import { useRouter } from "next/navigation";
import { useAltaFactor, type CampoFactor } from "../hooks/useAltaFactor";
import Button from "./Button";

const INPUT_CLASE =
    "w-full rounded-lg border bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:outline-none disabled:bg-slate-100 disabled:text-slate-400";

const BORDE_NORMAL = "border-slate-300 focus:border-slate-500";
const BORDE_ERROR = "border-red-500 bg-red-50 focus:border-red-600";

// CU017 - Dar de alta Factor
export default function AltaFactor() {
    const router = useRouter();
    const h = useAltaFactor();

    // Flujos 2.A / 2.B / 2.C: los campos con error se muestran con borde rojo
    const claseCampo = (campo: CampoFactor) =>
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

    const competenciaSeleccionada = h.competencias.find((c) => String(c.id) === h.competenciaId);

    return (
        <div className="min-h-screen bg-slate-50">
            <main className="mx-auto max-w-5xl px-4 py-8 sm:px-6">
                <div className="mb-6">
                    <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
                        Gestión de Factores
                    </h1>
                    <p className="mt-1 text-sm text-slate-500">
                        Complete los datos para registrar un nuevo factor en una competencia.
                    </p>
                </div>

                <form
                    noValidate
                    onSubmit={handleSubmit}
                    className="rounded-xl border border-slate-200 bg-white shadow-sm"
                >
                    <div className="border-b border-slate-100 px-6 py-4">
                        <h2 className="text-center text-lg font-medium text-slate-900">Alta de Factor</h2>
                    </div>

                    {/* Paso 1: Código, Nombre, Descripción, Competencia (selección) y Nro de orden (selección) */}
                    <div className="px-6 py-8">
                        <div className="grid gap-8 md:grid-cols-2">
                            <div className="space-y-4">
                                <div>
                                    <label htmlFor="competencia" className="mb-1 block text-sm font-medium text-slate-700">
                                        Competencia (*)
                                    </label>
                                    <select
                                        id="competencia"
                                        autoFocus
                                        value={h.competenciaId}
                                        disabled={h.enviando}
                                        onChange={(e) => h.seleccionarCompetencia(e.target.value)}
                                        aria-invalid={h.camposConError.includes("competencia")}
                                        className={claseCampo("competencia")}
                                    >
                                        <option value="">Seleccione una competencia...</option>
                                        {h.competencias.map((c) => (
                                            <option key={c.id} value={c.id}>
                                                {c.nombre}
                                            </option>
                                        ))}
                                    </select>
                                </div>

                                <div>
                                    <label htmlFor="nroOrden" className="mb-1 block text-sm font-medium text-slate-700">
                                        Nro de orden (*)
                                    </label>
                                    <select
                                        id="nroOrden"
                                        value={h.nroOrden}
                                        disabled={h.enviando || !h.competenciaId || h.cargandoFactores}
                                        onChange={(e) => h.actualizarNroOrden(e.target.value)}
                                        aria-invalid={h.camposConError.includes("nroOrden")}
                                        className={claseCampo("nroOrden")}
                                    >
                                        <option value="">
                                            {h.competenciaId ? "Seleccione un nro de orden..." : "Primero seleccione una competencia"}
                                        </option>
                                        {h.ordenesDisponibles.map((n) => (
                                            <option key={n} value={n}>
                                                {n}
                                            </option>
                                        ))}
                                    </select>
                                </div>

                                <div>
                                    <label htmlFor="codigo" className="mb-1 block text-sm font-medium text-slate-700">
                                        Código (*)
                                    </label>
                                    <input
                                        id="codigo"
                                        type="text"
                                        value={h.codigo}
                                        disabled={h.enviando}
                                        placeholder="INGRESE EL CÓDIGO DEL FACTOR"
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
                                        placeholder="INGRESE EL NOMBRE DEL FACTOR"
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
                                        rows={3}
                                        value={h.descripcion}
                                        disabled={h.enviando}
                                        placeholder="INGRESE UNA DESCRIPCIÓN PARA EL FACTOR"
                                        onChange={handleTextoMayusculas(h.actualizarDescripcion)}
                                        aria-invalid={h.camposConError.includes("descripcion")}
                                        className={claseCampo("descripcion")}
                                    />
                                </div>
                            </div>

                            {/* Req. Especial: mecanismo para gestionar el orden del factor dentro de la competencia */}
                            <div className="space-y-3">
                                <span className="text-sm font-medium text-slate-700">
                                    {competenciaSeleccionada
                                        ? `Factores de ${competenciaSeleccionada.nombre}`
                                        : "Factores de la competencia"}
                                </span>
                                <div className="overflow-hidden rounded-lg border border-slate-200">
                                    <table className="min-w-full divide-y divide-slate-200 text-sm">
                                        <thead className="bg-slate-50 text-left text-xs font-medium uppercase text-slate-500">
                                        <tr>
                                            <th className="w-20 px-3 py-2">Nro</th>
                                            <th className="w-28 px-3 py-2">Código</th>
                                            <th className="px-3 py-2">Factor</th>
                                        </tr>
                                        </thead>
                                        <tbody className="divide-y divide-slate-200 bg-white">
                                        {!h.competenciaId ? (
                                            <tr>
                                                <td colSpan={3} className="px-3 py-6 text-center text-xs text-slate-400">
                                                    Seleccione una competencia para ver sus factores.
                                                </td>
                                            </tr>
                                        ) : h.cargandoFactores ? (
                                            <tr>
                                                <td colSpan={3} className="px-3 py-6 text-center text-xs text-slate-400">
                                                    Cargando factores...
                                                </td>
                                            </tr>
                                        ) : h.factoresExistentes.length === 0 ? (
                                            <tr>
                                                <td colSpan={3} className="px-3 py-6 text-center text-xs text-slate-400">
                                                    La competencia todavía no tiene factores.
                                                </td>
                                            </tr>
                                        ) : (
                                            h.factoresExistentes.map((f) => (
                                                <tr key={f.id}>
                                                    <td className="px-3 py-2 font-medium text-slate-900">{f.nroOrden}</td>
                                                    <td className="px-3 py-2 text-slate-600">{f.codigo}</td>
                                                    <td className="px-3 py-2 text-slate-600">{f.nombre}</td>
                                                </tr>
                                            ))
                                        )}
                                        </tbody>
                                    </table>
                                </div>
                                {h.competenciaId && !h.cargandoFactores && (
                                    <p className="text-xs text-slate-500">
                                        En &quot;Nro de orden&quot; solo se ofrecen los números libres; se sugiere el siguiente disponible.
                                    </p>
                                )}
                            </div>
                        </div>

                        {/* Flujos 2.A, 2.B y 2.C: mensaje de error sin tapar campos ni botones */}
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

                        <p className="mt-6 text-xs text-slate-500">(*) Campos obligatorios</p>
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

            {/* Pasos 3, 4 y 5: "¿Desea cargar otro?" con botones SÍ / NO */}
            {h.factorCreadoNombre && (
                <div
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-factor-creado"
                    className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-4"
                >
                    <div className="w-full max-w-md rounded-xl border border-slate-200 bg-white p-6 shadow-lg">
                        <h3 id="titulo-factor-creado" className="text-lg font-semibold text-slate-900">
                            Factor registrado
                        </h3>
                        <p className="mt-2 text-sm text-slate-600">
                            El factor{" "}
                            <span className="font-semibold text-slate-900">{h.factorCreadoNombre}</span>{" "}
                            se ha creado correctamente. ¿Desea cargar otro?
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
