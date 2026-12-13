import { useState } from "react";
import { ApiError, crearOpcionRespuesta } from "../services/opcionesRespuestaApi";
import { ItemOpcionInput } from "../types/opcionRespuesta";

export interface AvisoFormulario {
    titulo: string;
    detalles: string[];
}

// Campos que se pueden marcar en rojo: "nombre", "descripcion", "lista" (sin opciones)
// y, por fila de la lista, `orden:<tempId>` y `desc:<tempId>`
export type CampoOpcion = string;

function crearFilaInicial(orden: number): ItemOpcionInput {
    return {
        tempId: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
        orden,
        descripcion: "",
    };
}

export function useAltaOpcionRespuesta() {
    const [nombre, setNombre] = useState("");
    const [descripcion, setDescripcion] = useState("");
    const [items, setItems] = useState<ItemOpcionInput[]>([
        crearFilaInicial(1),
        crearFilaInicial(2),
    ]);

    const [enviando, setEnviando] = useState(false);
    const [aviso, setAviso] = useState<AvisoFormulario | null>(null);
    const [opcionCreadaNombre, setOpcionCreadaNombre] = useState<string | null>(null);
    // Campos que se marcan en rojo (flujos 2.A, 2.B, 2.C y 2.D)
    const [camposConError, setCamposConError] = useState<CampoOpcion[]>([]);

    const cerrarAviso = () => setAviso(null);

    // Al corregir un campo, deja de marcarse en rojo
    const limpiarError = (...campos: CampoOpcion[]) =>
        setCamposConError((prev) => prev.filter((c) => !campos.includes(c)));

    const actualizarNombre = (valor: string) => {
        setAviso(null);
        limpiarError("nombre");
        setNombre(valor.toUpperCase());
    };

    const actualizarDescripcion = (valor: string) => {
        setAviso(null);
        limpiarError("descripcion");
        setDescripcion(valor.toUpperCase());
    };

    const agregarItem = () => {
        setAviso(null);
        limpiarError("lista");
        const siguienteOrden = items.length + 1;
        setItems((prev) => [...prev, crearFilaInicial(siguienteOrden)]);
    };

    const eliminarItem = (tempId: string) => {
        setAviso(null);
        setItems((prev) => prev.filter((item) => item.tempId !== tempId));
    };

    const actualizarOrdenItem = (tempId: string, valor: string) => {
        setAviso(null);
        limpiarError(`orden:${tempId}`);
        const numero = valor === "" ? 0 : Number.parseInt(valor, 10);
        setItems((prev) =>
            prev.map((item) =>
                item.tempId === tempId
                    ? { ...item, orden: Number.isNaN(numero) ? 0 : numero }
                    : item
            )
        );
    };

    const actualizarDescripcionItem = (tempId: string, valor: string) => {
        setAviso(null);
        limpiarError(`desc:${tempId}`);
        setItems((prev) =>
            prev.map((item) =>
                item.tempId === tempId
                    ? { ...item, descripcion: valor.toUpperCase() }
                    : item
            )
        );
    };

    const reiniciarFormulario = () => {
        setNombre("");
        setDescripcion("");
        setItems([crearFilaInicial(1), crearFilaInicial(2)]);
        setAviso(null);
        setCamposConError([]);
        setOpcionCreadaNombre(null);
    };

    const validarOmisionesLocales = (): string[] => {
        const faltantes: string[] = [];

        if (!nombre.trim()) {
            faltantes.push("Nombre");
        }
        if (!descripcion.trim()) {
            faltantes.push("Descripción");
        }
        if (items.length === 0) {
            faltantes.push("Lista de Opciones (debe cargar al menos una opción)");
        } else {
            items.forEach((item, index) => {
                const fila = index + 1;
                if (!item.orden || item.orden < 1) {
                    faltantes.push(`Orden de visualización en la opción #${fila}`);
                }
                if (!item.descripcion.trim()) {
                    faltantes.push(`Descripción en la opción #${fila}`);
                }
            });
        }

        return faltantes;
    };

    // Traduce los mensajes de error (locales o del backend) a los campos que se marcan en rojo
    const camposDesdeErrores = (titulo: string, detalles: string[]): CampoOpcion[] => {
        const campos = new Set<CampoOpcion>();
        detalles.forEach((d) => {
            const fila = /#(\d+)/.exec(d);
            const item = fila ? items[Number(fila[1]) - 1] : undefined;
            if (d === "Nombre") campos.add("nombre");
            else if (d === "Descripción") campos.add("descripcion");
            else if (d.startsWith("Lista de Opciones")) campos.add("lista");
            else if (d.startsWith("Orden") && item) campos.add(`orden:${item.tempId}`);
            else if (d.startsWith("Descripción en") && item) campos.add(`desc:${item.tempId}`);
        });

        const t = titulo.toLowerCase();
        // 2.B: el nombre ya existe
        if (t.includes("nombre")) campos.add("nombre");
        // 2.C: el orden de visualización no es consecutivo -> se marcan todos los órdenes
        if (t.includes("consecutivo")) items.forEach((i) => campos.add(`orden:${i.tempId}`));
        // 2.D: descripción repetida -> se marcan las filas con la misma descripción
        if (t.includes("repetida")) {
            const conteo = new Map<string, number>();
            items.forEach((i) => {
                const clave = i.descripcion.trim();
                conteo.set(clave, (conteo.get(clave) ?? 0) + 1);
            });
            items.forEach((i) => {
                if ((conteo.get(i.descripcion.trim()) ?? 0) > 1) campos.add(`desc:${i.tempId}`);
            });
        }
        return [...campos];
    };

    const confirmarAlta = async () => {
        setAviso(null);
        setCamposConError([]);

        const faltantes = validarOmisionesLocales();
        if (faltantes.length > 0) {
            setCamposConError(camposDesdeErrores("", faltantes));
            setAviso({
                titulo: "Debe completar todos los campos obligatorios:",
                detalles: faltantes,
            });
            return;
        }

        try {
            setEnviando(true);
            const creada = await crearOpcionRespuesta({
                nombre: nombre.trim().toUpperCase(),
                descripcion: descripcion.trim().toUpperCase(),
                items: items.map((item) => ({
                    orden: item.orden,
                    descripcion: item.descripcion.trim().toUpperCase(),
                })),
            });

            setOpcionCreadaNombre(creada.nombre);
        } catch (err) {
            if (err instanceof ApiError) {
                setAviso({ titulo: err.message, detalles: err.detalles });
                setCamposConError(camposDesdeErrores(err.message, err.detalles));
            } else if (err instanceof Error) {
                setAviso({ titulo: err.message, detalles: [] });
            } else {
                setAviso({
                    titulo: "Ocurrió un error al registrar la opción de respuesta.",
                    detalles: [],
                });
            }
        } finally {
            setEnviando(false);
        }
    };

    return {
        nombre,
        descripcion,
        items,
        enviando,
        aviso,
        opcionCreadaNombre,
        camposConError,
        cerrarAviso,
        actualizarNombre,
        actualizarDescripcion,
        agregarItem,
        eliminarItem,
        actualizarOrdenItem,
        actualizarDescripcionItem,
        reiniciarFormulario,
        confirmarAlta,
    };
}
