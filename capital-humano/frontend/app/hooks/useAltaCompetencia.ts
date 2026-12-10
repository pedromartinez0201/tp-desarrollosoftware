import { useState } from "react";
import { ApiError, crearCompetencia } from "../services/competenciasApi";

export interface AvisoFormulario {
    titulo: string;
    detalles: string[];
}

export type CampoCompetencia = "codigo" | "nombre" | "descripcion";

export function useAltaCompetencia() {
    const [codigo, setCodigo] = useState("");
    const [nombre, setNombre] = useState("");
    const [descripcion, setDescripcion] = useState("");

    const [enviando, setEnviando] = useState(false);
    const [aviso, setAviso] = useState<AvisoFormulario | null>(null);
    const [competenciaCreadaNombre, setCompetenciaCreadaNombre] = useState<string | null>(null);
    // Campos que se marcan en rojo (flujos 2.A y 2.B)
    const [camposConError, setCamposConError] = useState<CampoCompetencia[]>([]);

    const cerrarAviso = () => setAviso(null);

    // Al escribir en un campo, deja de marcarse en rojo
    const limpiarError = (campo: CampoCompetencia) =>
        setCamposConError((prev) => prev.filter((c) => c !== campo));

    // Req. Especial: los datos literales se ingresan SIEMPRE en mayusculas
    const actualizarCodigo = (valor: string) => {
        setAviso(null);
        limpiarError("codigo");
        setCodigo(valor.toUpperCase());
    };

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

    // Flujo 5.A: el actor elige "SI" -> el CU vuelve al paso 1 (formulario en blanco)
    const reiniciarFormulario = () => {
        setCodigo("");
        setNombre("");
        setDescripcion("");
        setAviso(null);
        setCamposConError([]);
        setCompetenciaCreadaNombre(null);
    };

    // Flujo 2.A: se detallan TODAS las omisiones juntas
    const validarOmisionesLocales = (): { faltantes: string[]; campos: CampoCompetencia[] } => {
        const faltantes: string[] = [];
        const campos: CampoCompetencia[] = [];
        if (!codigo.trim()) {
            faltantes.push("Código");
            campos.push("codigo");
        }
        if (!nombre.trim()) {
            faltantes.push("Nombre");
            campos.push("nombre");
        }
        if (!descripcion.trim()) {
            faltantes.push("Descripción");
            campos.push("descripcion");
        }
        return { faltantes, campos };
    };

    // Paso 2: el actor presiona "Aceptar"
    const confirmarAlta = async () => {
        setAviso(null);

        const { faltantes, campos } = validarOmisionesLocales();
        setCamposConError(campos);
        if (faltantes.length > 0) {
            setAviso({
                titulo: "Debe completar todos los campos obligatorios:",
                detalles: faltantes,
            });
            return;
        }

        try {
            setEnviando(true);
            const creada = await crearCompetencia({
                codigo: codigo.trim().toUpperCase(),
                nombre: nombre.trim().toUpperCase(),
                descripcion: descripcion.trim().toUpperCase(),
            });
            // Paso 3: la competencia se registro -> se muestra "¿Desea cargar otra?"
            setCompetenciaCreadaNombre(creada.nombre);
        } catch (err) {
            // Flujo 2.A (400) o 2.B (409) informados por el backend
            if (err instanceof ApiError) {
                // 2.B: el codigo y/o nombre ya existen -> se marcan los dos
                if (err.status === 409) {
                    setCamposConError(["codigo", "nombre"]);
                }
                setAviso({ titulo: err.message, detalles: err.detalles });
            } else if (err instanceof Error) {
                setAviso({ titulo: err.message, detalles: [] });
            } else {
                setAviso({
                    titulo: "Ocurrió un error al registrar la competencia.",
                    detalles: [],
                });
            }
        } finally {
            setEnviando(false);
        }
    };

    return {
        codigo,
        nombre,
        descripcion,
        enviando,
        aviso,
        competenciaCreadaNombre,
        camposConError,
        cerrarAviso,
        actualizarCodigo,
        actualizarNombre,
        actualizarDescripcion,
        reiniciarFormulario,
        confirmarAlta,
    };
}
