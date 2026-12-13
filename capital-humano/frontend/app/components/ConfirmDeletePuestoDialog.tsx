"use client";

import { useEffect, useRef } from "react";
import type { PuestoDTO } from "../types/puesto";
import Button from "./Button";
import DialogBase from "./dialogos/DialogBase";

interface ConfirmDeletePuestoDialogProps {
  puesto: PuestoDTO | null;
  eliminando: boolean;
  onConfirmar: () => void;
  onCancelar: () => void;
}

/** CU011 paso 2: confirmación con los botones ELIMINAR / CANCELAR. */
export default function ConfirmDeletePuestoDialog({
  puesto,
  eliminando,
  onConfirmar,
  onCancelar,
}: ConfirmDeletePuestoDialogProps) {
  const cancelarRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    if (puesto) cancelarRef.current?.focus();
  }, [puesto]);

  return (
    <DialogBase
      abierto={puesto !== null}
      variante="confirmacion"
      titulo="Eliminar puesto"
      resaltar="Eliminar"
      onEscape={eliminando ? undefined : onCancelar}
      botones={
        <>
          <Button
            ref={cancelarRef}
            variant="secondary"
            onClick={onCancelar}
            disabled={eliminando}
          >
            CANCELAR
          </Button>
          <Button variant="danger" onClick={onConfirmar} disabled={eliminando}>
            {eliminando ? "ELIMINANDO…" : "ELIMINAR"}
          </Button>
        </>
      }
    >
      <p>
        Los datos del puesto{" "}
        <span className="font-medium text-slate-900">{puesto?.nombre}</span>{" "}
        serán eliminados del sistema.
      </p>
    </DialogBase>
  );
}