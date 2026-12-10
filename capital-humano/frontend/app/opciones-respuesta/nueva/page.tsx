import RoleGuard from "@/app/components/RoleGuard";
import type { Metadata } from "next";
import AltaOpcionRespuesta from "@/app/components/AltaOpcionRespuesta";

export const metadata: Metadata = {
    title: "Alta de Opción de Respuesta | Capital Humano",
};

export default function NuevaOpcionRespuestaPage() {
    return (
        <RoleGuard allowedRoles={["CONSULTOR"]}>
            <AltaOpcionRespuesta />
        </RoleGuard>
    );
}
