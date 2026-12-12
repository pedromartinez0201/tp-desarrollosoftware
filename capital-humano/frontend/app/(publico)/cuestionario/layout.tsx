import type { ReactNode } from "react";
import BarraCandidato from "@/app/components/shell/BarraCandidato";

/** Vista del candidato: sin sidebar, solo la barra con su usuario y Salir. */
export default function CuestionarioLayout({ children }: { children: ReactNode }) {
  return (
    <>
      <BarraCandidato />
      {children}
    </>
  );
}
