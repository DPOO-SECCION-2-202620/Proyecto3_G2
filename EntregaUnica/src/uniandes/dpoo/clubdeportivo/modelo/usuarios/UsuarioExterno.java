package uniandes.dpoo.clubdeportivo.modelo.usuarios;

import uniandes.dpoo.clubdeportivo.modelo.torneos.Vinculacion;

public class UsuarioExterno extends Usuario {

	private String identificacion;
	private String nombre;
	private Vinculacion vinculacion;

	public UsuarioExterno(String identificacion, String login, String password, String nombre,
			Vinculacion vinculacion) {
		super(login, password);
		if (identificacion == null || identificacion.trim().isEmpty() || nombre == null || nombre.trim().isEmpty()
				|| login == null || login.trim().isEmpty() || password == null || password.trim().isEmpty()
				|| (vinculacion != Vinculacion.ESTUDIANTE && vinculacion != Vinculacion.EXTERNO)) {
			throw new IllegalArgumentException("Revise los datos de la cuenta de participante.");
		}
		this.identificacion = identificacion.trim();
		this.nombre = nombre;
		this.vinculacion = vinculacion;
	}

	public String getIdentificacion() {
		return identificacion;
	}

	public String getNombre() {
		return nombre;
	}

	public Vinculacion getVinculacion() {
		return vinculacion;
	}

	@Override
	public String toString() {
		return nombre;
	}
}