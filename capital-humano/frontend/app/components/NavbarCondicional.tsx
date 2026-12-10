"use client";

import { usePathname } from "next/navigation";
import Navbar from "./Navbar";

/** Oculta la barra de navegación en la pantalla de acceso (/login). */
export default function NavbarCondicional() {
  const pathname = usePathname();
  if (pathname === "/login" || pathname.startsWith("/login/")) return null;
  return <Navbar />;
}