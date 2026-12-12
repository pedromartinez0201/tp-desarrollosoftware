import type { Metadata } from "next";
import RoleGuard from "@/app/components/RoleGuard";
import ProximamenteCU from "@/app/components/ProximamenteCU";

export const metadata: Metadata = {
    title: "Eliminar Competencia | Capital Humano",
};

export default async function EliminarCompetenciaPage({
                                                          params,
                                                      }: {
    params: Promise<{ id: string }>;
}) {
    const { id } = await params;
    return (
        <RoleGuard allowedRoles={["CONSULTOR"]}>
            <ProximamenteCU
                codigo="CU015"
                titulo="Dar de baja competencia"
                detalle={`Competencia #${id}`}
                volverHref="/competencias"
            />
        </RoleGuard>
    );
}