import type {
  AccesoCuestionarioRequest,
  AuthResponse,
  LoginConsultorRequest,
} from "../types/auth";

// Ruta relativa: Next.js la reenvía al backend con los rewrites de next.config.ts
const AUTH_URL = "/api/auth";

/** status 401 = credenciales o datos inválidos (CU001 5.A / 3.A.2); 0 = sin conexión; otros = error del servidor. */
export class AuthError extends Error {
  constructor(
    message: string,
    public readonly status: number,
  ) {
    super(message);
    this.name = "AuthError";
  }
}

async function leerDetalle(res: Response): Promise<string> {
  try {
    const body = await res.json();
    if (typeof body?.detail === "string" && body.detail) return body.detail;
  } catch {
    /* la respuesta no tenía cuerpo JSON */
  }
  return "Ocurrió un error inesperado. Intente nuevamente.";
}

async function post<T>(ruta: string, cuerpo: unknown): Promise<T> {
  let res: Response;
  try {
    res = await fetch(`${AUTH_URL}${ruta}`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(cuerpo),
      cache: "no-store",
    });
  } catch {
    throw new AuthError(
      "No se pudo conectar con el servidor. Verifique su conexión e intente nuevamente.",
      0,
    );
  }
  if (!res.ok) throw new AuthError(await leerDetalle(res), res.status);
  return res.json() as Promise<T>;
}

export function loginConsultor(datos: LoginConsultorRequest): Promise<AuthResponse> {
  return post<AuthResponse>("/login-consultor", datos);
}

export function accesoCuestionario(datos: AccesoCuestionarioRequest): Promise<AuthResponse> {
  return post<AuthResponse>("/acceso-cuestionario", datos);
}