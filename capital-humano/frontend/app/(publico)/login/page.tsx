"use client";

import { useRouter } from "next/navigation";
import LoginAcceso from "@/app/components/LoginAcceso";
import { useSession } from "@/app/context/SessionContext";
import type { AuthResponse } from "@/app/types/auth";

export default function LoginPage() {
  const router = useRouter();
  const { ingresarComoConsultor, ingresarComoCandidato } = useSession();

  function alAutenticar(auth: AuthResponse, _clave: string | null) {
    if (auth.perfil === "CONSULTOR") {
      ingresarComoConsultor(auth.nombre || auth.usuario);
      router.push("/");
      return;
    }

    ingresarComoCandidato(
      auth.candidatoId !== null ? String(auth.candidatoId) : "",
      auth.nombre,
    );
    router.push("/cuestionario");
  }

  return <LoginAcceso onAutenticado={alAutenticar} />;
}
