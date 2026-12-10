import { useState } from "react";
import { ApiError, crearOpcionRespuesta } from "../services/opcionesRespuestaApi";
import { ItemOpcionInput } from "../types/opcionRespuesta";

export interface AvisoFormulario {
    titulo: string;
    detalles: string[];
}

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

    const cerrarAviso = () => setAviso(null);

    const actualizarNombre = (valor: string) => {
        setAviso(null);
        setNombre(valor.toUpperCase());
    };

    const actualizarDescripcion = (valor: string) => {
        setAviso(null);
        setDescripcion(valor.toUpperCase());
    };

    const agregarItem = () => {
        setAviso(null);
        const siguienteOrden = items.length + 1;
        setItems((prev) => [...prev, crearFilaInicial(siguienteOrden)]);
    };

    const eliminarItem = (tempId: string) => {
        setAviso(null);
        setItems((prev) => prev.filter((item) => item.tempId !== tempId));
    };

    const actualizarOrdenItem = (tempId: string, valor: string) => {
        setAviso(null);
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

    const confirmarAlta = async () => {
        setAviso(null);

        const faltantes = validarOmisionesLocales();
        if (faltantes.length > 0) {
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
