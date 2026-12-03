package uniandes.dpoo.clubdeportivo.interfaz;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.competencias.Competencia;
import uniandes.dpoo.clubdeportivo.modelo.competencias.CompetenciaLiga;
import uniandes.dpoo.clubdeportivo.modelo.competencias.Participante;
import uniandes.dpoo.clubdeportivo.modelo.competencias.PartidoCompetencia;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Equipo;
import uniandes.dpoo.clubdeportivo.modelo.equipos.EstadisticaBaloncesto;
import uniandes.dpoo.clubdeportivo.modelo.equipos.EstadisticaFutbol;
import uniandes.dpoo.clubdeportivo.modelo.equipos.EstadisticaPartido;
import uniandes.dpoo.clubdeportivo.modelo.equipos.EstadisticaVoleibol;
import uniandes.dpoo.clubdeportivo.modelo.equipos.JugadorEquipo;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Partido;

final class PanelCompetencias extends PanelAcciones {

	private final Club club;

	PanelCompetencias(Club club, boolean administrador) {
		this.club = club;
		if (administrador) {
			accion("Consultar competencia", this::consultar);
			accion("Crear liga", this::crearLiga);
			accion("Inscribir equipo del club", this::inscribirEquipo);
			accion("Inscribir rival", this::inscribirRival);
			accion("Programar partido oficial", this::programarOficial);
			accion("Registrar resultado oficial", this::resultadoOficial);
		} else {
			accion("Consultar partido del club", this::consultarPartido);
			accion("Programar partido del club", this::programarInterno);
			accion("Registrar marcador del club", this::marcadorInterno);
			accion("Registrar estadística individual", this::estadistica);
		}
	}

	private Competencia competencia() {
		return elegir("Competencia", club.getCompetencias());
	}

	private void consultar() {
		Competencia seleccion = competencia();
		StringBuilder texto = new StringBuilder(seleccion.toString());
		seleccion.getPartidos().forEach(p -> texto.append('\n').append(p));
		if (seleccion instanceof CompetenciaLiga) {
			texto.append("\n\nPosiciones\n");
			((CompetenciaLiga) seleccion).getTabla().getFilasOrdenadas().forEach(f -> texto
					.append(f.getParticipante().getNombre()).append(" · ").append(f.getPuntos()).append(" puntos\n"));
		}
		mostrar(texto.toString());
	}

	private void crearLiga() {
		Equipo referencia = elegir("Equipo de referencia para deporte y categoría", club.getEquipos());
		String[] datos = formulario("Crear liga", "Nombre", "Organizador", "Temporada", "Nómina mínima");
		Competencia liga = new CompetenciaLiga(requerido(datos[0]), requerido(datos[1]), entero(datos[2], 1, 9999),
				entero(datos[3], 1, 40), referencia.getDeporte(), referencia.getCategoria());
		if (club.getCompetencias().stream().anyMatch(c -> c.getNombre().equalsIgnoreCase(liga.getNombre())
				&& c.getTemporada() == liga.getTemporada())) throw new IllegalArgumentException("Esa liga ya existe.");
		club.getCompetencias().add(liga);
		mostrar("Liga creada.");
	}

	private void inscribirEquipo() {
		Competencia seleccion = competencia();
		Equipo equipo = elegir("Equipo", club.getEquipos());
		verificar(seleccion.inscribirEquipo(equipo, equipo.getJugadores()) != null,
				"Equipo inscrito.", "Revisa si ya está inscrito y si cumple deporte, categoría y nómina.");
	}

	private void inscribirRival() {
		Competencia seleccion = competencia();
		String[] datos = formulario("Rival", "Nombre", "Institución");
		seleccion.inscribirRival(requerido(datos[0]), requerido(datos[1]));
		mostrar("Rival inscrito.");
	}

	private void programarOficial() {
		Competencia seleccion = competencia();
		Participante local = elegir("Local", seleccion.getParticipantes());
		List<Participante> restantes = seleccion.getParticipantes().stream().filter(p -> p != local).collect(Collectors.toList());
		Participante visitante = elegir("Visitante", restantes);
		String[] datos = formulario("Partido oficial", "Fecha (AAAA-MM-DD)", "Escenario");
		PartidoCompetencia partido = new PartidoCompetencia(fecha(datos[0]), requerido(datos[1]), local, visitante);
		verificar(seleccion.programarPartido(partido) != null, "Partido programado.", "No se pudo programar.");
	}

