package uniandes.dpoo.clubdeportivo.interfaz;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.JPasswordField;
import javax.swing.JTextField;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Equipo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.EncuentroTorneo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.InscripcionTorneo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.Torneo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.TorneosClub;
import uniandes.dpoo.clubdeportivo.modelo.torneos.Vinculacion;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Administrador;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Entrenador;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Usuario;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.UsuarioExterno;

final class PanelTorneos extends PanelAcciones {

	private final Club club;
	private final Usuario usuario;
	private final TorneosClub torneos;

	PanelTorneos(Club club, Usuario usuario) {
		this.club = club;
		this.usuario = usuario;
		torneos = new TorneosClub(club);
		accion("Consultar torneo", () -> detalle(elegirTorneo()));
		if (usuario instanceof Administrador) {
			accion("Crear torneo", this::crear);
			accion("Crear cuenta de participante", this::crearCuenta);
			accion("Retirar inscripción", this::retirar);
			accion("Liberar cupos", () -> {
				Torneo torneo = elegirTorneo();
				torneo.liberarCuposPreferenciales();
				detalle(torneo);
			});
			accion("Iniciar torneo", () -> {
				Torneo torneo = elegirTorneo();
				torneos.iniciar(torneo);
				detalle(torneo);
			});
			accion("Registrar marcador", this::registrarMarcador);
			accion("Finalizar torneo", () -> {
				Torneo torneo = elegirTorneo();
				torneos.finalizar(torneo);
				detalle(torneo);
			});
			accion("Registrar pago", () -> {
				Torneo torneo = elegirTorneo();
				torneos.registrarPagoPremio(torneo, (Administrador) usuario, LocalDate.now());
				detalle(torneo);
			});
		} else {
			accion("Inscribirme", this::inscribir);
			accion("Retirar inscripción", this::retirar);
		}
	}

	private Torneo elegirTorneo() {
		return elegir("Torneo", club.getTorneos());
	}

	private void crear() {
		String modalidad = elegir("Modalidad", Arrays.asList("Equipos", "Individual", "Dobles"));
		boolean competitivo = elegir("Tipo", Arrays.asList("Recreativo", "Competitivo")).equals("Competitivo");
		String[] valores = formulario("Crear torneo", "Nombre", "Deporte o disciplina", "Categoría o nivel", "Cupos",
				competitivo ? "Tarifa (COP)" : "Bono (%)", "Día del torneo", "Apertura de inscripciones",
				"Cierre de inscripciones", "Último día preferencial");
		int premio = entero(valores[4], 1, competitivo ? Integer.MAX_VALUE : 100);
		Torneo torneo = new Torneo(valores[0], fecha(valores[5]), valores[1], valores[2], modalidad.equals("Equipos"),
				modalidad.equals("Dobles"), entero(valores[3], 2, Integer.MAX_VALUE), competitivo ? premio : 0,
				competitivo ? 0 : premio, fecha(valores[6]), fecha(valores[7]), fecha(valores[8]));
		club.agregarTorneo(torneo);
		detalle(torneo);
	}

	private void crearCuenta() {
		Vinculacion tipo = elegir("Vinculación", Arrays.asList(Vinculacion.ESTUDIANTE, Vinculacion.EXTERNO));
		JTextField documento = new JTextField(17);
		JTextField nombre = new JTextField(17);
		JTextField login = new JTextField(17);
		JPasswordField clave = new JPasswordField(17);
		pedir("Crear cuenta", new String[] { "Documento", "Nombre", "Usuario", "Clave inicial" }, documento, nombre, login, clave);
		torneos.registrarCuenta(new UsuarioExterno(documento.getText(), login.getText().trim(),
				new String(clave.getPassword()), nombre.getText().trim(), tipo));
		mostrar("Cuenta registrada.");
	}

	private void inscribir() {
		Torneo torneo = elegirTorneo();
		if (torneo.esPorEquipos()) {
			if (!(usuario instanceof Entrenador)) throw new IllegalArgumentException("La nómina la inscribe su entrenador.");
			Entrenador entrenador = (Entrenador) usuario;
			List<Equipo> equipos = club.getEquipos().stream().filter(e -> club.dirigeEquipo(entrenador, e))
					.collect(Collectors.toList());
			torneos.inscribirEquipo(torneo, elegir("Equipo asignado", equipos), entrenador);
		} else {
			Usuario pareja = null;
			if (torneo.esDobles()) {
				JTextField login = new JTextField(17);
				JPasswordField clave = new JPasswordField(17);
				pedir("Confirmación de la pareja", new String[] { "Usuario", "Clave" }, login, clave);
				pareja = club.autenticar(login.getText().trim(), new String(clave.getPassword()));
				if (pareja == null || pareja == usuario) throw new IllegalArgumentException("La pareja debe confirmar su cuenta.");
			}
			torneos.inscribirJugadores(torneo, usuario, pareja);
		}
		detalle(torneo);
	}

	private void retirar() {
		Torneo torneo = elegirTorneo();
		List<InscripcionTorneo> inscripciones;
		if (usuario instanceof Administrador) inscripciones = torneo.getInscritos();
		else inscripciones = torneos.inscripcionesDe(torneo, usuario);
		InscripcionTorneo inscripcion = elegir("Inscripción", inscripciones);
		if (!confirmar("¿Retirar " + inscripcion.getNombre() + "?")) return;
		if (usuario instanceof Administrador) torneo.retirar(inscripcion);
		else torneos.retirarInscripcion(torneo, inscripcion, usuario);
		detalle(torneo);
	}

	private void registrarMarcador() {
		Torneo torneo = elegirTorneo();
		List<EncuentroTorneo> pendientes = torneo.getEncuentros().stream().filter(e -> !e.estaJugado())
				.collect(Collectors.toList());
		EncuentroTorneo partido = elegir("Encuentro", pendientes, e -> texto(torneo, e));
		String[] valores = formulario("Registrar marcador", "Local", "Visitante");
		torneo.registrarResultado(partido, entero(valores[0], 0, Integer.MAX_VALUE), entero(valores[1], 0, Integer.MAX_VALUE));
		detalle(torneo);
	}

	private String texto(Torneo torneo, EncuentroTorneo encuentro) {
		String local = torneo.getInscritos().get(encuentro.getLocal()).getNombre();
		String visitante = torneo.getInscritos().get(encuentro.getVisitante()).getNombre();
		return encuentro.estaJugado()
				? local + " " + encuentro.getMarcadorLocal() + " - " + encuentro.getMarcadorVisitante() + " " + visitante
				: local + " vs. " + visitante + " (pendiente)";
	}

	private void detalle(Torneo torneo) {
		StringBuilder salida = new StringBuilder(torneo.toString());
		salida.append("\nInscripciones: ").append(torneo.getInscritos().size()).append('/').append(torneo.getCupos());
		salida.append("\nPremio en efectivo: $").append(torneo.getPremioEfectivo());
		if (torneo.getResponsablePago() != null) salida.append("\nPago registrado por ").append(torneo.getResponsablePago());
		salida.append("\n\nPosiciones\n");
		torneo.getPosiciones().forEach(p -> salida.append(p).append('\n'));
		salida.append("\nEncuentros\n");
		torneo.getEncuentros().forEach(e -> salida.append(texto(torneo, e)).append('\n'));
		salida.append("\nHistorial\n");
		torneo.getHistorial().forEach(e -> salida.append(e).append('\n'));
		mostrar(salida.toString());
	}
}
