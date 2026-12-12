import type { ReactNode } from "react";
import RoleGuard from "@/app/components/RoleGuard";
import AppShell from "@/app/components/shell/AppShell";

/** Pantallas del consultor: sidebar + cabecera. Cada página mantiene además su propio RoleGuard. */
export default function ConsultorLayout({ children }: { children: ReactNode }) {
  return (
    <RoleGuard allowedRoles={["CONSULTOR"]}>
      <AppShell>{children}</AppShell>
    </RoleGuard>
  );
}
