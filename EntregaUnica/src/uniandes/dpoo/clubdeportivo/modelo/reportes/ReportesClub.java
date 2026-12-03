package uniandes.dpoo.clubdeportivo.modelo.reportes;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.administracion.ResumenVentas;
import uniandes.dpoo.clubdeportivo.modelo.competencias.Competencia;
import uniandes.dpoo.clubdeportivo.modelo.competencias.Participante;
import uniandes.dpoo.clubdeportivo.modelo.competencias.PartidoCompetencia;
import uniandes.dpoo.clubdeportivo.modelo.entrenamiento.Asistencia;
import uniandes.dpoo.clubdeportivo.modelo.entrenamiento.EstadoAsistencia;
import uniandes.dpoo.clubdeportivo.modelo.entrenamiento.SesionEntrenamiento;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Equipo;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Partido;
import uniandes.dpoo.clubdeportivo.modelo.torneos.EncuentroTorneo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.EstadoTorneo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.Torneo;

public class ReportesClub {

	public enum Origen { TODOS, PARTIDOS_DEL_CLUB, COMPETENCIAS_EXTERNAS, TORNEOS_INTERNOS }

	private static final Pattern MARCADOR = Pattern.compile("\\s*(\\d+)\\s*-\\s*(\\d+)\\s*");
	private final Club club;

	public ReportesClub(Club club) {
		this.club = club;
	}

	// Orden de la serie: victorias, derrotas y empates.
	public int[] resultados(Equipo equipo, int temporada, Origen origen) {
		int[] totales = new int[3];
		if (equipo == null) return totales;
		if (origen == Origen.TODOS || origen == Origen.PARTIDOS_DEL_CLUB) {
			for (Partido partido : club.getPartidos()) {
				if (partido.getFecha() != null && partido.getFecha().getYear() == temporada
						&& partido.getMarcador() != null) {
					Matcher marcador = MARCADOR.matcher(partido.getMarcador());
					if (!marcador.matches()) continue;
					try {
						acumular(totales, mismoEquipo(equipo, partido.getEquipoLocal()),
								mismoEquipo(equipo, partido.getEquipoVisitante()),
								Integer.parseInt(marcador.group(1)), Integer.parseInt(marcador.group(2)));
					} catch (NumberFormatException e) {
						// Un marcador anterior fuera de rango no cuenta como resultado.
					}
				}
			}
		}
		if (origen == Origen.TODOS || origen == Origen.COMPETENCIAS_EXTERNAS) {
			for (Competencia competencia : club.getCompetencias()) {
				if (competencia.getTemporada() != temporada) continue;
				for (PartidoCompetencia partido : competencia.getPartidos()) {
					if (partido.isJugado()) {
						acumular(totales, mismoEquipo(equipo, equipoDe(partido.getLocal())),
								mismoEquipo(equipo, equipoDe(partido.getVisitante())), partido.getMarcadorLocal(),
								partido.getMarcadorVisitante());
					}
				}
			}
		}
		if (origen == Origen.TODOS || origen == Origen.TORNEOS_INTERNOS) {
			for (Torneo torneo : club.getTorneos()) {
				if (!torneo.esPorEquipos() || torneo.getFecha().getYear() != temporada
						|| !torneo.getActividad().equalsIgnoreCase(equipo.getDeporte().getNombre())
						|| !torneo.getCategoria().equalsIgnoreCase(equipo.getCategoria().getNombre())) continue;
				for (EncuentroTorneo partido : torneo.getEncuentros()) {
					if (partido.estaJugado()) {
						acumular(totales, coincideNombre(torneo, partido.getLocal(), equipo),
								coincideNombre(torneo, partido.getVisitante(), equipo),
								partido.getMarcadorLocal(), partido.getMarcadorVisitante());
					}
				}
			}
		}
		return totales;
	}

	private boolean coincideNombre(Torneo torneo, int indice, Equipo equipo) {
		return equipo.getNombre().equalsIgnoreCase(torneo.getInscritos().get(indice).getNombre());
	}

