import type { Metadata } from "next";
import RoleGuard from "@/app/components/RoleGuard";
import AltaPuesto from "@/app/components/AltaPuesto";

export const metadata: Metadata = {
  title: "Alta de Puesto | Capital Humano",
};

export default function NuevoPuestoPage() {
  return (
    <RoleGuard allowedRoles={["CONSULTOR"]}>
      <AltaPuesto/>
    </RoleGuard>
  );
}