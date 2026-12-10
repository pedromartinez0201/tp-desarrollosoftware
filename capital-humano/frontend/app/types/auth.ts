export type ModoAcceso = "CONSULTOR" | "CANDIDATO";
export type PerfilUsuario = "CONSULTOR" | "CANDIDATO";

export const TIPOS_DOCUMENTO = ["DNI", "LE", "LC", "PP"] as const;
export type TipoDocumento = (typeof TIPOS_DOCUMENTO)[number];

/** Límites del CU001. Usuario y contraseña son los que define el LDAP; la clave es la que genera el CU025. */
export const LIMITES = {
  usuario: 15,
  password: 20,
  numeroDocumento: 20,
  clave: 8,
} as const;

export interface LoginConsultorRequest {
  usuario: string;
  password: string;
}

export interface AccesoCuestionarioRequest {
  tipoDocumento: string;
  numeroDocumento: string;
  clave: string;
}

/** Contrato del backend: AuthResponseDTO. */
export interface AuthResponse {
  autenticado: boolean;
  perfil: PerfilUsuario;
  usuario: string;
  nombre: string;
  permisos: string[];
  candidatoId: number | null;
  cuestionarioId: number | null;
}