"use client";

import type { ReactNode } from "react";
import DialogBase from "./dialogos/DialogBase";

interface EstadoCuestionarioDialogProps {
  titulo: string;
  mensaje: ReactNode;
  estado: string;
  claseEstado: string;
  /** Parte del título que se muestra con el color del estado. */
  resaltar?: string;
  /** Botón Aceptar del pie. */
  children: ReactNode;
}

/** Aviso con el estado final del cuestionario (wireframes 026.1A, 026.1B y 026.8). Mismo marco que ExportacionExitosaDialog. */
export default function EstadoCuestionarioDialog({
  titulo,
  mensaje,
  estado,
  claseEstado,
  resaltar,
  children,
}: EstadoCuestionarioDialogProps) {
  // Se monta solo cuando hay un aviso: enfoca el primer botón para que <Enter> lo active
  return (
    <DialogBase
      variante="info"
      titulo={titulo}
      resaltar={resaltar}
      claseResaltado={claseEstado}
      enfocarPrimerBoton
      botones={children}
    >
      <p>{mensaje}</p>
      <p className="mt-5 text-base text-slate-800">
        Estado: <span className={`font-semibold ${claseEstado}`}>{estado}</span>
      </p>
    </DialogBase>
  );
}
