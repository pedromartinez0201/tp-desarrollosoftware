"use client";

import { useEffect, useRef } from "react";
import Button from "./Button";
import DialogBase, { DatoDialogo } from "./dialogos/DialogBase";

interface ExportacionExitosaDialogProps {
  abierto: boolean;
  nombreArchivo: string;
  onAceptar: () => void;
}

/** CU025 paso 18: confirmación de exportación y retorno a la pantalla principal. */
export default function ExportacionExitosaDialog({
  abierto,
  nombreArchivo,
  onAceptar,
}: ExportacionExitosaDialogProps) {
  const aceptarRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    if (abierto) aceptarRef.current?.focus();
  }, [abierto]);

  return (
    <DialogBase
      abierto={abierto}
      variante="exito"
      titulo="Archivos exportados correctamente"
      resaltar="correctamente"
      botones={
        <Button ref={aceptarRef} onClick={onAceptar}>
          ACEPTAR
        </Button>
      }
    >
      <DatoDialogo etiqueta="Nombre del archivo:" valor={nombreArchivo} />
    </DialogBase>
  );
}
