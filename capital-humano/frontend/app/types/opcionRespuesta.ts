export interface ItemOpcionInput {
    tempId: string;
    orden: number;
    descripcion: string;
}

export interface CrearOpcionRespuestaPayload {
    nombre: string;
    descripcion: string;
    items: {
        orden: number;
        descripcion: string;
    }[];
}

export interface OpcionRespuestaResponse {
    id: number;
    nombre: string;
    descripcion: string;
    items: {
        id: number;
        orden: number;
        descripcion: string;
        ponderacion?: number | null;
    }[];
}
