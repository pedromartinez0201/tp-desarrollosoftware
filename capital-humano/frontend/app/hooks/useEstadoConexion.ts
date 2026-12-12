"use client";

import { useEffect, useState } from "react";

/** "verificando" mientras llega la primera respuesta; "sin-conexion" si la llamada falla. */
export type EstadoConexion = "verificando" | "LDAP" | "MOCK" | "sin-conexion";

// Ruta relativa: Next.js la reenvía al backend con los rewrites de next.config.ts
const URL_ESTADO = "/api/auth/estado";
const INTERVALO_MS = 60_000;
const TIEMPO_MAXIMO_MS = 5_000;

async function consultarEstado(): Promise<EstadoConexion> {
  const controlador = new AbortController();
  const temporizador = setTimeout(() => controlador.abort(), TIEMPO_MAXIMO_MS);
  try {
    const res = await fetch(URL_ESTADO, { cache: "no-store", signal: controlador.signal });
    if (!res.ok) return "sin-conexion";
    const cuerpo: unknown = await res.json();
    const origen = (cuerpo as { origen?: unknown } | null)?.origen;
    return origen === "LDAP" || origen === "MOCK" ? origen : "sin-conexion";
  } catch {
    return "sin-conexion";
  } finally {
    clearTimeout(temporizador);
  }
}

/** Estado real de la conexión con el backend y origen de la autenticación (GET /api/auth/estado). */
export function useEstadoConexion(): EstadoConexion {
  const [estado, setEstado] = useState<EstadoConexion>("verificando");

  useEffect(() => {
    let vigente = true;
    const actualizar = async () => {
      const nuevo = await consultarEstado();
      if (vigente) setEstado(nuevo);
    };

    void actualizar();
    const intervalo = setInterval(() => void actualizar(), INTERVALO_MS);
    return () => {
      vigente = false;
      clearInterval(intervalo);
    };
  }, []);

  return estado;
}
