import RoleGuard from "@/app/components/RoleGuard";
import type { Metadata } from "next";
import AltaCompetencia from "@/app/components/AltaCompetencia";

export const metadata: Metadata = {
    title: "Alta de Competencia | Capital Humano",
};

export default function NuevaCompetenciaPage() {
    return (
        <RoleGuard allowedRoles={["CONSULTOR"]}>
            <AltaCompetencia />
        </RoleGuard>
    );
}
