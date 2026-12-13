import type { Metadata } from "next";
import RoleGuard from "@/app/components/RoleGuard";
import ProximamenteCU from "@/app/components/ProximamenteCU";

export const metadata: Metadata = {
    title: "Modificar Factor | Capital Humano",
};

export default async function EditarFactorPage({
                                                   params,
                                               }: {
    params: Promise<{ id: string }>;
}) {
    const { id } = await params;
    return (
        <RoleGuard allowedRoles={["CONSULTOR"]}>
            <ProximamenteCU
                codigo="CU019"
                titulo="Dar de Baja factor"
                detalle={`Factor #${id}`}
                volverHref="/factores"
            />
        </RoleGuard>
    );
}