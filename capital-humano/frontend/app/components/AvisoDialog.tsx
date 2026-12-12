"use client";

import { useEffect, useRef } from "react";
import Button from "./Button";
import DialogBase, { type VarianteDialogo } from "./dialogos/DialogBase";

interface AvisoDialogProps {
  abierto: boolean;
  titulo: string;
  mensaje: string;
  items?: string[];
  onAceptar: () => void;
  /** Tipo de aviso: define el color de la parte resaltada del título. */
  variante?: VarianteDialogo;
  /** Parte del título que se muestra en color. */
  resaltar?: string;
}

/** Aviso modal con un único botón Aceptar (wireframes 025.6A.1 y 025.9A). Mismo marco que ExportacionExitosaDialog. */
export default function AvisoDialog({
  abierto,
  titulo,
  mensaje,
  items = [],
  onAceptar,
  variante = "aviso",
  resaltar,
}: AvisoDialogProps) {
  const aceptarRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    if (abierto) aceptarRef.current?.focus();
  }, [abierto]);

  return (
    <DialogBase
      abierto={abierto}
      variante={variante}
      titulo={titulo}
      resaltar={resaltar}
      botones={
        <Button ref={aceptarRef} onClick={onAceptar}>
          Aceptar
        </Button>
      }
    >
      <p>{mensaje}</p>
      {items.length > 0 && (
        <ul className="mt-3 space-y-0.5 font-mono text-xs text-slate-800">
          {items.map((item) => (
            <li key={item}>{item}</li>
          ))}
        </ul>
      )}
    </DialogBase>
  );
}
