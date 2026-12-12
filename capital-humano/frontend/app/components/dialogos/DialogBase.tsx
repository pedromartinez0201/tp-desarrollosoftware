"use client";

import {
  useEffect,
  useId,
  useRef,
  type FormEventHandler,
  type KeyboardEvent as ReactKeyboardEvent,
  type ReactNode,
} from "react";

export type VarianteDialogo = "exito" | "error" | "aviso" | "confirmacion" | "info";

/** Color de la palabra resaltada del título según el tipo de diálogo. */
export const COLOR_RESALTADO: Record<VarianteDialogo, string> = {
  exito: "text-emerald-700",
  error: "text-red-600",
  aviso: "text-amber-700",
  confirmacion: "text-red-600",
  info: "text-blue-700",
};

const SELECTOR_ENFOCABLES =
  'a[href], button:not([disabled]), input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])';

interface DialogBaseProps {
  abierto?: boolean;
  variante: VarianteDialogo;
  titulo: string;
  /** Parte del título que se muestra en color (el texto del título no cambia). */
  resaltar?: string;
  /** Clase de color del resaltado si no se usa la de la variante. */
  claseResaltado?: string;
  /** Cuerpo del diálogo. */
  children: ReactNode;
  /** Botones del pie. */
  botones: ReactNode;
  /** Si se define, la tecla Esc la ejecuta. */
  onEscape?: () => void;
  /** Al abrirse enfoca el primer botón habilitado del pie. */
  enfocarPrimerBoton?: boolean;
  rol?: "dialog" | "alertdialog";
  /** Para diálogos con formulario: el contenedor se renderiza como <form>. */
  onSubmit?: FormEventHandler<HTMLFormElement>;
  /** Clases extra del cuerpo (por ejemplo, "text-left" para un formulario). */
  claseCuerpo?: string;
}

/**
 * Marco común de los diálogos del sistema (formato de ExportacionExitosaDialog): tarjeta redondeada
 * sobre fondo oscurecido, título con una palabra resaltada, línea separadora, cuerpo y botones.
 * Mantiene el foco dentro del diálogo mientras está abierto.
 */
export default function DialogBase({
  abierto = true,
  variante,
  titulo,
  resaltar,
  claseResaltado,
  children,
  botones,
  onEscape,
  enfocarPrimerBoton = false,
  rol = "alertdialog",
  onSubmit,
  claseCuerpo = "",
}: DialogBaseProps) {
  const idTitulo = useId();
  const idCuerpo = useId();
  const panelRef = useRef<HTMLDivElement & HTMLFormElement>(null);
  const pieRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (abierto && enfocarPrimerBoton) pieRef.current?.querySelector<HTMLButtonElement>("button:not([disabled])")?.focus();
  }, [abierto, enfocarPrimerBoton]);

  useEffect(() => {
    if (!abierto || !onEscape) return;
    const alPresionar = (e: KeyboardEvent) => {
      if (e.key === "Escape") onEscape();
    };
    document.addEventListener("keydown", alPresionar);
    return () => document.removeEventListener("keydown", alPresionar);
  }, [abierto, onEscape]);

  if (!abierto) return null;

  // Foco atrapado: Tab / Shift+Tab giran entre los elementos enfocables del diálogo
  function atraparFoco(e: ReactKeyboardEvent) {
    if (e.key !== "Tab" || !panelRef.current) return;
    const enfocables = Array.from(panelRef.current.querySelectorAll<HTMLElement>(SELECTOR_ENFOCABLES));
    if (enfocables.length === 0) {
      e.preventDefault();
      return;
    }
    const primero = enfocables[0];
    const ultimo = enfocables[enfocables.length - 1];
    const activo = document.activeElement;
    if (e.shiftKey && (activo === primero || !panelRef.current.contains(activo))) {
      e.preventDefault();
      ultimo.focus();
    } else if (!e.shiftKey && (activo === ultimo || !panelRef.current.contains(activo))) {
      e.preventDefault();
      primero.focus();
    }
  }

  const indice = resaltar ? titulo.indexOf(resaltar) : -1;
  const contenidoTitulo =
    resaltar && indice >= 0 ? (
      <>
        {titulo.slice(0, indice)}
        <span className={`font-semibold ${claseResaltado ?? COLOR_RESALTADO[variante]}`}>{resaltar}</span>
        {titulo.slice(indice + resaltar.length)}
      </>
    ) : (
      titulo
    );

  const propsPanel = {
    ref: panelRef,
    role: rol,
    "aria-modal": true,
    "aria-labelledby": idTitulo,
    "aria-describedby": idCuerpo,
    onKeyDown: atraparFoco,
    className: "w-full max-w-md rounded-2xl border border-slate-300 bg-white p-6 text-center shadow-xl",
  } as const;

  const contenido = (
    <>
      <h3 id={idTitulo} className="border-b border-slate-300 pb-3 text-lg font-medium text-slate-900">
        {contenidoTitulo}
      </h3>
      <div id={idCuerpo} className={`mt-4 text-sm text-slate-600 ${claseCuerpo}`}>
        {children}
      </div>
      <div ref={pieRef} className="mt-6 flex justify-center gap-3">
        {botones}
      </div>
    </>
  );

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-4">
      {onSubmit ? (
        <form {...propsPanel} onSubmit={onSubmit} noValidate>
          {contenido}
        </form>
      ) : (
        <div {...propsPanel}>{contenido}</div>
      )}
    </div>
  );
}

/** Dato del cuerpo con etiqueta y valor en monoespaciada (ej. "Nombre del archivo:"). */
export function DatoDialogo({ etiqueta, valor }: { etiqueta: string; valor: ReactNode }) {
  return (
    <div>
      <p className="font-medium text-slate-800">{etiqueta}</p>
      <p className="mt-0.5 break-all font-mono text-xs text-slate-600">{valor}</p>
    </div>
  );
}
