import type { Metadata } from "next";
import RoleGuard from "@/app/components/RoleGuard";
import ProximamenteCU from "@/app/components/ProximamenteCU";

export const metadata: Metadata = {
    title: "Modificar Opción de Respuesta | Capital Humano",
};

// CU030 fuera del alcance de implementación: pantalla provisoria.
export default async function EditarOpcionRespuestaPage({
    params,
}: {
    params: Promise<{ id: string }>;
}) {
    const { id } = await params;
    return (
        <RoleGuard allowedRoles={["CONSULTOR"]}>
            <ProximamenteCU
                codigo="CU030"
                titulo="Modificar opción de respuesta"
                detalle={`Opción de respuesta #${id}`}
                volverHref="/opciones-respuesta"
            />
        </RoleGuard>
    );
}
