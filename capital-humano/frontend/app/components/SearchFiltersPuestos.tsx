import type { CriteriosBusquedaPuesto } from "../types/puesto";
import Button from "./Button";

interface SearchFiltersPuestosProps {
  criterios: CriteriosBusquedaPuesto;
  cargando: boolean;
  onCambio: (campo: keyof CriteriosBusquedaPuesto, valor: string) => void;
  onBuscar: () => void;
}

export default function SearchFiltersPuestos({
  criterios,
  cargando,
  onCambio,
  onBuscar,
}: SearchFiltersPuestosProps) {
  return (
    <form
      onSubmit={(e) => {
        e.preventDefault();
        onBuscar();
      }}
      className="mx-auto max-w-md space-y-5"
    >
      <div>
        <label
          htmlFor="filtro-codigo"
          className="mb-1.5 block text-sm font-medium text-slate-700"
        >
          Código
        </label>
        <input
          id="filtro-codigo"
          type="text"
          maxLength={100}
          value={criterios.codigo}
          onChange={(e) => onCambio("codigo", e.target.value)}
          placeholder="Ej: P001"
          className="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 text-sm text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
        />
      </div>

      <div>
        <label
          htmlFor="filtro-nombre"
          className="mb-1.5 block text-sm font-medium text-slate-700"
        >
          Nombre de puesto
        </label>
        <input
          id="filtro-nombre"
          type="text"
          maxLength={30}
          value={criterios.nombre}
          onChange={(e) => onCambio("nombre", e.target.value)}
          placeholder="Ej: Desarrollador Java"
          className="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 text-sm text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
        />
      </div>

      <div>
        <label
          htmlFor="filtro-empresa"
          className="mb-1.5 block text-sm font-medium text-slate-700"
        >
          Empresa
        </label>
        <input
          id="filtro-empresa"
          type="text"
          maxLength={30}
          value={criterios.empresa}
          onChange={(e) => onCambio("empresa", e.target.value)}
          placeholder="Ej: Tech Solutions"
          className="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 text-sm text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
        />
      </div>

      <p className="text-xs leading-relaxed text-slate-500">
        Ingrese al menos un criterio. La búsqueda trae los puestos que contengan
        el texto indicado.
      </p>

      <div className="flex justify-center pt-1">
        <Button type="submit" disabled={cargando} className="min-w-36">
          {cargando ? "Buscando..." : "Buscar"}
        </Button>
      </div>
    </form>
  );
}