	private Equipo equipoDe(Participante participante) {
		return participante == null ? null : participante.getEquipoClub();
	}

	private boolean mismoEquipo(Equipo equipo, Equipo otro) {
		return otro != null && equipo.getNombre().equalsIgnoreCase(otro.getNombre());
	}

	private void acumular(int[] totales, boolean local, boolean visitante, int marcadorLocal, int marcadorVisitante) {
		if (!local && !visitante) return;
		int diferencia = Integer.compare(marcadorLocal, marcadorVisitante);
		int resultado = local ? diferencia : -diferencia;
		if (resultado > 0) totales[0]++;
		else if (resultado < 0) totales[1]++;
		else totales[2]++;
	}

	public ResumenVentas ingresosCincoDias(LocalDate inicio) {
		if (inicio == null || inicio.isAfter(LocalDate.MAX.minusDays(4))) {
			throw new IllegalArgumentException("Indica una fecha que permita consultar cinco días.");
		}
		return club.getAdministracion().resumirVentas(inicio, inicio.plusDays(4), true);
	}

	public Map<LocalDate, Integer> asistenciaSemanal(Equipo equipo, LocalDate inicio, LocalDate fin) {
		validarRango(inicio, fin);
		Map<LocalDate, Integer> semanas = new TreeMap<LocalDate, Integer>();
		for (SesionEntrenamiento sesion : club.getSesionesEntrenamiento()) {
			if (equipo == null || sesion.getFecha() == null || !equipo.getNombre().equals(sesion.getNombreEquipo())) continue;
			LocalDate fecha;
			try {
				fecha = LocalDate.parse(sesion.getFecha());
			} catch (DateTimeParseException e) {
				continue;
			}
			if (fecha.isBefore(inicio) || fecha.isAfter(fin)) continue;
			LocalDate lunes = fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
			int asistentes = semanas.getOrDefault(lunes, 0);
			for (Asistencia asistencia : sesion.getAsistencias()) {
				if (asistencia.getEstado() == EstadoAsistencia.ASISTIO
						|| asistencia.getEstado() == EstadoAsistencia.LLEGO_TARDE) asistentes++;
			}
			semanas.put(lunes, asistentes);
		}
		return semanas;
	}

	// Se suman ocupados y libres por estado para comparar la demanda.
	public Map<EstadoTorneo, int[]> ocupacion(String disciplina, EstadoTorneo estado, LocalDate inicio, LocalDate fin) {
		validarRango(inicio, fin);
		Map<EstadoTorneo, int[]> datos = new TreeMap<EstadoTorneo, int[]>();
		for (Torneo torneo : club.getTorneos()) {
			if (disciplina != null && !disciplina.equalsIgnoreCase(torneo.getActividad())) continue;
			if (estado != null && estado != torneo.getEstado()) continue;
			if (torneo.getFecha().isBefore(inicio) || torneo.getFecha().isAfter(fin)) continue;
			int[] cupos = datos.computeIfAbsent(torneo.getEstado(), clave -> new int[2]);
			cupos[0] += torneo.getInscritos().size();
			cupos[1] += torneo.getCupos() - torneo.getInscritos().size();
		}
		return datos;
	}

	public String reporteDeportivo(Equipo equipo, int temporada, Origen origen) {
		int[] resultados = resultados(equipo, temporada, origen);
		return equipo.getNombre() + " · " + temporada + " · " + origen.toString().replace('_', ' ')
				+ "\nPartidos jugados: " + (resultados[0] + resultados[1] + resultados[2])
				+ "\nVictorias: " + resultados[0] + "\nDerrotas: " + resultados[1] + "\nEmpates: " + resultados[2];
	}

	private void validarRango(LocalDate inicio, LocalDate fin) {
		if (inicio == null || fin == null || fin.isBefore(inicio)) {
			throw new IllegalArgumentException("El fin debe ser igual o posterior al inicio.");
		}
	}
}
