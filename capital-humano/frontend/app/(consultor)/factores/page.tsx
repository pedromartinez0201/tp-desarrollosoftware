import type { Metadata } from "next";
import RoleGuard from "@/app/components/RoleGuard";
import GestionFactores from "@/app/components/GestionFactores";

export const metadata: Metadata = {
    title: "Gestión de Factores | Capital Humano",
};

export default function FactoresPage() {
    return (
        <RoleGuard allowedRoles={["CONSULTOR"]}>
            <GestionFactores />
        </RoleGuard>
    );
}