"use client";

import { useRouter } from "next/navigation";
import LoginAcceso from "@/app/components/LoginAcceso";
import { useSession } from "@/app/context/SessionContext";
import type { AuthResponse } from "@/app/types/auth";

export default function LoginPage() {
  const router = useRouter();
  const { ingresarComoConsultor, ingresarComoCandidato } = useSession();

  function alAutenticar(auth: AuthResponse) {
    if (auth.perfil === "CONSULTOR") {
      ingresarComoConsultor(auth.nombre || auth.usuario);
      router.push("/");
      return;
    }

    // CU026 paso 1: el candidato va directo a su cuestionario (instrucciones o wizard según el estado)
    ingresarComoCandidato(auth.usuario, auth.nombre, auth.cuestionarioId);
    router.push("/cuestionario");
  }

  return <LoginAcceso onAutenticado={alAutenticar} />;
}
