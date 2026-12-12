import type { Metadata } from "next";
import RoleGuard from "@/app/components/RoleGuard";
import ProximamenteCU from "@/app/components/ProximamenteCU";

export const metadata: Metadata = {
    title: "Modificar Competencia | Capital Humano",
};

export default async function EditarCompetenciaPage({
                                                        params,
                                                    }: {
    params: Promise<{ id: string }>;
}) {
    const { id } = await params;
    return (
        <RoleGuard allowedRoles={["CONSULTOR"]}>
            <ProximamenteCU
                codigo="CU014"
                titulo="Modificar competencia"
                detalle={`Competencia #${id}`}
                volverHref="/competencias"
            />
        </RoleGuard>
    );
}