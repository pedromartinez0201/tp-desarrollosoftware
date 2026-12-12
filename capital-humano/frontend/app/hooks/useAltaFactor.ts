import { useEffect, useMemo, useState } from "react";
import { ApiError, listarCompetencias } from "../services/competenciasApi";
import { crearFactor, listarFactoresPorCompetencia } from "../services/factoresApi";
import type { CompetenciaDTO, FactorDTO } from "../types";

export interface AvisoFormulario {
    titulo: string;
    detalles: string[];
}

export type CampoFactor = "competencia" | "nroOrden" | "codigo" | "nombre" | "descripcion";

export function useAltaFactor() {
    const [competencias, setCompetencias] = useState<CompetenciaDTO[]>([]);
    const [factoresExistentes, setFactoresExistentes] = useState<FactorDTO[]>([]);

    const [competenciaId, setCompetenciaId] = useState("");
    const [nroOrden, setNroOrden] = useState("");
    const [codigo, setCodigo] = useState("");
    const [nombre, setNombre] = useState("");
    const [descripcion, setDescripcion] = useState("");

    const [cargandoFactores, setCargandoFactores] = useState(false);
    const [enviando, setEnviando] = useState(false);
    const [aviso, setAviso] = useState<AvisoFormulario | null>(null);
    const [factorCreadoNombre, setFactorCreadoNombre] = useState<string | null>(null);
    // Campos que se marcan en rojo (flujos 2.A, 2.B y 2.C)
    const [camposConError, setCamposConError] = useState<CampoFactor[]>([]);

    // Paso 1: cargar el combo de competencias
    useEffect(() => {
        listarCompetencias()
            .then(setCompetencias)
            .catch(() =>
                setAviso({ titulo: "No se pudieron cargar las competencias.", detalles: [] })
            );
    }, []);

    // Nros de orden ya usados en la competencia seleccionada
    const ordenesUsados = useMemo(
        () => new Set(factoresExistentes.map((f) => f.nroOrden)),
        [factoresExistentes]
    );

    // Nros de orden disponibles para elegir: los libres entre 1 y el siguiente al mayor usado
    const ordenesDisponibles = useMemo(() => {
        const maximo = factoresExistentes.reduce((max, f) => Math.max(max, f.nroOrden ?? 0), 0);
        const libres: number[] = [];
        for (let n = 1; n <= maximo + 1; n++) {
            if (!ordenesUsados.has(n)) libres.push(n);
        }
        return libres;
    }, [factoresExistentes, ordenesUsados]);

    const cerrarAviso = () => setAviso(null);

    const limpiarError = (campo: CampoFactor) =>
        setCamposConError((prev) => prev.filter((c) => c !== campo));

    // Req. Especial (mecanismo de orden): al elegir la competencia se muestran sus factores
    // con su nro de orden y se sugiere el siguiente libre.
    const seleccionarCompetencia = async (valor: string) => {
        setAviso(null);
        limpiarError("competencia");
        limpiarError("nroOrden");
        setCompetenciaId(valor);
        setFactoresExistentes([]);
        setNroOrden("");

        if (!valor) return;

        try {
            setCargandoFactores(true);
            const factores = await listarFactoresPorCompetencia(Number(valor));
            const ordenados = [...factores].sort((a, b) => (a.nroOrden ?? 0) - (b.nroOrden ?? 0));
            setFactoresExistentes(ordenados);

            const usados = new Set(ordenados.map((f) => f.nroOrden));
            let siguiente = 1;
            while (usados.has(siguiente)) siguiente++;
            setNroOrden(String(siguiente));
        } catch {
            setAviso({ titulo: "No se pudieron cargar los factores de la competencia.", detalles: [] });
        } finally {
            setCargandoFactores(false);
        }
    };

    const actualizarNroOrden = (valor: string) => {
        setAviso(null);
        limpiarError("nroOrden");
        setNroOrden(valor);
    };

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
        setCompetenciaId("");
        setFactoresExistentes([]);
        setNroOrden("");
        setCodigo("");
        setNombre("");
        setDescripcion("");
        setAviso(null);
        setCamposConError([]);
        setFactorCreadoNombre(null);
    };

    // Flujo 2.A: se detallan TODAS las omisiones juntas
    const validarOmisionesLocales = (): { faltantes: string[]; campos: CampoFactor[] } => {
        const faltantes: string[] = [];
        const campos: CampoFactor[] = [];
        if (!competenciaId) {
            faltantes.push("Competencia");
            campos.push("competencia");
        }
        if (!nroOrden) {
            faltantes.push("Nro de orden");
            campos.push("nroOrden");
        }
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
            const creado = await crearFactor({
                codigo: codigo.trim().toUpperCase(),
                nombre: nombre.trim().toUpperCase(),
                descripcion: descripcion.trim().toUpperCase(),
                competenciaId: Number(competenciaId),
                nroOrden: Number(nroOrden),
            });
            // Paso 3: el factor se registro -> se muestra "¿Desea cargar otro?"
            setFactorCreadoNombre(creado.nombre);
        } catch (err) {
            if (err instanceof ApiError) {
                if (err.status === 409) {
                    // 2.C: nro de orden repetido | 2.B: codigo y/o nombre existente
                    const esNroOrden = err.detalles.some((d) => d.startsWith("Nro de orden"));
                    setCamposConError(esNroOrden ? ["nroOrden"] : ["codigo", "nombre"]);
                } else if (err.status === 404) {
                    setCamposConError(["competencia"]);
                }
                setAviso({ titulo: err.message, detalles: err.detalles });
            } else if (err instanceof Error) {
                setAviso({ titulo: err.message, detalles: [] });
            } else {
                setAviso({ titulo: "Ocurrió un error al registrar el factor.", detalles: [] });
            }
        } finally {
            setEnviando(false);
        }
    };

    return {
        competencias,
        factoresExistentes,
        ordenesDisponibles,
        competenciaId,
        nroOrden,
        codigo,
        nombre,
        descripcion,
        cargandoFactores,
        enviando,
        aviso,
        factorCreadoNombre,
        camposConError,
        cerrarAviso,
        seleccionarCompetencia,
        actualizarNroOrden,
        actualizarCodigo,
        actualizarNombre,
        actualizarDescripcion,
        reiniciarFormulario,
        confirmarAlta,
    };
}
