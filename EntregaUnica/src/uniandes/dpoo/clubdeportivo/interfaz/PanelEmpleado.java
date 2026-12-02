package uniandes.dpoo.clubdeportivo.interfaz;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.academias.Instalacion;
import uniandes.dpoo.clubdeportivo.modelo.academias.PartidoPractica;
import uniandes.dpoo.clubdeportivo.modelo.administracion.Sugerencia;
import uniandes.dpoo.clubdeportivo.modelo.administracion.Turno;
import uniandes.dpoo.clubdeportivo.modelo.entrenamiento.EstadoAsistencia;
import uniandes.dpoo.clubdeportivo.modelo.entrenamiento.SesionEntrenamiento;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Equipo;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Empleado;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Entrenador;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Socio;

final class PanelEmpleado extends PanelAcciones {

	static final List<String> DIAS = Arrays.asList("LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO");

	private final Club club;
	private final Empleado empleado;

	PanelEmpleado(Club club, Empleado empleado) {
		this.club = club;
		this.empleado = empleado;
		accion("Revisar jugadores habilitados", this::habilitados);
		accion("Consultar entrenamientos", this::consultar);
		accion("Mis turnos y cambio de turno", this::solicitud);
		accion("Enviar sugerencia", this::sugerencia);
		if (empleado instanceof Entrenador) {
			accion("Programar entrenamiento", this::programar);
			accion("Registrar asistencia y evaluación", this::asistencia);
			accion("Finalizar partido de práctica", this::finalizarPractica);
		}
	}

	private void habilitados() {
		Equipo equipo = elegir("Equipo", club.getEquipos());
		StringBuilder texto = new StringBuilder(equipo.getNombre()).append("\nHabilitados: ")
				.append(equipo.contarJugadoresHabilitados()).append('/').append(equipo.getDeporte().getMinimoJugadoresHabilitados())
				.append(club.equipoCumpleMinimo(equipo) ? " · cumple\n" : " · no cumple\n");
		club.jugadoresNoHabilitados(equipo).forEach(j -> texto.append(j.getJugador().getNombre()).append(": suspendido\n"));
		mostrar(texto.toString());
	}

	private String sesion(SesionEntrenamiento sesion) {
		return sesion.getFecha() + " " + sesion.getHoraInicio() + ":00 · " + sesion.getInstalacion().getNombreCancha()
				+ " · " + sesion.getEntrenadorACargo().getLogin();
	}

	private void consultar() {
		SesionEntrenamiento sesion = elegir("Sesión", club.getSesionesEntrenamiento(), this::sesion);
		StringBuilder texto = new StringBuilder(sesion(sesion)).append('\n');
		sesion.getAsistencias().forEach(a -> texto.append(a.getSocio().getNombre()).append(" · ").append(a.getEstado())
				.append(a.getNota() == null ? "" : " · nota " + a.getNota()).append('\n'));
		mostrar(texto.toString());
	}

	private void programar() {
		Equipo equipo = elegir("Equipo", club.getEquipos());
		List<Instalacion> instalaciones = club.getInstalaciones().stream()
				.filter(i -> i.getDeporte().equalsIgnoreCase(equipo.getDeporte().getNombre())).collect(Collectors.toList());
		Instalacion instalacion = elegir("Instalación", instalaciones, Instalacion::getNombreCancha);
		String[] datos = formulario("Programar entrenamiento", "Fecha (AAAA-MM-DD)", "Hora de inicio (0–23)");
		SesionEntrenamiento sesion = club.programarEntrenamiento(equipo, (Entrenador) empleado, instalacion,
				fecha(datos[0]).toString(), entero(datos[1], 0, 23));
		verificar(sesion != null, "Sesión programada. Registra la asistencia desde este panel.",
				"Revisa la nómina, la instalación y el horario.");
	}

	private void asistencia() {
		List<SesionEntrenamiento> sesiones = club.getSesionesEntrenamiento().stream()
				.filter(s -> s.getEntrenadorACargo() == empleado).collect(Collectors.toList());
		SesionEntrenamiento sesion = elegir("Sesión propia", sesiones, this::sesion);
		Socio socio = elegir("Convocado", sesion.getJugadoresConvocados());
		EstadoAsistencia estado = elegir("Asistencia", Arrays.asList(EstadoAsistencia.values()));
		Integer nota = null;
		String comentario = "";
		if (estado != EstadoAsistencia.FALTO && confirmar("¿Registrar evaluación?")) {
			String[] datos = formulario("Evaluación", "Nota (1–5)", "Comentario");
			nota = entero(datos[0], 1, 5);
			comentario = datos[1];
		}
		verificar(club.registrarAsistencia(sesion, socio, estado), "Asistencia registrada.", "No se pudo registrar la asistencia.");
		if (nota != null) verificar(sesion.registrarEvaluacion(socio, nota, comentario),
				"Asistencia y evaluación registradas.", "La evaluación no es válida.");
	}

	private void solicitud() {
		List<Turno> turnos = club.getAdministracion().getTurnos().stream()
				.filter(t -> t.getIdentificacionEmpleado().equals(empleado.getLogin())).collect(Collectors.toList());
		Turno actual = elegir("Turno propio", turnos);
		mostrar(actual.toString());
		if (!confirmar("¿Solicitar un cambio?")) return;
		String dia = elegir("Día nuevo", DIAS);
		String[] horas = formulario("Horario nuevo", "Inicio (HH:MM)", "Fin (HH:MM)");
		Turno propuesto = new Turno(empleado.getLogin(), actual.getTipoEmpleado(), dia,
				LocalTime.parse(horas[0]), LocalTime.parse(horas[1]));
		verificar(club.getAdministracion().solicitarCambioTurno(LocalDate.now(), actual, propuesto) != null,
				"Solicitud enviada.", "La solicitud no es válida o genera un cruce.");
	}

	private void sugerencia() {
		String tipo = elegir("Destino", Arrays.asList("TIENDA", "CAFETERIA"));
		String[] datos = formulario("Sugerencia", "Nombre", "Descripción");
		verificar(club.getAdministracion().agregarSugerencia(new Sugerencia(requerido(datos[0]), requerido(datos[1]),
				tipo, empleado.getLogin())), "Sugerencia enviada.", "La sugerencia no es válida.");
	}

	private void finalizarPractica() {
		List<PartidoPractica> pendientes = club.getPartidosPractica().stream().filter(p -> p.getResultadoFinal() == null || "Pendiente".equalsIgnoreCase(p.getResultadoFinal()))
				.collect(Collectors.toList());
		PartidoPractica partido = elegir("Partido pendiente", pendientes, p -> p.getReservaAsociada().getFecha()
				+ " · " + p.getReservaAsociada().getNombreInstalacion());
		Socio ganador = elegir("Ganador", partido.getJugadoresConfirmados());
		List<Socio> restantes = partido.getJugadoresConfirmados().stream().filter(s -> s != ganador).collect(Collectors.toList());
		Socio perdedor = elegir("Perdedor", restantes);
		String marcador = requerido(formulario("Resultado", "Marcador")[0]);
		verificar(club.finalizarPartidoPractica(partido, marcador, ganador, perdedor),
				"Resultado guardado.", "No fue posible registrar el resultado.");
	}
}
