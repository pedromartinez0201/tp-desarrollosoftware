import type { CompetenciaDTO } from "../types";

const API_BASE = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api";

export class ApiError extends Error {
    detalles: string[];
    status: number;

    constructor(mensaje: string, status: number, detalles: string[] = []) {
        super(mensaje);
        this.name = "ApiError";
        this.status = status;
        this.detalles = detalles;
    }
}

export interface CrearCompetenciaPayload {
    codigo: string;
    nombre: string;
    descripcion: string;
}

async function leerError(response: Response, mensajePorDefecto: string): Promise<ApiError> {
    let errorData: Record<string, unknown> | null = null;
    try {
        errorData = (await response.json()) as Record<string, unknown>;
    } catch {
        errorData = null;
    }

    const titulo =
        (typeof errorData?.detail === "string" && errorData.detail) ||
        mensajePorDefecto;

    const detalles = Array.isArray(errorData?.detalles)
        ? errorData.detalles.filter((d): d is string => typeof d === "string")
        : [];

    return new ApiError(titulo, response.status, detalles);
}

// CU013 - Dar de alta Competencia (paso 2: el actor presiona "Aceptar")
export async function crearCompetencia(payload: CrearCompetenciaPayload): Promise<CompetenciaDTO> {
    const response = await fetch(`${API_BASE}/competencias`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
    });

    if (!response.ok) {
        // 400 -> flujo 2.A (faltan datos) | 409 -> flujo 2.B (codigo y/o nombre existente)
        throw await leerError(response, "Error al registrar la competencia.");
    }

    return response.json();
}

// CU017 - Paso 1: combo de competencias
export async function listarCompetencias(): Promise<CompetenciaDTO[]> {
    const response = await fetch(`${API_BASE}/competencias`, { cache: "no-store" });
    if (!response.ok) {
        throw new ApiError("No se pudieron obtener las competencias.", response.status);
    }
    return response.json();
}

// CU012 - Gestionar Competencias (búsqueda por nombre; sin filtro lista todas las activas)
export async function buscarCompetencias(nombre?: string): Promise<CompetenciaDTO[]> {
    const filtro = nombre?.trim();
    const query = filtro ? `?nombre=${encodeURIComponent(filtro)}` : "";
    const response = await fetch(`${API_BASE}/competencias${query}`, { cache: "no-store" });

    if (!response.ok) {
        throw new ApiError("No se pudieron buscar las competencias.", response.status);
    }

    return response.json();
}

// CU015 - Dar de baja Competencia (paso 3: baja lógica + auditoría)
export async function eliminarCompetencia(id: number, usuario?: string): Promise<void> {
    const headers: Record<string, string> = {};
    if (usuario && usuario.trim()) {
        headers["X-Usuario"] = usuario.trim();
    }

    const response = await fetch(`${API_BASE}/competencias/${id}`, {
        method: "DELETE",
        headers,
    });

    if (!response.ok) {
        throw await leerError(response, "No se pudo eliminar la competencia.");
    }
}