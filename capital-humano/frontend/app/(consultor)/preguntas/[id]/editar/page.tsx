import RoleGuard from "@/app/components/RoleGuard";
import ModificarPregunta from "@/app/components/ModificarPregunta";

// En Next.js 15+ params es una Promise
export default async function ModificarPreguntaPage({
                                                      params,
                                                    }: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return (
      <RoleGuard allowedRoles={["CONSULTOR"]}>
        <ModificarPregunta id={Number(id)} />
      </RoleGuard>
  );
}