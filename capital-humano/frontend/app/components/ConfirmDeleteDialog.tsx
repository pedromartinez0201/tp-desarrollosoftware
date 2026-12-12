"use client";

import { useEffect, useRef } from "react";
import type { PreguntaDTO } from "../types";
import Button from "./Button";
import DialogBase from "./dialogos/DialogBase";

interface ConfirmDeleteDialogProps {
  pregunta: PreguntaDTO | null;
  eliminando: boolean;
  onConfirmar: () => void;
  onCancelar: () => void;
}

/** CU023 paso 2: confirmación con los botones ELIMINAR / CANCELAR. */
export default function ConfirmDeleteDialog({
  pregunta,
  eliminando,
  onConfirmar,
  onCancelar,
}: ConfirmDeleteDialogProps) {
  const cancelarRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    if (pregunta) cancelarRef.current?.focus();
  }, [pregunta]);

  return (
    <DialogBase
      abierto={pregunta !== null}
      variante="confirmacion"
      titulo="Eliminar pregunta"
      resaltar="Eliminar"
      onEscape={eliminando ? undefined : onCancelar}
      botones={
        <>
          <Button ref={cancelarRef} variant="secondary" onClick={onCancelar} disabled={eliminando}>
            CANCELAR
          </Button>
          <Button variant="danger" onClick={onConfirmar} disabled={eliminando}>
            {eliminando ? "ELIMINANDO…" : "ELIMINAR"}
          </Button>
        </>
      }
    >
      <p>
        Los datos de la pregunta{" "}
        <span className="font-medium text-slate-900">{pregunta?.nombre}</span> serán eliminados del
        sistema.
      </p>
    </DialogBase>
  );
}
