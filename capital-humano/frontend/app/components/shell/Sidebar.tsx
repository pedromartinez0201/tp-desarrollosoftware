"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import type { Ref } from "react";
import { estaActivo, gruposParaRol } from "@/app/config/navigation";
import { useSession } from "@/app/context/SessionContext";
import Icono from "../iconos";
import { iniciales } from "./iniciales";

const FOCO = "focus:outline-none focus-visible:ring-2 focus-visible:ring-white/70";

interface SidebarProps {
  /** Solo íconos (únicamente en la sidebar fija de pantallas grandes). */
  colapsada: boolean;
  /** Botón para colapsar / expandir (sidebar fija). */
  onAlternar?: () => void;
  /** Botón para cerrar el cajón (pantallas angostas). */
  onCerrar?: () => void;
  /** Se llama al elegir un ítem (el cajón se cierra al navegar). */
  onNavegar?: () => void;
  onSalir: () => void;
  cerrarRef?: Ref<HTMLButtonElement>;
}

/** Barra lateral del consultor: logo, ítems agrupados de navigation.ts y usuario con Salir. */
export default function Sidebar({
  colapsada,
  onAlternar,
  onCerrar,
  onNavegar,
  onSalir,
  cerrarRef,
}: SidebarProps) {
  const pathname = usePathname();
  const { sesion } = useSession();
  const grupos = gruposParaRol(sesion?.rol);
  const nombre = sesion?.nombre ?? "";

  return (
    <div className="flex h-full flex-col bg-sidebar text-sidebar-texto">
      {/* Marca */}
      <div
        className={`flex h-16 shrink-0 items-center gap-3 border-b border-sidebar-borde ${
          colapsada ? "justify-center px-2" : "px-4"
        }`}
      >
        {/* eslint-disable-next-line @next/next/no-img-element */}
        <img src="/logo-con-circuito.svg" alt="" width={36} height={36} className="h-9 w-9 shrink-0 rounded-lg" />
        {!colapsada && (
          <span className="min-w-0 flex-1 leading-tight">
            <span className="block truncate text-sm font-semibold text-white">C@pital Humano</span>
            <span className="block truncate text-xs text-sidebar-texto-tenue">Evaluación de candidatos</span>
          </span>
        )}
        {onCerrar && (
          <button
            ref={cerrarRef}
            type="button"
            onClick={onCerrar}
            aria-label="Cerrar menú de navegación"
            className={`rounded-lg p-1.5 text-sidebar-texto-tenue hover:bg-sidebar-hover hover:text-white ${FOCO}`}
          >
            <Icono nombre="cerrar" />
          </button>
        )}
      </div>

      {/* Navegación */}
      {/* Colapsada no recorta: los tooltips salen por fuera de la barra */}
      <nav
        aria-label="Navegación principal"
        className={`flex-1 px-3 py-4 ${colapsada ? "overflow-visible" : "overflow-y-auto"}`}
      >
        {grupos.map((grupo, indice) => (
          <div key={grupo.id} className={indice > 0 ? "mt-5" : undefined}>
            {grupo.titulo &&
              (colapsada ? (
                <hr className="mx-2 mb-3 border-sidebar-borde" />
              ) : (
                <p className="mb-2 px-3 text-[11px] font-semibold uppercase tracking-wider text-sidebar-texto-tenue">
                  {grupo.titulo}
                </p>
              ))}
            <ul className="space-y-1">
              {grupo.items.map((item) => {
                const activo = estaActivo(pathname, item.href);
                return (
                  <li key={item.href} className="group relative">
                    <Link
                      href={item.href}
                      onClick={onNavegar}
                      aria-current={activo ? "page" : undefined}
                      aria-label={colapsada ? item.label : undefined}
                      className={`flex items-center gap-3 rounded-lg py-2 text-sm font-medium transition-colors ${FOCO} ${
                        colapsada ? "justify-center px-2" : "px-3"
                      } ${
                        activo
                          ? "bg-sidebar-activo text-white"
                          : "text-sidebar-texto hover:bg-sidebar-hover hover:text-white"
                      }`}
                    >
                      <Icono nombre={item.icono} className="h-5 w-5 shrink-0" />
                      {!colapsada && <span className="truncate">{item.label}</span>}
                    </Link>
                    {colapsada && (
                      <span
                        aria-hidden="true"
                        className="pointer-events-none invisible absolute left-full top-1/2 z-50 ml-3 -translate-y-1/2 whitespace-nowrap rounded-md bg-slate-900 px-2.5 py-1.5 text-xs font-medium text-white opacity-0 shadow-lg transition-opacity group-hover:visible group-hover:opacity-100 group-focus-within:visible group-focus-within:opacity-100"
                      >
                        {item.label}
                      </span>
                    )}
                  </li>
                );
              })}
            </ul>
          </div>
        ))}
      </nav>

      {/* Colapsar / expandir */}
      {onAlternar && (
        <div className="border-t border-sidebar-borde px-3 py-2">
          <button
            type="button"
            onClick={onAlternar}
            aria-label={colapsada ? "Expandir menú lateral" : "Colapsar menú lateral"}
            aria-expanded={!colapsada}
            aria-controls="sidebar-consultor"
            title={colapsada ? "Expandir menú" : undefined}
            className={`flex w-full items-center gap-3 rounded-lg py-2 text-sm text-sidebar-texto-tenue transition-colors hover:bg-sidebar-hover hover:text-white ${FOCO} ${
              colapsada ? "justify-center px-2" : "px-3"
            }`}
          >
            <Icono nombre={colapsada ? "expandir" : "colapsar"} className="h-5 w-5 shrink-0" />
            {!colapsada && <span>Colapsar menú</span>}
          </button>
        </div>
      )}

      {/* Usuario */}
      <div
        className={`flex shrink-0 items-center gap-3 border-t border-sidebar-borde py-3 ${
          colapsada ? "flex-col px-2" : "px-4"
        }`}
      >
        <div
          aria-hidden="true"
          title={colapsada ? nombre : undefined}
          className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-primario text-xs font-semibold text-white"
        >
          {iniciales(nombre)}
        </div>
        {!colapsada && (
          <div className="min-w-0 flex-1 leading-tight">
            <p className="truncate text-sm font-medium text-white">{nombre}</p>
            <p className="text-xs text-sidebar-texto-tenue">Consultor</p>
          </div>
        )}
        <button
          type="button"
          onClick={onSalir}
          aria-label="Salir"
          title="Salir"
          className={`rounded-lg p-2 text-sidebar-texto-tenue transition-colors hover:bg-sidebar-hover hover:text-white ${FOCO}`}
        >
          <Icono nombre="salir" />
        </button>
      </div>
    </div>
  );
}
