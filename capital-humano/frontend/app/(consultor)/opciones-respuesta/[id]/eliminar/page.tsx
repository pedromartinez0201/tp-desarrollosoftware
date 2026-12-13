import type { Metadata } from "next";
import RoleGuard from "@/app/components/RoleGuard";
import ProximamenteCU from "@/app/components/ProximamenteCU";

export const metadata: Metadata = {
    title: "Eliminar Opción de Respuesta | Capital Humano",
};

// CU031 fuera del alcance de implementación: pantalla provisoria.
export default async function EliminarOpcionRespuestaPage({
    params,
}: {
    params: Promise<{ id: string }>;
}) {
    const { id } = await params;
    return (
        <RoleGuard allowedRoles={["CONSULTOR"]}>
            <ProximamenteCU
                codigo="CU031"
                titulo="Dar de baja opción de respuesta"
                detalle={`Opción de respuesta #${id}`}
                volverHref="/opciones-respuesta"
            />
        </RoleGuard>
    );
}
