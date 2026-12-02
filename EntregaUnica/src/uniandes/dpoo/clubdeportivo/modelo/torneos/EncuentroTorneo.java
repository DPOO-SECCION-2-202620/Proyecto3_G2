package uniandes.dpoo.clubdeportivo.modelo.torneos;

public class EncuentroTorneo {

	private int local;
	private int visitante;
	private int marcadorLocal;
	private int marcadorVisitante;
	private boolean jugado;

	EncuentroTorneo(int local, int visitante) {
		this.local = local;
		this.visitante = visitante;
	}

	void registrarResultado(int golesLocal, int golesVisitante) {
		marcadorLocal = golesLocal;
		marcadorVisitante = golesVisitante;
		jugado = true;
	}

	public int getLocal() {
		return local;
	}

	public int getVisitante() {
		return visitante;
	}

	public int getMarcadorLocal() {
		return marcadorLocal;
	}

	public int getMarcadorVisitante() {
		return marcadorVisitante;
	}

	public boolean estaJugado() {
		return jugado;
	}
}
