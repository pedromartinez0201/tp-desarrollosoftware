import type { FactorDTO } from "../types";
import { ApiError } from "./competenciasApi";

const API_BASE = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api";

export interface CrearFactorPayload {
    codigo: string;
    nombre: string;
    descripcion: string;
    competenciaId: number;
    nroOrden: number;
}

// CU017 - Mecanismo de orden: factores existentes de la competencia seleccionada
export async function listarFactoresPorCompetencia(competenciaId: number): Promise<FactorDTO[]> {
    const response = await fetch(`${API_BASE}/competencias/${competenciaId}/factores`, {
        cache: "no-store",
    });
    if (!response.ok) {
        throw new ApiError("No se pudieron obtener los factores de la competencia.", response.status);
    }
    return response.json();
}

// CU017 - Dar de alta Factor (paso 2: el actor presiona "Aceptar")
export async function crearFactor(payload: CrearFactorPayload): Promise<FactorDTO> {
    const response = await fetch(`${API_BASE}/factores`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
    });

    if (!response.ok) {
        // 400 -> 2.A (faltan datos) | 409 -> 2.B / 2.C (duplicado) | 404 -> competencia inexistente
        let errorData: Record<string, unknown> | null = null;
        try {
            errorData = (await response.json()) as Record<string, unknown>;
        } catch {
            errorData = null;
        }

        const titulo =
            (typeof errorData?.detail === "string" && errorData.detail) ||
            "Error al registrar el factor.";

        const detalles = Array.isArray(errorData?.detalles)
            ? errorData.detalles.filter((d): d is string => typeof d === "string")
            : [];

        throw new ApiError(titulo, response.status, detalles);
    }

    return response.json();
}
