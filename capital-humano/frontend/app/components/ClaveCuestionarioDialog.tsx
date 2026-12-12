"use client";

import { useEffect, useRef, useState, type FormEvent } from "react";
import { emitirAlertaSonora } from "../services/alertaSonora";
import { validarClaveCuestionario } from "../services/cuestionariosApi";
import { ApiError } from "../services/evaluacionesApi";
import Button from "./Button";
import DialogBase from "./dialogos/DialogBase";

interface ClaveCuestionarioDialogProps {
  cuestionarioId: number;
  nombrePuesto: string;
  onValidada: () => void;
  onCancelar: () => void;
}

/**
 * CU001 3.A: antes de completar el cuestionario el candidato ingresa la clave que recibió con la
 * evaluación (Excel del CU025). La clave se ve con asteriscos y la valida el backend.
 */
export default function ClaveCuestionarioDialog({
  cuestionarioId,
  nombrePuesto,
  onValidada,
  onCancelar,
}: ClaveCuestionarioDialogProps) {
  const [clave, setClave] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [validando, setValidando] = useState(false);
  const claveRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    claveRef.current?.focus();
  }, [validando]);

  async function manejarSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setError(null);
    setValidando(true);
    try {
      await validarClaveCuestionario(cuestionarioId, clave);
      onValidada();
    } catch (err: unknown) {
      // 3.A.2.2 a 3.A.2.5: mensaje de error, alerta sonora y se blanquea el campo
      setError(err instanceof ApiError ? err.message : "No se pudo validar la clave. Intente nuevamente.");
      emitirAlertaSonora();
      setClave("");
      claveRef.current?.focus();
    } finally {
      setValidando(false);
    }
  }

  return (
    <DialogBase
      rol="dialog"
      variante="info"
      titulo="Clave de ingreso"
      resaltar="Clave"
      onSubmit={manejarSubmit}
      onEscape={validando ? undefined : onCancelar}
      botones={
        <>
          <Button variant="secondary" onClick={onCancelar} disabled={validando}>
            Cancelar
          </Button>
          <Button type="submit" disabled={validando || clave.length === 0}>
            {validando ? "Verificando…" : "Aceptar"}
          </Button>
        </>
      }
    >
      <p>
        Cuestionario <span className="font-mono text-xs text-slate-900">{nombrePuesto}</span>
      </p>

      <div className="mt-5 text-left">
        <label htmlFor="clave-cuestionario" className="mb-1.5 block text-sm font-medium text-slate-700">
          Clave <span className="text-red-600">*</span>
        </label>
        <input
          id="clave-cuestionario"
          ref={claveRef}
          type="password"
          maxLength={8}
          autoComplete="off"
          value={clave}
          onChange={(e) => {
            setClave(e.target.value.toUpperCase().replace(/[^A-Z0-9]/g, ""));
            if (error) setError(null);
          }}
          aria-invalid={error !== null}
          aria-describedby={error ? "error-clave" : "ayuda-clave"}
          className={`block w-full rounded-lg border bg-white px-3 py-2 font-mono text-sm tracking-widest text-slate-900 shadow-sm focus:outline-none focus:ring-2 ${
            error
              ? "border-red-300 focus:border-red-400 focus:ring-red-500/20"
              : "border-slate-300 focus:border-blue-500 focus:ring-blue-500/20"
          }`}
        />
        {error ? (
          <p id="error-clave" role="alert" className="mt-1.5 text-xs font-medium text-red-600">
            {error}
          </p>
        ) : (
          <p id="ayuda-clave" className="mt-1.5 text-xs text-slate-500">
            Es la clave de 8 caracteres que recibió junto con la evaluación.
          </p>
        )}
      </div>
    </DialogBase>
  );
}
