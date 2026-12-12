import type { Metadata } from "next";
import RoleGuard from "@/app/components/RoleGuard";
import ImportarCandidatos from "@/app/components/ImportarCandidatos";

export const metadata: Metadata = {
  title: "Importar Candidatos | C@pital Humano",
};

export default function ImportarCandidatosPage() {
  return (
    <RoleGuard allowedRoles={["CONSULTOR"]}>
      <ImportarCandidatos />
    </RoleGuard>
  );
}