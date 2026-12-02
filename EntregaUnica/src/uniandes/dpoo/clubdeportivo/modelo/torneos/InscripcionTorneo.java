package uniandes.dpoo.clubdeportivo.modelo.torneos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InscripcionTorneo {

	private String nombre;
	private List<String> integrantes;
	private boolean preferencial;
	private boolean empleado;
	private int tarifa;

	InscripcionTorneo(String nombre, List<String> integrantes, boolean preferencial, boolean empleado, int tarifa) {
		this.nombre = nombre;
		this.integrantes = new ArrayList<String>(integrantes);
		this.preferencial = preferencial;
		this.empleado = empleado;
		this.tarifa = tarifa;
	}

	public String getNombre() {
		return nombre;
	}

	public List<String> getIntegrantes() {
		return Collections.unmodifiableList(integrantes);
	}

	public boolean esPreferencial() {
		return preferencial;
	}

	public boolean esEmpleado() {
		return empleado;
	}

	public int getTarifa() {
		return tarifa;
	}

	@Override
	public String toString() {
		return nombre;
	}
}
