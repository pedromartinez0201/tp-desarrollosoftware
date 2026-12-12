/** Hasta dos iniciales del nombre, en mayúsculas ("Pedro Martínez" → "PM"). */
export function iniciales(nombre: string): string {
  return (
    nombre
      .trim()
      .split(/\s+/)
      .filter(Boolean)
      .map((parte) => parte[0])
      .slice(0, 2)
      .join("")
      .toUpperCase() || "?"
  );
}
