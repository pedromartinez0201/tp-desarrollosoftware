"use client";

import { useEffect, useRef, type FormEvent } from "react";
import { useLogin } from "../hooks/useLogin";
import { LIMITES, TIPOS_DOCUMENTO, type AuthResponse, type ModoAcceso } from "../types/auth";
import AvisoDialog from "./AvisoDialog";
import Button from "./Button";
import Feedback from "./Feedback";

const OPCIONES: { modo: ModoAcceso; titulo: string; etiqueta: string; descripcion: string }[] = [
  {
    modo: "CONSULTOR",
    titulo: "Consultor",
    etiqueta: "Gestión y Evaluación",
    descripcion:
      "Accedé al menú principal, a la gestión de preguntas y a la evaluación de candidatos.",
  },
  {
    modo: "CANDIDATO",
    titulo: "Candidato",
    etiqueta: "Cuestionarios",
    descripcion:
      "Ingresá con tu documento y la clave que te entregó la consultora para completar tu cuestionario.",
  },
];

const INPUT =
  "block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 shadow-sm placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20";
const LABEL = "mb-1.5 block text-sm font-medium text-slate-700";

interface LoginAccesoProps {
  onAutenticado: (auth: AuthResponse, clave: string | null) => void;
}

export default function LoginAcceso({ onAutenticado }: LoginAccesoProps) {
  const login = useLogin({ onAutenticado });
  const usuarioRef = useRef<HTMLInputElement>(null);
  const tipoRef = useRef<HTMLSelectElement>(null);

  // Al elegir el tipo de acceso, el foco va al primer campo
  useEffect(() => {
    if (login.modo === "CONSULTOR") usuarioRef.current?.focus();
    if (login.modo === "CANDIDATO") tipoRef.current?.focus();
  }, [login.modo]);

  function manejarSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    void login.enviar();
  }

  function aceptarError() {
    login.aceptarError();
    // el CU continúa en el paso 4 (consultor) o 3.A (candidato)
    requestAnimationFrame(() => {
      (login.modo === "CONSULTOR" ? usuarioRef.current : tipoRef.current)?.focus();
    });
  }

  return (
    <div className="flex-1 bg-slate-50">
      <main className="mx-auto max-w-5xl px-4 py-10 sm:px-6">
        <span className="inline-block rounded-md bg-blue-50 px-2.5 py-1 text-xs font-medium text-blue-700">
          Acceso
        </span>
        <h1 className="mt-3 text-2xl font-semibold tracking-tight text-slate-900">
          Seleccioná tu tipo de acceso en C@pital Humano
        </h1>

        <div role="group" aria-label="Tipo de acceso" className="mt-8 grid gap-4 sm:grid-cols-2">
          {OPCIONES.map((opcion) => {
            const activa = login.modo === opcion.modo;
            return (
              <button
                key={opcion.modo}
                type="button"
                aria-pressed={activa}
                onClick={() => login.cambiarModo(opcion.modo)}
                className={`rounded-xl border bg-white p-6 text-left shadow-sm transition focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-500 ${
                  activa
                    ? "border-blue-500 ring-2 ring-blue-500/20"
                    : "border-slate-200 hover:border-blue-400 hover:shadow-md"
                }`}
              >
                <span className="flex items-start justify-between gap-3">
                  <span className="text-base font-semibold text-slate-900">{opcion.titulo}</span>
                  <span className="shrink-0 rounded-md bg-slate-100 px-2 py-0.5 text-xs font-medium text-slate-600">
                    {opcion.etiqueta}
                  </span>
                </span>
                <span className="mt-2 block text-sm text-slate-500">{opcion.descripcion}</span>
              </button>
            );
          })}
        </div>

        <form
          onSubmit={manejarSubmit}
          noValidate
          className="mt-6 rounded-xl border border-slate-200 bg-white p-6 shadow-sm"
        >
          {login.errorServicio && (
            <Feedback
              mensaje={{ tipo: "error", texto: login.errorServicio }}
              onCerrar={login.cerrarErrorServicio}
            />
          )}

          {login.modo === null && (
            <p className="text-sm text-slate-500">
              Seleccioná un tipo de acceso para continuar.
            </p>
          )}

          {login.modo === "CONSULTOR" && (
            <div className="grid gap-5 sm:grid-cols-2">
              <div>
                <label htmlFor="usuario" className={LABEL}>
                  Nombre de usuario
                </label>
                <input
                  ref={usuarioRef}
                  id="usuario"
                  name="usuario"
                  type="text"
                  autoComplete="username"
                  autoCapitalize="characters"
                  spellCheck={false}
                  maxLength={LIMITES.usuario}
                  value={login.consultor.usuario}
                  onChange={(e) => login.cambiarUsuario(e.target.value)}
                  className={INPUT}
                />
                <p className="mt-1 text-xs text-slate-500">
                  Máx. {LIMITES.usuario} caracteres.
                </p>
              </div>
              <div>
                <label htmlFor="password" className={LABEL}>
                  Contraseña
                </label>
                <input
                  id="password"
                  name="password"
                  type="password"
                  autoComplete="current-password"
                  maxLength={LIMITES.password}
                  value={login.consultor.password}
                  onChange={(e) => login.cambiarPassword(e.target.value)}
                  className={INPUT}
                />
                <p className="mt-1 text-xs text-slate-500">Máx. {LIMITES.password} caracteres.</p>
              </div>
            </div>
          )}

          {login.modo === "CANDIDATO" && (
            <div className="grid gap-5 sm:grid-cols-3">
              <div>
                <label htmlFor="tipoDocumento" className={LABEL}>
                  Tipo de documento
                </label>
                <select
                  ref={tipoRef}
                  id="tipoDocumento"
                  name="tipoDocumento"
                  value={login.candidato.tipoDocumento}
                  onChange={(e) => login.cambiarTipoDocumento(e.target.value)}
                  className={INPUT}
                >
                  {TIPOS_DOCUMENTO.map((tipo) => (
                    <option key={tipo} value={tipo}>
                      {tipo}
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label htmlFor="numeroDocumento" className={LABEL}>
                  Número de documento
                </label>
                <input
                  id="numeroDocumento"
                  name="numeroDocumento"
                  type="text"
                  inputMode="text"
                  autoComplete="off"
                  maxLength={LIMITES.numeroDocumento}
                  value={login.candidato.numeroDocumento}
                  onChange={(e) => login.cambiarNumeroDocumento(e.target.value)}
                  className={INPUT}
                />
              </div>
              <div>
                <label htmlFor="clave" className={LABEL}>
                  Clave
                </label>
                <input
                  id="clave"
                  name="clave"
                  type="password"
                  autoComplete="off"
                  maxLength={LIMITES.clave}
                  value={login.candidato.clave}
                  onChange={(e) => login.cambiarClave(e.target.value)}
                  className={INPUT}
                />
                <p className="mt-1 text-xs text-slate-500">{LIMITES.clave} caracteres.</p>
              </div>
            </div>
          )}

          <div className="mt-6 flex items-center justify-between gap-3 border-t border-slate-100 pt-4">
            <Button variant="secondary" onClick={login.salir} disabled={login.enviando}>
              Salir
            </Button>
            <Button type="submit" disabled={login.modo === null || login.enviando}>
              {login.enviando ? "Ingresando…" : "Ingresar"}
            </Button>
          </div>
        </form>
      </main>

      {/* 5.A.1 / 3.A.2.2: mensaje exacto del CU001 */}
      <AvisoDialog
        abierto={login.errorCredenciales !== null}
        titulo="No se pudo ingresar"
        mensaje={login.errorCredenciales ?? ""}
        onAceptar={aceptarError}
      />
    </div>
  );
}