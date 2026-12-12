"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import type { ReactNode, Ref } from "react";
import { seccionActual } from "@/app/config/navigation";
import Icono from "../iconos";

interface CabeceraProps {
  onAbrirMenu: () => void;
  menuAbierto: boolean;
  menuRef?: Ref<HTMLButtonElement>;
  /** Contenido a la derecha (indicador de conexión). */
  extra?: ReactNode;
}

const FOCO = "focus:outline-none focus-visible:ring-2 focus-visible:ring-primario";

/** Cabecera blanca del consultor con el breadcrumb generado desde navigation.ts. */
export default function Cabecera({ onAbrirMenu, menuAbierto, menuRef, extra }: CabeceraProps) {
  const pathname = usePathname();
  const seccion = seccionActual(pathname);
  const enSeccion = seccion !== null && pathname === seccion.href;

  return (
    <header className="sticky top-0 z-30 flex h-16 shrink-0 items-center gap-3 border-b border-borde bg-superficie px-4 sm:px-6">
      <button
        ref={menuRef}
        type="button"
        onClick={onAbrirMenu}
        aria-label="Abrir menú de navegación"
        aria-expanded={menuAbierto}
        aria-controls="cajon-navegacion"
        className={`-ml-1 rounded-lg p-2 text-texto-suave hover:bg-slate-100 hover:text-texto lg:hidden ${FOCO}`}
      >
        <Icono nombre="menu" className="h-6 w-6" />
      </button>

      <nav aria-label="Ruta de navegación" className="min-w-0 flex-1">
        <ol className="flex items-center gap-1.5 text-sm">
          <li>
            {seccion ? (
              <Link href="/" className={`rounded text-texto-tenue hover:text-texto ${FOCO}`}>
                Inicio
              </Link>
            ) : (
              <span aria-current="page" className="font-medium text-texto">
                Inicio
              </span>
            )}
          </li>
          {seccion && (
            <li className="flex min-w-0 items-center gap-1.5">
              <Icono nombre="chevronDerecha" className="h-4 w-4 shrink-0 text-borde-fuerte" />
              {enSeccion ? (
                <span aria-current="page" className="truncate font-medium text-texto">
                  {seccion.label}
                </span>
              ) : (
                <Link href={seccion.href} className={`truncate rounded text-texto-tenue hover:text-texto ${FOCO}`}>
                  {seccion.label}
                </Link>
              )}
            </li>
          )}
        </ol>
      </nav>

      {extra}
    </header>
  );
}
