let contexto: AudioContext | null = null;

/**
 * Alerta sonora corta (CU001 5.A.2 y 3.A.2.3). Se genera con Web Audio, sin archivos que puedan faltar.
 * Debe llamarse a partir de una acción del usuario (el submit del formulario lo es).
 */
export function reproducirAlertaSonora(): void {
  if (typeof window === "undefined") return;
  try {
    const AudioCtx =
      window.AudioContext ??
      (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
    if (!AudioCtx) return;

    contexto ??= new AudioCtx();
    if (contexto.state === "suspended") void contexto.resume();

    const oscilador = contexto.createOscillator();
    const ganancia = contexto.createGain();
    const inicio = contexto.currentTime;

    oscilador.type = "sine";
    oscilador.frequency.value = 440;
    ganancia.gain.setValueAtTime(0.0001, inicio);
    ganancia.gain.exponentialRampToValueAtTime(0.2, inicio + 0.02);
    ganancia.gain.exponentialRampToValueAtTime(0.0001, inicio + 0.35);

    oscilador.connect(ganancia).connect(contexto.destination);
    oscilador.start(inicio);
    oscilador.stop(inicio + 0.4);
  } catch {
    // sin audio disponible: el aviso visual alcanza
  }
}