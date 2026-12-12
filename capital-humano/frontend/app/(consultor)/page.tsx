"use client";

import Link from "next/link";
import Icono from "@/app/components/iconos";
import RoleGuard from "@/app/components/RoleGuard";
import { gruposParaRol } from "@/app/config/navigation";
import { useSession } from "@/app/context/SessionContext";

/** Menú principal del consultor: saludo y tarjetas de acciones generadas desde navigation.ts. */
export default function HomePage() {
  const { sesion } = useSession();
  const grupos = gruposParaRol(sesion?.rol).filter((grupo) => grupo.id !== "inicio");

  return (
    <RoleGuard allowedRoles={["CONSULTOR"]}>
      <main className="mx-auto w-full max-w-6xl px-4 py-8 sm:px-6 lg:py-10">
        <p className="text-sm font-medium text-primario">Hola, {sesion?.nombre}</p>
        <h1 className="mt-1 text-2xl font-bold tracking-tight text-texto">
          Le damos la bienvenida a C@pital Humano
        </h1>
        <p className="mt-1.5 text-sm text-texto-suave">Seleccione una opción para comenzar.</p>

        {grupos.map((grupo) => (
          <section key={grupo.id} aria-labelledby={`grupo-${grupo.id}`} className="mt-8">
            <h2
              id={`grupo-${grupo.id}`}
              className="text-xs font-semibold uppercase tracking-wider text-texto-tenue"
            >
              {grupo.titulo}
            </h2>
            <ul className="mt-3 grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
              {grupo.items.map((item) => (
                <li
                  key={item.href}
                  className="group relative flex flex-col rounded-2xl border border-borde bg-superficie p-5 shadow-sm transition hover:border-primario/40 hover:shadow-md focus-within:ring-2 focus-within:ring-primario"
                >
                  <span className="flex h-10 w-10 items-center justify-center rounded-xl bg-primario-suave text-primario">
                    <Icono nombre={item.icono} />
                  </span>
                  <h3 className="mt-4 text-base font-semibold text-texto">{item.label}</h3>
                  <p className="mt-1 flex-1 text-sm text-texto-suave">{item.description}</p>
                  <Link
                    href={item.href}
                    aria-label={`Comenzar: ${item.label}`}
                    className="mt-5 inline-flex items-center gap-1.5 self-start rounded-lg bg-primario px-3.5 py-2 text-sm font-medium text-white shadow-sm transition-colors after:absolute after:inset-0 after:rounded-2xl focus:outline-none group-hover:bg-primario-hover"
                  >
                    Comenzar
                    <Icono
                      nombre="flechaDerecha"
                      className="h-4 w-4 transition-transform group-hover:translate-x-0.5"
                    />
                  </Link>
                </li>
              ))}
            </ul>
          </section>
        ))}
      </main>
    </RoleGuard>
  );
}
