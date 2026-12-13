"use client";

import { useRouter } from "next/navigation";
import { useGestionPuestos } from "../hooks/useGestionPuestos";
import Button from "./Button";
import ConfirmDeletePuestoDialog from "./ConfirmDeletePuestoDialog";
import Feedback from "./Feedback";
import ResultsTablePuestos from "./ResultsTablePuestos";
import SearchFiltersPuestos from "./SearchFiltersPuestos";

export default function GestionPuestos() {
  const router = useRouter();
  const g = useGestionPuestos();
  const enResultados = g.resultados !== null;

  return (
    <div className="min-h-screen bg-slate-50">
      <main className="mx-auto max-w-5xl px-4 py-8 sm:px-6">
        <div className="mb-6">
          <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
            Gestión de Puestos
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            Busque, cree, modifique o elimine los puestos o funciones del sistema.
          </p>
        </div>

        {g.mensaje && <Feedback mensaje={g.mensaje} onCerrar={g.cerrarMensaje} />}

        <section className="rounded-xl border border-slate-200 bg-white shadow-sm">
          <div className="border-b border-slate-100 px-6 py-4">
            <h2 className="text-center text-lg font-medium text-slate-900">
              {enResultados ? "Resultados de búsqueda" : "Búsqueda"}
            </h2>
          </div>

          <div className="px-6 py-8">
            {g.resultados === null ? (
              <SearchFiltersPuestos
                criterios={g.criterios}
                cargando={g.cargando}
                onCambio={g.cambiarCriterio}
                onBuscar={g.buscar}
              />
            ) : (
              <div className="space-y-6">
                <ResultsTablePuestos
                  puestos={g.resultados}
                  seleccionadaId={g.seleccionadaId}
                  onSeleccionar={g.seleccionar}
                />
                <div className="flex justify-center gap-3">
                  <Button
                    disabled={g.seleccionado === null}
                    // CU010 - Modificar Puesto
                    onClick={() =>
                      g.seleccionado &&
                      router.push(`/puestos/${g.seleccionado.id}/editar`)
                    }
                  >
                    Modificar
                  </Button>
                  <Button
                    variant="danger"
                    disabled={g.seleccionado === null}
                    onClick={g.solicitarBaja}
                  >
                    Eliminar
                  </Button>
                </div>
              </div>
            )}
          </div>

          <footer className="flex items-center justify-between gap-3 border-t border-slate-100 px-6 py-4">
            {enResultados ? (
              <Button variant="secondary" onClick={g.nuevaBusqueda}>
                Nueva búsqueda
              </Button>
            ) : (
              // CU009 - Dar de alta Puesto
              <Button onClick={() => router.push("/puestos/nuevo")}>
                Nuevo
              </Button>
            )}
            <Button onClick={() => router.push("/")}>Salir</Button>
          </footer>
        </section>
      </main>

      <ConfirmDeletePuestoDialog
        puesto={g.confirmandoBaja ? g.seleccionado : null}
        eliminando={g.eliminando}
        onConfirmar={g.confirmarBaja}
        onCancelar={g.cancelarBaja}
      />
    </div>
  );
}