import type { EstadisticaImportacionDTO } from "../types/candidato";

const API_BASE =
  process.env.NEXT_PUBLIC_API_URL?.replace(/\/$/, "") ?? "http://localhost:8080/api";

export class CandidatosApiError extends Error {
  public readonly detalles: string[];

  constructor(
    message: string,
    public readonly status: number,
    detalles: string[] = []
  ) {
    super(message);
    this.name = "CandidatosApiError";
    this.detalles = detalles;
  }
}

async function leerError(res: Response): Promise<CandidatosApiError> {
  let detalle = "Ocurrió un error inesperado al importar los candidatos.";
  let detalles: string[] = [];

  try {
    const body = await res.json();
    if (typeof body?.detail === "string") detalle = body.detail;
    if (Array.isArray(body?.detalles)) {
      detalles = body.detalles.filter((item: unknown): item is string => typeof item === "string");
    }
  } catch {
    /* respuesta sin cuerpo JSON */
  }

  return new CandidatosApiError(detalle, res.status, detalles);
}

/** GestorCandidato.importarCandidatos(archivoCSV) */
export async function importarCandidatosCsv(
  archivo: File
): Promise<EstadisticaImportacionDTO> {
  const formData = new FormData();
  formData.append("archivo", archivo);

  const res = await fetch(`${API_BASE}/candidatos/importar`, {
    method: "POST",
    body: formData,
  });

  if (!res.ok) {
    throw await leerError(res);
  }

  return res.json() as Promise<EstadisticaImportacionDTO>;
}