"use client";

import { useRouter } from "next/navigation";
import { useSession } from "@/app/context/SessionContext";
import Icono from "../iconos";
import { iniciales } from "./iniciales";

/** Barra mínima del candidato (sin menú): marca, usuario y Salir. */
export default function BarraCandidato() {
  const router = useRouter();
  const { sesion, cerrarSesion } = useSession();

  if (sesion?.rol !== "CANDIDATO") return null;

  const nombre = sesion.nombre;
  const etiqueta = `Candidato${sesion.numeroCandidato ? ` N.º ${sesion.numeroCandidato}` : ""}`;

  function salir() {
    cerrarSesion();
    router.push("/login");
  }

  return (
    <header className="sticky top-0 z-30 border-b border-borde bg-superficie">
      <div className="mx-auto flex h-16 max-w-6xl items-center justify-between gap-4 px-4 sm:px-6">
        <div className="flex items-center gap-3">
          {/* eslint-disable-next-line @next/next/no-img-element */}
          <img src="/logo-con-circuito.svg" alt="" width={36} height={36} className="h-9 w-9 rounded-lg" />
          <span className="leading-tight">
            <span className="block text-sm font-semibold text-texto">C@pital Humano</span>
            <span className="block text-xs text-texto-tenue">Evaluación de candidatos</span>
          </span>
        </div>

        <div className="flex items-center gap-3">
          <p className="hidden text-sm text-texto-suave sm:block">
            {etiqueta}: <span className="font-medium text-texto">{nombre}</span>
          </p>
          <div
            aria-hidden="true"
            className="flex h-9 w-9 items-center justify-center rounded-full bg-primario text-xs font-semibold text-white"
          >
            {iniciales(nombre)}
          </div>
          <button
            type="button"
            onClick={salir}
            aria-label="Salir"
            title="Salir"
            className="rounded-lg p-2 text-texto-suave transition-colors hover:bg-slate-100 hover:text-texto focus:outline-none focus-visible:ring-2 focus-visible:ring-primario"
          >
            <Icono nombre="salir" />
          </button>
        </div>
      </div>
    </header>
  );
}
