"use client";

import { useEffect, useRef, useState, type FormEvent, type ReactNode } from "react";
import { useLogin } from "../hooks/useLogin";
import { LIMITES, TIPOS_DOCUMENTO, type AuthResponse, type ModoAcceso } from "../types/auth";
import AvisoDialog from "./AvisoDialog";
import Feedback from "./Feedback";

const INPUT =
  "block w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 text-sm text-slate-900 placeholder:text-slate-400 transition focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-500/20";
const LABEL = "mb-1.5 block text-sm font-semibold text-slate-800";

/* ---------- Iconos (SVG inline, sin dependencias) ---------- */
function Icono({ children, className = "h-4 w-4" }: { children: ReactNode; className?: string }) {
  return (
    <svg
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth={1.8}
      strokeLinecap="round"
      strokeLinejoin="round"
      className={className}
      aria-hidden="true"
    >
      {children}
    </svg>
  );
}

const IconoMaletin = () => (
  <Icono>
    <rect x="3" y="7" width="18" height="13" rx="2" />
    <path d="M9 7V5a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2v2M3 13h18" />
  </Icono>
);
const IconoDocumento = () => (
  <Icono>
    <path d="M14 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8z" />
    <path d="M14 3v5h5M9 13h6M9 17h6" />
  </Icono>
);
const IconoCandado = () => (
  <Icono className="h-[18px] w-[18px]">
    <rect x="4" y="11" width="16" height="10" rx="2" />
    <path d="M8 11V7a4 4 0 0 1 8 0v4" />
  </Icono>
);
const IconoOjo = ({ tachado }: { tachado: boolean }) => (
  <Icono className="h-[18px] w-[18px]">
    <path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12z" />
    <circle cx="12" cy="12" r="3" />
    {tachado && <path d="M4 4l16 16" />}
  </Icono>
);

/* ---------- Campo de contraseña con mostrar/ocultar ---------- */
interface CampoSecretoProps {
  id: string;
  label: string;
  value: string;
  maxLength: number;
  autoComplete: string;
  onChange: (valor: string) => void;
  ayuda?: string;
}

function CampoSecreto({ id, label, value, maxLength, autoComplete, onChange, ayuda }: CampoSecretoProps) {
  const [visible, setVisible] = useState(false);
  return (
    <div>
      <label htmlFor={id} className={LABEL}>
        {label}
      </label>
      <div className="relative">
        <input
          id={id}
          name={id}
          type={visible ? "text" : "password"}
          autoComplete={autoComplete}
          maxLength={maxLength}
          value={value}
          onChange={(e) => onChange(e.target.value)}
          className={`${INPUT} pr-11`}
        />
        <button
          type="button"
          onClick={() => setVisible((v) => !v)}
          aria-label={visible ? "Ocultar" : "Mostrar"}
          aria-pressed={visible}
          className="absolute inset-y-0 right-0 flex w-11 items-center justify-center rounded-r-lg text-slate-400 transition hover:text-slate-600 focus:outline-none focus-visible:text-indigo-600"
        >
          <IconoOjo tachado={visible} />
        </button>
      </div>
      {ayuda && <p className="mt-1 text-xs text-slate-500">{ayuda}</p>}
    </div>
  );
}

/* ---------- Pestañas ---------- */
const TABS: { modo: ModoAcceso; titulo: string; icono: ReactNode; descripcion: string }[] = [
  {
    modo: "CONSULTOR",
    titulo: "Consultor",
    icono: <IconoMaletin />,
    descripcion: "Ingresá con tus credenciales corporativas para evaluar candidatos y gestionar preguntas.",
  },
  {
    modo: "CANDIDATO",
    titulo: "Candidato",
    icono: <IconoDocumento />,
    descripcion:
      "Ingresá con tu documento y la clave que te entregó la consultora para completar tu cuestionario.",
  },
];

interface LoginAccesoProps {
  onAutenticado: (auth: AuthResponse, clave: string | null) => void;
}

