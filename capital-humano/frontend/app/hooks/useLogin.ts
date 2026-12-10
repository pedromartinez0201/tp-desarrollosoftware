"use client";

import { useCallback, useState } from "react";
import { reproducirAlertaSonora } from "../services/alertaSonoraAuth";
import { AuthError, accesoCuestionario, loginConsultor } from "../services/AuthApi";
import {
  LIMITES,
  TIPOS_DOCUMENTO,
  type AuthResponse,
  type ModoAcceso,
  type TipoDocumento,
} from "../types/auth";

interface CamposConsultor {
  usuario: string;
  password: string;
}

interface CamposCandidato {
  tipoDocumento: TipoDocumento;
  numeroDocumento: string;
  clave: string;
}

const CONSULTOR_VACIO: CamposConsultor = { usuario: "", password: "" };
const CANDIDATO_VACIO: CamposCandidato = { tipoDocumento: "DNI", numeroDocumento: "", clave: "" };

interface UseLoginOptions {
  /** Se invoca solo con autenticación exitosa. "clave" es la ingresada por el candidato (null para el consultor). */
  onAutenticado: (auth: AuthResponse, clave: string | null) => void;
}

export function useLogin({ onAutenticado }: UseLoginOptions) {
  // null = todavía no eligió el tipo de acceso (paso 2 del CU001)
  const [modo, setModo] = useState<ModoAcceso | null>(null);
  const [consultor, setConsultor] = useState<CamposConsultor>(CONSULTOR_VACIO);
  const [candidato, setCandidato] = useState<CamposCandidato>(CANDIDATO_VACIO);
  const [enviando, setEnviando] = useState(false);
  const [errorCredenciales, setErrorCredenciales] = useState<string | null>(null);
  const [errorServicio, setErrorServicio] = useState<string | null>(null);

  const limpiarCampos = useCallback(() => {
    setConsultor(CONSULTOR_VACIO);
    setCandidato(CANDIDATO_VACIO);
  }, []);

  const limpiarErrores = useCallback(() => {
    setErrorCredenciales(null);
    setErrorServicio(null);
  }, []);

  /** Se puede volver a elegir el tipo de acceso en cualquier momento. */
  const cambiarModo = useCallback(
    (nuevo: ModoAcceso) => {
      if (nuevo === modo) return;
      setModo(nuevo);
      limpiarCampos();
      limpiarErrores();
    },
    [modo, limpiarCampos, limpiarErrores],
  );

  // El identificador del consultor va SIEMPRE en mayúsculas, sin importar <Bloq Mayús>
  const cambiarUsuario = useCallback(
    (valor: string) =>
      setConsultor((p) => ({ ...p, usuario: valor.toUpperCase().slice(0, LIMITES.usuario) })),
    [],
  );
  const cambiarPassword = useCallback(
    (valor: string) => setConsultor((p) => ({ ...p, password: valor.slice(0, LIMITES.password) })),
    [],
  );
  const cambiarTipoDocumento = useCallback((valor: string) => {
    const tipo = TIPOS_DOCUMENTO.find((t) => t === valor);
    if (tipo) setCandidato((p) => ({ ...p, tipoDocumento: tipo }));
  }, []);
  const cambiarNumeroDocumento = useCallback(
    (valor: string) =>
      setCandidato((p) => ({
        ...p,
        numeroDocumento: valor.toUpperCase().slice(0, LIMITES.numeroDocumento),
      })),
    [],
  );
  const cambiarClave = useCallback(
    (valor: string) =>
      setCandidato((p) => ({ ...p, clave: valor.toUpperCase().slice(0, LIMITES.clave) })),
    [],
  );

  const enviar = useCallback(async () => {
    if (!modo || enviando) return;
    limpiarErrores();
    setEnviando(true);

    const solicitar = async (): Promise<{ auth: AuthResponse; clave: string | null } | null> => {
      try {
        if (modo === "CONSULTOR") {
          const auth = await loginConsultor(consultor);
          return { auth, clave: null };
        }
        const auth = await accesoCuestionario({
          tipoDocumento: candidato.tipoDocumento,
          numeroDocumento: candidato.numeroDocumento,
          clave: candidato.clave,
        });
        return { auth, clave: candidato.clave };
      } catch (err: unknown) {
        reproducirAlertaSonora();
        if (err instanceof AuthError && err.status === 401) {
          setErrorCredenciales(err.message); // 5.A.1 / 3.A.2.2
        } else {
          setErrorServicio(
            err instanceof AuthError ? err.message : "No se pudo completar la autenticación.",
          );
        }
        return null;
      } finally {
        setEnviando(false);
      }
    };

    const resultado = await solicitar();
    if (resultado) onAutenticado(resultado.auth, resultado.clave);
  }, [modo, enviando, consultor, candidato, limpiarErrores, onAutenticado]);

  /** 5.A.3 - 5.A.4 / 3.A.2.4 - 3.A.2.5: el actor cierra el error y los campos se blanquean. */
  const aceptarError = useCallback(() => {
    setErrorCredenciales(null);
    limpiarCampos();
  }, [limpiarCampos]);

  /** "Salir" en cualquier flujo: vuelve a la selección inicial del tipo de acceso. */
  const salir = useCallback(() => {
    setModo(null);
    limpiarCampos();
    limpiarErrores();
  }, [limpiarCampos, limpiarErrores]);

  return {
    modo,
    consultor,
    candidato,
    enviando,
    errorCredenciales,
    errorServicio,
    cambiarModo,
    cambiarUsuario,
    cambiarPassword,
    cambiarTipoDocumento,
    cambiarNumeroDocumento,
    cambiarClave,
    enviar,
    aceptarError,
    salir,
    cerrarErrorServicio: () => setErrorServicio(null),
  };
}