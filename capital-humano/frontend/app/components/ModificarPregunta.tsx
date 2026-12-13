"use client";

import { useEffect, useRef, type ChangeEvent, type SubmitEvent } from "react";
import { useRouter } from "next/navigation";
import { useModificarPregunta, type CampoPregunta } from "../hooks/useModificarPregunta";
import AvisoDialog from "./AvisoDialog";
import Button from "./Button";
import GrillaOpciones from "./GrillaOpciones";

const INPUT_BASE =
    "w-full rounded-lg border px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:outline-none disabled:bg-slate-100 disabled:text-slate-500";
const BORDE_NORMAL = "border-slate-300 bg-white focus:border-slate-500";
const BORDE_ERROR = "border-red-500 bg-red-50 focus:border-red-600";
const INPUT_CLASE = `${INPUT_BASE} ${BORDE_NORMAL}`;

interface ModificarPreguntaProps {
    id: number;
}

export default function ModificarPregunta({ id }: ModificarPreguntaProps) {
    const router = useRouter();
    const h = useModificarPregunta(id, () => router.push("/preguntas"));
    const nombreInputRef = useRef<HTMLInputElement>(null);

    // Flujos 2.A / 2.B / 2.C: los campos con error se muestran con borde rojo
    const tieneError = (campo: CampoPregunta) => h.camposConError.includes(campo);
    const claseCampo = (campo: CampoPregunta) =>
        `${INPUT_BASE} ${tieneError(campo) ? BORDE_ERROR : BORDE_NORMAL}`;

    // Flujo 2.C.2: enfocar el campo Nombre cuando la validación de duplicado falla
    useEffect(() => {
        if (h.enfocarNombreTrigger > 0) {
            nombreInputRef.current?.focus();
        }
    }, [h.enfocarNombreTrigger]);

    // Mantiene el texto en MAYÚSCULAS conservando la posición del cursor
    const handleTextoMayusculas =
        (campo: "nombre" | "enunciado" | "descripcion") =>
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

    const handleSubmit = (e: SubmitEvent) => {
        e.preventDefault();
        void h.aceptar();
    };

    return (
        <div className="min-h-screen bg-slate-50">
            <main className="mx-auto max-w-5xl px-4 py-8 sm:px-6">
                <div className="mb-6">
                    <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
                        Gestión de Preguntas
                    </h1>
                    <p className="mt-1 text-sm text-slate-500">
                        Modifique los datos de la pregunta seleccionada en el sistema.
                    </p>
                </div>

                <form
                    noValidate
                    onSubmit={handleSubmit}
                    className="rounded-xl border border-slate-200 bg-white shadow-sm"
                >
                    <div className="border-b border-slate-100 px-6 py-4">
                        <h2 className="text-center text-lg font-medium text-slate-900">
                            Modificar Pregunta
                        </h2>
                    </div>

                    {h.cargando ? (
                        <div className="px-6 py-16 text-center text-sm text-slate-500">
                            Cargando datos de la pregunta...
                        </div>
                    ) : h.errorCarga ? (
                        <div className="px-6 py-8">
                            <div
                                role="alert"
                                className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800"
                            >
                                <p className="font-medium">{h.errorCarga}</p>
                            </div>
                            <div className="mt-6 flex justify-end">
                                <Button type="button" variant="secondary" onClick={h.cancelar}>
                                    Volver
                                </Button>
                            </div>
                        </div>
                    ) : (
                        <>
                            <div className="px-6 py-8">
                                <div className="grid gap-8 md:grid-cols-2">
                                    {/* Columna izquierda: datos de la pregunta */}
                                    <div className="space-y-4">
                                        <div>
                                            <label
                                                htmlFor="competencia"
                                                className="mb-1 block text-sm font-medium text-slate-700"
                                            >
                                                Competencia (*)
                                            </label>
                                            <input
                                                id="competencia"
                                                type="text"
                                                value={h.competenciaNombre}
                                                disabled
                                                readOnly
                                                className={INPUT_CLASE}
                                            />
                                        </div>

                                        <div>
                                            <label
                                                htmlFor="factor"
                                                className="mb-1 block text-sm font-medium text-slate-700"
                                            >
                                                Factor (*)
                                            </label>
                                            <input
                                                id="factor"
                                                type="text"
                                                value={h.factorNombre}
                                                disabled
                                                readOnly
                                                className={INPUT_CLASE}
                                            />
                                        </div>

                                        <div>
                                            <label
                                                htmlFor="nombre"
                                                className="mb-1 block text-sm font-medium text-slate-700"
                                            >
                                                Nombre de Pregunta (*)
                                            </label>
                                            <input
                                                ref={nombreInputRef}
                                                id="nombre"
                                                type="text"
                                                value={h.form.nombre}
                                                disabled={h.guardando}
                                                placeholder="INGRESE EL NOMBRE DE LA PREGUNTA"
                                                onChange={handleTextoMayusculas("nombre")}
                                                aria-invalid={tieneError("nombre")}
                                                className={claseCampo("nombre")}
                                            />
                                        </div>

                                        <div>
                                            <label
                                                htmlFor="enunciado"
                                                className="mb-1 block text-sm font-medium text-slate-700"
                                            >
                                                Pregunta (*)
                                            </label>
                                            <textarea
                                                id="enunciado"
                                                rows={3}
                                                value={h.form.enunciado}
                                                disabled={h.guardando}
                                                placeholder="INGRESE EL ENUNCIADO DE LA PREGUNTA"
                                                onChange={handleTextoMayusculas("enunciado")}
                                                aria-invalid={tieneError("enunciado")}
                                                className={claseCampo("enunciado")}
                                            />
                                        </div>

                                        <div>
                                            <label
                                                htmlFor="descripcion"
                                                className="mb-1 block text-sm font-medium text-slate-700"
                                            >
                                                Descripción (opcional)
                                            </label>
                                            <textarea
                                                id="descripcion"
                                                rows={3}
                                                value={h.form.descripcion}
                                                disabled={h.guardando}
                                                placeholder="INGRESE UNA DESCRIPCIÓN ADICIONAL"
                                                onChange={handleTextoMayusculas("descripcion")}
                                                aria-invalid={tieneError("descripcion")}
                                                className={claseCampo("descripcion")}
                                            />
                                        </div>
                                    </div>

                                    {/* Columna derecha: opción de respuesta y grilla de ponderaciones */}
                                    <div className="space-y-4">
                                        <div>
                                            <label
                                                htmlFor="opcionRespuesta"
                                                className="mb-1 block text-sm font-medium text-slate-700"
                                            >
                                                Opción de Respuesta (*)
                                            </label>
                                            <select
                                                id="opcionRespuesta"
                                                value={h.form.opcionRespuestaId}
                                                disabled={h.guardando}
                                                onChange={(e) =>
                                                    h.seleccionarOpcionRespuesta(e.target.value)
                                                }
                                                aria-invalid={tieneError("opcionRespuesta")}
                                                className={claseCampo("opcionRespuesta")}
                                            >
                                                <option value="">
                                                    Seleccione una opción de respuesta...
                                                </option>
                                                {h.opciones.map((o) => (
                                                    <option key={o.id} value={o.id}>
                                                        {o.nombre}
                                                    </option>
                                                ))}
                                            </select>
                                        </div>

                                        {h.items.length > 0 && (
                                            // Ponderaciones incompletas o que no suman 10: se marca la grilla en rojo
                                            <div
                                                className={
                                                    tieneError("ponderaciones")
                                                        ? "rounded-lg ring-2 ring-red-500"
                                                        : ""
                                                }
                                            >
                                                <GrillaOpciones
                                                    items={h.items}
                                                    onCambiarPonderacion={h.cambiarPonderacion}
                                                />
                                            </div>
                                        )}
                                    </div>
                                </div>

                                {/* Flujos 2.A, 2.B y 2.C: mensajes de error sin tapar campos ni botones */}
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
                        </>
                    )}
                </form>
            </main>

            {/* Paso 3 del CU022: Mensaje literal de éxito */}
            <AvisoDialog
                abierto={h.operacionExitosa}
                titulo="Pregunta modificada"
                variante="exito"
                resaltar="modificada"
                mensaje="La operación ha culminado con éxito"
                onAceptar={h.finalizarConExito}
            />
        </div>
    );
}