export default function LoginAcceso({ onAutenticado }: LoginAccesoProps) {
  const login = useLogin({ onAutenticado });
  const usuarioRef = useRef<HTMLInputElement>(null);
  const tipoRef = useRef<HTMLSelectElement>(null);

  // La pantalla siempre muestra un tipo de acceso activo (Consultor por defecto).
  // "Salir" deja el hook en null y esto vuelve a Consultor con los campos en blanco.
  useEffect(() => {
    if (login.modo === null) login.cambiarModo("CONSULTOR");
  }, [login]);

  const modo: ModoAcceso = login.modo ?? "CONSULTOR";
  const tabActiva = TABS.find((t) => t.modo === modo) ?? TABS[0];

  // Al cambiar de tipo de acceso, el foco va al primer campo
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
      (modo === "CONSULTOR" ? usuarioRef.current : tipoRef.current)?.focus();
    });
  }

  return (
    <div className="flex flex-1 items-center justify-center bg-slate-50 px-4 py-10">
      <main className="w-full max-w-md">
        {/* Marca */}
        <header className="text-center">
          {/* eslint-disable-next-line @next/next/no-img-element */}
          <img
            src="/logo-con-circuito.svg"
            alt="C@pital Humano"
            width={72}
            height={72}
            className="mx-auto h-[72px] w-[72px] rounded-2xl shadow-lg shadow-slate-900/10"
          />
          <h1 className="mt-5 text-2xl font-bold tracking-tight text-slate-900">C@pital Humano</h1>
          <p className="mt-1.5 text-sm text-slate-600">
            Evaluación de candidatos • Plataforma de gestión de talento
          </p>
        </header>

        {/* Tarjeta */}
        <form
          onSubmit={manejarSubmit}
          noValidate
          className="mt-8 rounded-2xl border border-slate-200 bg-white p-6 shadow-xl shadow-slate-900/5 sm:p-7"
        >
          <div
            role="tablist"
            aria-label="Tipo de acceso"
            className="grid grid-cols-2 gap-1 rounded-xl bg-slate-100 p-1"
          >
            {TABS.map((tab) => {
              const activa = modo === tab.modo;
              return (
                <button
                  key={tab.modo}
                  type="button"
                  role="tab"
                  id={`tab-${tab.modo}`}
                  aria-selected={activa}
                  aria-controls="panel-acceso"
                  disabled={login.enviando}
                  onClick={() => login.cambiarModo(tab.modo)}
                  className={`flex items-center justify-center gap-2 rounded-lg px-3 py-2.5 text-sm font-semibold transition focus:outline-none focus-visible:ring-2 focus-visible:ring-indigo-500 ${
                    activa
                      ? "bg-white text-slate-900 shadow-sm"
                      : "text-slate-500 hover:text-slate-800"
                  }`}
                >
                  {tab.icono}
                  {tab.titulo}
                </button>
              );
            })}
          </div>

          <div id="panel-acceso" role="tabpanel" aria-labelledby={`tab-${modo}`}>
            <p className="mx-auto mt-5 max-w-xs text-center text-xs leading-relaxed text-slate-500">
              {tabActiva.descripcion}
            </p>

            {login.errorServicio && (
              <div className="mt-4">
                <Feedback
                  mensaje={{ tipo: "error", texto: login.errorServicio }}
                  onCerrar={login.cerrarErrorServicio}
                />
              </div>
            )}

            {modo === "CONSULTOR" && (
              <div className="mt-5 space-y-5">
                <div>
                  <label htmlFor="usuario" className={LABEL}>
                    Usuario
                  </label>
                  <input
                    ref={usuarioRef}
                    id="usuario"
                    name="usuario"
                    type="text"
                    placeholder="Ej: TMORLIO"
                    autoComplete="username"
                    autoCapitalize="characters"
                    spellCheck={false}
                    maxLength={LIMITES.usuario}
                    value={login.consultor.usuario}
                    onChange={(e) => login.cambiarUsuario(e.target.value)}
                    className={INPUT}
                  />
                </div>
                <CampoSecreto
                  id="password"
                  label="Contraseña"
                  autoComplete="current-password"
                  maxLength={LIMITES.password}
                  value={login.consultor.password}
                  onChange={login.cambiarPassword}
                />
              </div>
            )}

            {modo === "CANDIDATO" && (
              <div className="mt-5 space-y-5">
                <div className="grid gap-5 sm:grid-cols-[8rem_1fr]">
                  <div>
                    <label htmlFor="tipoDocumento" className={LABEL}>
                      Tipo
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
                      placeholder="Ej: 30123456"
                      maxLength={LIMITES.numeroDocumento}
                      value={login.candidato.numeroDocumento}
                      onChange={(e) => login.cambiarNumeroDocumento(e.target.value)}
                      className={INPUT}
                    />
                  </div>
                </div>
                <CampoSecreto
                  id="clave"
                  label="Clave"
                  autoComplete="off"
                  maxLength={LIMITES.clave}
                  value={login.candidato.clave}
                  onChange={login.cambiarClave}
                  ayuda={`${LIMITES.clave} caracteres.`}
                />
              </div>
            )}
          </div>

          <button
            type="submit"
            disabled={login.enviando}
            className="mt-6 flex w-full items-center justify-center gap-2 rounded-lg bg-slate-900 px-4 py-3 text-sm font-semibold text-white shadow-sm transition hover:bg-slate-800 focus:outline-none focus-visible:ring-2 focus-visible:ring-indigo-500 focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-60"
          >
            <IconoCandado />
            {login.enviando ? "Ingresando…" : "Ingresar"}
          </button>

          <div className="mt-5 flex flex-col items-center gap-2 text-xs text-slate-500">
            <p>
              ¿Problemas para ingresar?{" "}
              <a
                href="mailto:soporte@capitalhumano.com"
                className="font-medium text-indigo-600 hover:text-indigo-700 hover:underline"
              >
                Contactar a soporte
              </a>
            </p>
            <button
              type="button"
              onClick={login.salir}
              disabled={login.enviando}
              className="rounded font-medium text-slate-500 underline-offset-2 hover:text-slate-800 hover:underline focus:outline-none focus-visible:ring-2 focus-visible:ring-indigo-500"
            >
              Salir
            </button>
          </div>
        </form>
      </main>

      {/* 5.A.1 / 3.A.2.2: mensaje exacto del CU001 */}
      <AvisoDialog
        abierto={login.errorCredenciales !== null}
        titulo="No se pudo ingresar"
        variante="error"
        resaltar="No se pudo ingresar"
        mensaje={login.errorCredenciales ?? ""}
        onAceptar={aceptarError}
      />
    </div>
  );
}