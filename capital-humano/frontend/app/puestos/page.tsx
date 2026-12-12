import type { Metadata } from "next";
import RoleGuard from "@/app/components/RoleGuard";
import GestionPuestos from "@/app/components/GestionPuestos";

export const metadata: Metadata = {
  title: "Gestión de Puestos | Capital Humano",
};

export default function PuestosPage() {
  return (
    <RoleGuard allowedRoles={["CONSULTOR"]}>
      <GestionPuestos />
    </RoleGuard>
  );
}