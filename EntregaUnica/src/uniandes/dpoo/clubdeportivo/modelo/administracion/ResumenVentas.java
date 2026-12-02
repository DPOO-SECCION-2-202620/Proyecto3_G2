package uniandes.dpoo.clubdeportivo.modelo.administracion;

public class ResumenVentas {

	private final double tienda;
	private final double cafeteria;
	private final double mensualidades;

	public ResumenVentas(double tienda, double cafeteria, double mensualidades) {
		this.tienda = tienda;
		this.cafeteria = cafeteria;
		this.mensualidades = mensualidades;
	}

	public double getTienda() {
		return tienda;
	}

	public double getCafeteria() {
		return cafeteria;
	}

	public double getMensualidades() {
		return mensualidades;
	}
}
