import type {
  AltaPuestoDTO,
  CriteriosBusquedaPuesto,
  PuestoDTO,
} from "../types/puesto";

const PUESTOS_URL = "/api/puestos";

export class ApiError extends Error {
  public readonly detalles: string[];

  constructor(
    message: string,
    public readonly status: number,
    detalles: string[] = [],
  ) {
    super(message);
    this.name = "ApiError";
    this.detalles = detalles;
  }
}

/** El backend responde errores como ProblemDetail ("detail" y opcionalmente "detalles"). */
async function leerError(res: Response): Promise<ApiError> {
  let detalle = "Ocurrió un error inesperado. Intente nuevamente.";
  let detalles: string[] = [];
  try {
    const body = await res.json();
    if (typeof body?.detail === "string") detalle = body.detail;
    if (Array.isArray(body?.detalles)) {
      detalles = body.detalles.filter(
        (item: unknown): item is string => typeof item === "string",
      );
    }
  } catch {
    /* la respuesta no tenía cuerpo JSON */
  }
  return new ApiError(detalle, res.status, detalles);
}

/** GestorPuesto.buscar(codigo, nombre, empresa) — CU008 paso 3 */
export async function buscarPuestos(
  criterios: CriteriosBusquedaPuesto,
): Promise<PuestoDTO[]> {
  const params = new URLSearchParams();
  Object.entries(criterios).forEach(([clave, valor]) => {
    const limpio = valor.trim();
    if (limpio) params.set(clave, limpio);
  });

  const res = await fetch(`${PUESTOS_URL}?${params.toString()}`, {
    cache: "no-store",
  });
  if (!res.ok) throw await leerError(res);
  return res.json();
}

/** GestorPuesto.darAlta(dto) — CU009 paso 2 */
export async function darAltaPuesto(dto: AltaPuestoDTO): Promise<PuestoDTO> {
  const res = await fetch(PUESTOS_URL, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(dto),
  });
  if (!res.ok) throw await leerError(res);
  return res.json();
}

/** GestorPuesto.darBaja(id, usuario) — CU011 paso 3 */
export async function eliminarPuesto(
  id: number,
  usuario?: string,
): Promise<void> {
  const headers: Record<string, string> = {};
  if (usuario && usuario.trim()) {
    headers["X-Usuario"] = usuario.trim();
  }

  const res = await fetch(`${PUESTOS_URL}/${id}`, {
    method: "DELETE",
    headers,
  });
  if (!res.ok) throw await leerError(res);
}