	private void resultadoOficial() {
		Competencia seleccion = competencia();
		List<PartidoCompetencia> pendientes = seleccion.getPartidos().stream().filter(p -> !p.isJugado()).collect(Collectors.toList());
		PartidoCompetencia partido = elegir("Partido pendiente", pendientes);
		int[] marcador = marcador();
		verificar(seleccion.registrarResultado(partido, marcador[0], marcador[1]), "Resultado registrado.",
				"Revisa si el partido ya se jugó y si el deporte admite empate.");
	}

	private int[] marcador() {
		String[] datos = formulario("Marcador", "Local", "Visitante");
		return new int[] { entero(datos[0], 0, Integer.MAX_VALUE), entero(datos[1], 0, Integer.MAX_VALUE) };
	}

	private void consultarPartido() {
		Partido partido = elegir("Partido", club.getPartidos());
		StringBuilder texto = new StringBuilder(partido.toString());
		partido.getEstadisticas().forEach(e -> texto.append('\n').append(e.getResumen()));
		mostrar(texto.toString());
	}

	private void programarInterno() {
		Equipo local = elegir("Local", club.getEquipos());
		List<Equipo> restantes = club.getEquipos().stream().filter(e -> e != local).collect(Collectors.toList());
		Equipo visitante = elegir("Visitante", restantes);
		Partido partido = new Partido(fecha(formulario("Programar partido", "Fecha (AAAA-MM-DD)")[0]), local, visitante);
		if (!partido.puedeJugarse()) throw new IllegalArgumentException("Revisa deporte, categoría y nóminas habilitadas.");
		club.getPartidos().add(partido);
		mostrar("Partido programado.");
	}

	private void marcadorInterno() {
		List<Partido> pendientes = club.getPartidos().stream().filter(p -> p.getMarcador() == null || p.getMarcador().isEmpty())
				.collect(Collectors.toList());
		Partido partido = elegir("Partido pendiente", pendientes);
		int[] marcador = marcador();
		verificar(partido.registrarMarcador(marcador[0], marcador[1]), "Marcador registrado.",
				"Revisa el marcador y si ambos equipos tienen la nómina habilitada.");
	}

	private void estadistica() {
		Partido partido = elegir("Partido", club.getPartidos());
		List<JugadorEquipo> jugadores = new ArrayList<JugadorEquipo>(partido.getEquipoLocal().getJugadores());
		jugadores.addAll(partido.getEquipoVisitante().getJugadores());
		JugadorEquipo jugador = elegir("Jugador", jugadores, j -> j.getJugador().getNombre());
		String deporte = partido.getEquipoLocal().getDeporte().getNombre();
		EstadisticaPartido dato;
		if (deporte.equalsIgnoreCase("Futbol")) {
			String[] valores = formulario("Estadística", "Goles", "Asistencias", "Amarillas", "Rojas");
			dato = new EstadisticaFutbol(jugador, sinNegativos(valores[0]), sinNegativos(valores[1]),
					sinNegativos(valores[2]), sinNegativos(valores[3]));
		} else if (deporte.equalsIgnoreCase("Baloncesto")) {
			String[] valores = formulario("Estadística", "Puntos", "Rebotes");
			dato = new EstadisticaBaloncesto(jugador, sinNegativos(valores[0]), sinNegativos(valores[1]));
		} else {
			String[] valores = formulario("Estadística", "Aces", "Bloqueos");
			dato = new EstadisticaVoleibol(jugador, sinNegativos(valores[0]), sinNegativos(valores[1]));
		}
		int anteriores = partido.getEstadisticas().size();
		partido.registrarEstadistica(dato);
		verificar(partido.getEstadisticas().size() > anteriores, "Estadística registrada.", "No se pudo registrar la estadística.");
	}

	private int sinNegativos(String dato) {
		return entero(dato, 0, Integer.MAX_VALUE);
	}
}
