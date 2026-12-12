import RoleGuard from "@/app/components/RoleGuard";
import type { Metadata } from "next";
import GestionCompetencias from "@/app/components/GestionCompetencias";

export const metadata: Metadata = {
    title: "Gestión de Competencias | Capital Humano",
};

export default function CompetenciasPage() {
    return (
        <RoleGuard allowedRoles={["CONSULTOR"]}>
            <GestionCompetencias />
        </RoleGuard>
    );
}