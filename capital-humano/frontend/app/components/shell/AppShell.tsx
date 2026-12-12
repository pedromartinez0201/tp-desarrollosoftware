"use client";

import { useRouter } from "next/navigation";
import { useCallback, useEffect, useRef, useState, type KeyboardEvent, type ReactNode } from "react";
import { useSession } from "@/app/context/SessionContext";
import Cabecera from "./Cabecera";
import IndicadorConexion from "./IndicadorConexion";
import Sidebar from "./Sidebar";

const CLAVE_COLAPSADA = "capital_humano_sidebar_colapsada";

const SELECTOR_ENFOCABLES =
  'a[href], button:not([disabled]), [tabindex]:not([tabindex="-1"])';

/**
 * Estructura de pantalla del consultor: sidebar fija y colapsable en pantallas grandes, cajón
 * lateral en pantallas angostas (menos de lg) y cabecera con breadcrumb.
 */
export default function AppShell({ children }: { children: ReactNode }) {
  const router = useRouter();
  const { cerrarSesion } = useSession();
  const [colapsada, setColapsada] = useState(false);
  const [cajonAbierto, setCajonAbierto] = useState(false);
  const menuRef = useRef<HTMLButtonElement>(null);
  const cerrarRef = useRef<HTMLButtonElement>(null);
  const cajonRef = useRef<HTMLDivElement>(null);

  // Preferencia guardada: se lee después de montar; si el almacenamiento falla, queda expandida
  useEffect(() => {
    try {
      setColapsada(window.localStorage.getItem(CLAVE_COLAPSADA) === "1");
    } catch {
      // sin almacenamiento disponible
    }
  }, []);

  function alternarColapsada() {
    setColapsada((actual) => {
      const nueva = !actual;
      try {
        window.localStorage.setItem(CLAVE_COLAPSADA, nueva ? "1" : "0");
      } catch {
        // sin almacenamiento disponible: el cambio vale solo para esta visita
      }
      return nueva;
    });
  }

  const cerrarCajon = useCallback(() => {
    setCajonAbierto(false);
    requestAnimationFrame(() => menuRef.current?.focus());
  }, []);

  // Cajón abierto: foco en "cerrar" y Esc lo cierra
  useEffect(() => {
    if (!cajonAbierto) return;
    cerrarRef.current?.focus();
    const alPresionar = (e: globalThis.KeyboardEvent) => {
      if (e.key === "Escape") cerrarCajon();
    };
    document.addEventListener("keydown", alPresionar);
    return () => document.removeEventListener("keydown", alPresionar);
  }, [cajonAbierto, cerrarCajon]);

  // Foco atrapado dentro del cajón
  function atraparFoco(e: KeyboardEvent) {
    if (e.key !== "Tab" || !cajonRef.current) return;
    const enfocables = Array.from(cajonRef.current.querySelectorAll<HTMLElement>(SELECTOR_ENFOCABLES));
    if (enfocables.length === 0) return;
    const primero = enfocables[0];
    const ultimo = enfocables[enfocables.length - 1];
    if (e.shiftKey && document.activeElement === primero) {
      e.preventDefault();
      ultimo.focus();
    } else if (!e.shiftKey && document.activeElement === ultimo) {
      e.preventDefault();
      primero.focus();
    }
  }

  function salir() {
    setCajonAbierto(false);
    cerrarSesion();
    router.push("/login");
  }

  return (
    <div className="flex flex-1 bg-fondo">
      {/* Sidebar fija (lg en adelante) */}
      <aside
        id="sidebar-consultor"
        className={`sticky top-0 hidden h-screen shrink-0 transition-[width] duration-200 lg:block ${
          colapsada ? "w-[4.5rem]" : "w-64"
        }`}
      >
        <Sidebar colapsada={colapsada} onAlternar={alternarColapsada} onSalir={salir} />
      </aside>

      {/* Cajón lateral (menos de lg) */}
      {cajonAbierto && (
        <div className="fixed inset-0 z-40 lg:hidden">
          <div aria-hidden="true" className="absolute inset-0 bg-slate-900/40" onClick={cerrarCajon} />
          <div
            id="cajon-navegacion"
            ref={cajonRef}
            role="dialog"
            aria-modal="true"
            aria-label="Menú de navegación"
            onKeyDown={atraparFoco}
            className="absolute inset-y-0 left-0 w-72 max-w-[85vw] shadow-xl"
          >
            <Sidebar
              colapsada={false}
              onCerrar={cerrarCajon}
              onNavegar={() => setCajonAbierto(false)}
              onSalir={salir}
              cerrarRef={cerrarRef}
            />
          </div>
        </div>
      )}

      <div className="flex min-w-0 flex-1 flex-col">
        <Cabecera
          onAbrirMenu={() => setCajonAbierto(true)}
          menuAbierto={cajonAbierto}
          menuRef={menuRef}
          extra={<IndicadorConexion />}
        />
        <div className="flex flex-1 flex-col">{children}</div>
      </div>
    </div>
  );
}
