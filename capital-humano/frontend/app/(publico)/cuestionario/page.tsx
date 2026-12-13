"use client";

import { useCallback, useEffect } from "react";
import { useRouter } from "next/navigation";
import CompletarCuestionario from "@/app/components/CompletarCuestionario";
import RoleGuard from "@/app/components/RoleGuard";
import { useSession } from "@/app/context/SessionContext";

/**
 * CU026: el candidato ya se autenticó (CU001 3.A) y la sesión tiene su cuestionario habilitado.
 * El paso 1 decide la pantalla por el estado: ACTIVO -> Instrucciones; EN_PROCESO -> wizard (1.C);
 * vencido o con accesos excedidos -> aviso (1.A / 1.B).
 */
function FlujoCandidato() {
  const router = useRouter();
  const { sesion, cerrarSesion } = useSession();
  const cuestionarioId = sesion?.cuestionarioId;

  // Aceptar en los avisos, Cancelar y Salir terminan el CU: se cierra la sesión del candidato
  const terminar = useCallback(() => {
    cerrarSesion();
    router.replace("/login");
  }, [cerrarSesion, router]);

  // Sesión de una versión anterior, sin cuestionario: tiene que volver a ingresar
  useEffect(() => {
    if (cuestionarioId == null) terminar();
  }, [cuestionarioId, terminar]);

  if (cuestionarioId == null) return null;

  return <CompletarCuestionario cuestionarioId={cuestionarioId} onSalir={terminar} />;
}

export default function CuestionarioPage() {
  return (
    <RoleGuard allowedRoles={["CANDIDATO"]}>
      <FlujoCandidato />
    </RoleGuard>
  );
}
