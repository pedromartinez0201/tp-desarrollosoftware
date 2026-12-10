import RoleGuard from "@/app/components/RoleGuard";
import type { Metadata } from "next";
import AltaFactor from "@/app/components/AltaFactor";

export const metadata: Metadata = {
    title: "Alta de Factor | Capital Humano",
};

export default function NuevoFactorPage() {
    return (
        <RoleGuard allowedRoles={["CONSULTOR"]}>
            <AltaFactor />
        </RoleGuard>
    );
}
