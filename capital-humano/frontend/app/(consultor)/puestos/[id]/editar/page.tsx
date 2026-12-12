import type { Metadata } from "next";
import RoleGuard from "@/app/components/RoleGuard";
import ProximamenteCU from "@/app/components/ProximamenteCU";

export const metadata: Metadata = {
  title: "Modificar Puesto | Capital Humano",
};

export default async function EditarPuestoPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return (
    <RoleGuard allowedRoles={["CONSULTOR"]}>
      <ProximamenteCU
        codigo="CU010"
        titulo="Modificar puesto"
        detalle={`Puesto #${id}`}
        volverHref="/puestos"
      />
    </RoleGuard>
  );
}