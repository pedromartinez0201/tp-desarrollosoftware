"use client";

import { useEffect, useRef } from "react";
import type { CompetenciaDTO } from "../types";
import Button from "./Button";
import DialogBase from "./dialogos/DialogBase";

interface ConfirmDeleteCompetenciaDialogProps {
  competencia: CompetenciaDTO | null;
  eliminando: boolean;
  onConfirmar: () => void;
  onCancelar: () => void;
}

/** CU015 paso 2: confirmación con los botones ELIMINAR / CANCELAR. */
export default function ConfirmDeleteCompetenciaDialog({
  competencia,
  eliminando,
  onConfirmar,
  onCancelar,
}: ConfirmDeleteCompetenciaDialogProps) {
  const cancelarRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    if (competencia) cancelarRef.current?.focus();
  }, [competencia]);

  return (
    <DialogBase
      abierto={competencia !== null}
      variante="confirmacion"
      titulo="Eliminar competencia"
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
        Los datos de la competencia{" "}
        <span className="font-medium text-slate-900">{competencia?.nombre}</span>{" "}
        serán eliminados del sistema.
      </p>
    </DialogBase>
  );
}