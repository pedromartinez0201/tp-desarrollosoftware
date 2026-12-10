import { CrearOpcionRespuestaPayload, OpcionRespuestaResponse } from "../types/opcionRespuesta";

const API_BASE = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api";

export class ApiError extends Error {
    detalles: string[];

    constructor(mensaje: string, detalles: string[] = []) {
        super(mensaje);
        this.name = "ApiError";
        this.detalles = detalles;
    }
}

export async function listarOpcionesRespuesta(nombre?: string): Promise<OpcionRespuestaResponse[]> {
    const query = nombre && nombre.trim() ? `?nombre=${encodeURIComponent(nombre.trim())}` : "";
    const response = await fetch(`${API_BASE}/opciones-respuesta${query}`, {
        cache: "no-store",
    });
    if (!response.ok) {
        throw new Error("No se pudieron obtener las opciones de respuesta.");
    }
    return response.json();
}

export async function crearOpcionRespuesta(
    payload: CrearOpcionRespuestaPayload
): Promise<OpcionRespuestaResponse> {
    const response = await fetch(`${API_BASE}/opciones-respuesta`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
    });

    if (!response.ok) {
        const rawText = await response.text().catch(() => "");
        let errorData: Record<string, unknown> | null = null;
        try {
            errorData = rawText ? (JSON.parse(rawText) as Record<string, unknown>) : null;
        } catch {
            errorData = null;
        }

        const titulo =
            (typeof errorData?.titulo === "string" && errorData.titulo) ||
            (typeof errorData?.mensaje === "string" && errorData.mensaje) ||
            (typeof errorData?.message === "string" && errorData.message) ||
            (typeof errorData?.error === "string" && errorData.error) ||
            (typeof errorData?.detail === "string" && errorData.detail) ||
            rawText.trim() ||
            "Error al registrar la opción de respuesta.";

        const detalles = Array.isArray(errorData?.detalles)
            ? errorData.detalles.filter((d): d is string => typeof d === "string")
            : [];

        throw new ApiError(titulo, detalles);
    }

    return response.json();
}
