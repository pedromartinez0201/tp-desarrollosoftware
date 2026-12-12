"use client";

import Button from "./Button";
import DialogBase from "./dialogos/DialogBase";

interface CargarOtroDialogProps {
  abierto: boolean;
  /** Ej. "Competencia registrada". */
  titulo: string;
  /** Parte del título que se muestra en color (ej. "registrada"). */
  resaltar?: string;
  /** Texto antes del nombre (ej. "La competencia"). */
  prefijo: string;
  nombre: string;
  /** Ej. "¿Desea cargar otra?". */
  pregunta: string;
  onSi: () => void;
  onNo: () => void;
}

/** Cartel de alta exitosa con "¿Desea cargar otro/a?" y botones SÍ / NO (CU de alta). */
export default function CargarOtroDialog({
  abierto,
  titulo,
  resaltar,
  prefijo,
  nombre,
  pregunta,
  onSi,
  onNo,
}: CargarOtroDialogProps) {
  return (
    <DialogBase
      abierto={abierto}
      rol="dialog"
      variante="exito"
      titulo={titulo}
      resaltar={resaltar}
      botones={
        <>
          <Button type="button" variant="secondary" onClick={onNo}>
            NO
          </Button>
          <Button type="button" autoFocus onClick={onSi}>
            SÍ
          </Button>
        </>
      }
    >
      <p>
        {prefijo} <span className="font-semibold text-slate-900">{nombre}</span> se ha creado
        correctamente. {pregunta}
      </p>
    </DialogBase>
  );
}
