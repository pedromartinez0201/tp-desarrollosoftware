"use client";

import { useEstadoConexion, type EstadoConexion } from "@/app/hooks/useEstadoConexion";

const PRESENTACION: Record<EstadoConexion, { texto: string; punto: string; color: string }> = {
  verificando: { texto: "Verificando conexión…", punto: "bg-slate-300", color: "text-texto-tenue" },
  LDAP: { texto: "Conectado • LDAP", punto: "bg-exito", color: "text-exito" },
  MOCK: { texto: "Modo desarrollo • Mock", punto: "bg-aviso", color: "text-aviso" },
  "sin-conexion": { texto: "Sin conexión", punto: "bg-error", color: "text-error" },
};

/** Punto de color y texto con el estado real de la conexión (a la derecha de la cabecera). */
export default function IndicadorConexion() {
  const estado = useEstadoConexion();
  const { texto, punto, color } = PRESENTACION[estado];

  return (
    <p
      role="status"
      aria-live="polite"
      title={texto}
      className={`flex shrink-0 items-center gap-2 rounded-full border border-borde bg-fondo px-3 py-1 text-xs font-medium ${color}`}
    >
      <span aria-hidden="true" className={`h-2 w-2 shrink-0 rounded-full ${punto}`} />
      {/* En pantallas muy angostas queda solo el punto; el texto sigue disponible para lectores */}
      <span className="sr-only sm:not-sr-only">{texto}</span>
    </p>
  );
}
