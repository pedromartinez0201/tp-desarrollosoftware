export interface CriteriosBusquedaPuesto {
  codigo: string;
  nombre: string;
  empresa: string;
}

export const CRITERIOS_PUESTO_VACIOS: CriteriosBusquedaPuesto = {
  codigo: "",
  nombre: "",
  empresa: "",
};

export interface PuestoDTO {
  id: number;
  codigo: string;
  nombre: string;
  descripcion?: string | null;
  empresa: string;
}

export interface CompetenciaPuestoItem {
  competenciaId: number;
  competenciaNombre: string;
  ponderacion: number | null;
}

export interface AltaPuestoDTO {
  codigo: string;
  nombre: string;
  descripcion: string;
  empresa: string;
  competencias: {
    competenciaId: number;
    ponderacion: number | null;
  }[];
}