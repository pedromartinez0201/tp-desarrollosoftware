import RoleGuard from "@/app/components/RoleGuard";
import type { Metadata } from "next";
import GestionOpcionesRespuesta from "@/app/components/GestionOpcionesRespuesta";

export const metadata: Metadata = {
    title: "Gestión de Opciones de Respuestas | Capital Humano",
};

export default function OpcionesRespuestaPage() {
    return (
        <RoleGuard allowedRoles={["CONSULTOR"]}>
            <GestionOpcionesRespuesta />
        </RoleGuard>
    );
}
