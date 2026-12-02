package uniandes.dpoo.clubdeportivo.modelo.torneos;

public class PosicionTorneo implements Comparable<PosicionTorneo> {

	private InscripcionTorneo inscripcion;
	private int ganados;
	private int empatados;
	private int perdidos;
	private long diferencia;

	PosicionTorneo(InscripcionTorneo inscripcion) {
		this.inscripcion = inscripcion;
	}

	void sumarResultado(int aFavor, int enContra) {
		diferencia += (long) aFavor - enContra;
		if (aFavor > enContra) ganados++;
		else if (aFavor == enContra) empatados++;
		else perdidos++;
	}

	public InscripcionTorneo getInscripcion() {
		return inscripcion;
	}

	public int getGanados() {
		return ganados;
	}

	public int getEmpatados() {
		return empatados;
	}

	public int getPerdidos() {
		return perdidos;
	}

	public long getDiferencia() {
		return diferencia;
	}

	public int getPuntos() {
		return 3 * ganados + empatados;
	}

	@Override
	public int compareTo(PosicionTorneo otra) {
		int porPuntos = Integer.compare(otra.getPuntos(), getPuntos());
		if (porPuntos != 0) return porPuntos;
		return Long.compare(otra.diferencia, diferencia);
	}

	@Override
	public String toString() {
		return inscripcion.getNombre() + " - " + getPuntos() + " puntos (" + ganados + " G, "
				+ empatados + " E, " + perdidos + " P, diferencia " + diferencia + ")";
	}
}
