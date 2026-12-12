import type { NombreIcono } from "@/app/components/iconos";
import type { RolUsuario } from "@/app/types";

export type GrupoNav = "inicio" | "candidatos" | "configuracion" | "cuestionario";

export interface NavItem {
  href: string;
  /** Nombre que ve el usuario. */
  label: string;
  /** Número de CU: dato interno, no se muestra en la interfaz. */
  codigo?: string;
  description?: string;
  icono: NombreIcono;
  grupo: GrupoNav;
  roles?: RolUsuario[];
}

/** Grupos de la sidebar, en orden. Los grupos sin título se muestran sin encabezado. */
export const GRUPOS_NAV: { id: GrupoNav; titulo?: string }[] = [
  { id: "inicio" },
  { id: "candidatos", titulo: "Gestión de candidatos" },
  { id: "configuracion", titulo: "Configuración y bancos" },
  { id: "cuestionario" },
];

// Fuente única de verdad: la sidebar, las tarjetas del menú principal y el breadcrumb se generan
// a partir de este arreglo. Para sumar un caso de uso alcanza con agregar un objeto.

export const NAV_ITEMS: NavItem[] = [
  {
    href: "/",
    label: "Inicio",
    description: "Menú Principal del Sistema de C@pital Humano.",
    icono: "inicio",
    grupo: "inicio",
    roles: ["CONSULTOR"],
  },
  {
    href: "/candidatos/importar",
    label: "Importar Candidatos",
    codigo: "CU006",
    description: "Importar candidatos desde un archivo CSV del sistema de gestión de candidatos y CV.",
    icono: "importar",
    grupo: "candidatos",
    roles: ["CONSULTOR"],
  },
  {
    href: "/evaluaciones/nuevo",
    label: "Evaluar Candidatos",
    codigo: "CU025",
    description:
      "Evaluar candidatos en un puesto: genera los cuestionarios y las claves de ingreso.",
    icono: "evaluar",
    grupo: "candidatos",
    roles: ["CONSULTOR"],
  },
  {
    href: "/orden-merito",
    label: "Emitir Orden de Mérito",
    codigo: "CU028",
    description:
      "Consultar puestos evaluados y emitir el ranking de candidatos por orden de mérito.",
    icono: "ranking",
    grupo: "candidatos",
    roles: ["CONSULTOR"],
  },
  {
    href: "/puestos",
    label: "Puestos",
    codigo: "CU008",
    description: "Buscar, crear, modificar o eliminar puestos (o funciones) del sistema.",
    icono: "puesto",
    grupo: "configuracion",
    roles: ["CONSULTOR"],
  },
  {
    href: "/competencias/nueva",
    label: "Competencias",
    codigo: "CU013",
    description: "Registrar una nueva competencia con su código, nombre y descripción.",
    icono: "competencia",
    grupo: "configuracion",
    roles: ["CONSULTOR"],
  },
  {
    href: "/factores/nuevo",
    label: "Factores",
    codigo: "CU017",
    description: "Registrar un nuevo factor en una competencia, eligiendo su nro de orden.",
    icono: "factor",
    grupo: "configuracion",
    roles: ["CONSULTOR"],
  },
  {
    href: "/preguntas",
    label: "Gestionar Preguntas",
    codigo: "CU020",
    description: "Buscar, crear, modificar o eliminar preguntas del sistema.",
    icono: "pregunta",
    grupo: "configuracion",
    roles: ["CONSULTOR"],
  },
  {
    href: "/opciones-respuesta/nueva",
    label: "Opciones de Respuestas",
    codigo: "CU024",
    description: "Registrar una nueva opción de respuesta del sistema.",
    icono: "opciones",
    grupo: "configuracion",
    roles: ["CONSULTOR"],
  },
  {
    href: "/cuestionario",
    label: "Completar Cuestionario",
    codigo: "CU026",
    description: "El candidato responde, por bloques, el cuestionario que le fue asignado.",
    icono: "cuestionario",
    grupo: "cuestionario",
    roles: ["CANDIDATO"],
  },
];

/** Ítems que puede ver un rol (los ítems sin roles los ven todos). */
export function itemsParaRol(rol: RolUsuario | undefined): NavItem[] {
  return NAV_ITEMS.filter((item) => {
    if (!item.roles || item.roles.length === 0) return true;
    return rol ? item.roles.includes(rol) : false;
  });
}

/** Ítems de un rol agrupados para la sidebar, en el orden de GRUPOS_NAV; omite grupos vacíos. */
export function gruposParaRol(rol: RolUsuario | undefined) {
  const visibles = itemsParaRol(rol);
  return GRUPOS_NAV.map((grupo) => ({
    ...grupo,
    items: visibles.filter((item) => item.grupo === grupo.id),
  })).filter((grupo) => grupo.items.length > 0);
}

/** Primer segmento de la ruta de un ítem: "/puestos/nuevo" y "/puestos" pertenecen a la sección "/puestos". */
function raizSeccion(href: string): string {
  const segmento = href.split("/").filter(Boolean)[0];
  return segmento ? `/${segmento}` : "/";
}

/** Indica si la ruta actual pertenece a la sección del ítem. */
export function estaActivo(pathname: string, href: string): boolean {
  const raiz = raizSeccion(href);
  if (raiz === "/") return pathname === "/";
  return pathname === raiz || pathname.startsWith(`${raiz}/`);
}

/** Ítem de la sección actual (para el breadcrumb), o null en Inicio o en rutas sin ítem. */
export function seccionActual(pathname: string): NavItem | null {
  if (pathname === "/") return null;
  return NAV_ITEMS.find((item) => item.href !== "/" && estaActivo(pathname, item.href)) ?? null;
}

// Valor por defecto del consultor para el mini login
export const CONSULTOR_POR_DEFECTO = "Pedro Martínez";
