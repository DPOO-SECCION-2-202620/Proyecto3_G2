package uniandes.dpoo.clubdeportivo.pruebas;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;

import uniandes.dpoo.clubdeportivo.interfaz.AplicacionClub;
import uniandes.dpoo.clubdeportivo.modelo.administracion.Turno;
import uniandes.dpoo.clubdeportivo.modelo.ventas.ArticuloTienda;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.academias.Disciplina;
import uniandes.dpoo.clubdeportivo.modelo.academias.Instalacion;
import uniandes.dpoo.clubdeportivo.modelo.competencias.PartidoCompetencia;
import uniandes.dpoo.clubdeportivo.modelo.entrenamiento.EstadoAsistencia;
import uniandes.dpoo.clubdeportivo.modelo.entrenamiento.SesionEntrenamiento;
import uniandes.dpoo.clubdeportivo.modelo.torneos.Torneo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.TorneosClub;
import uniandes.dpoo.clubdeportivo.modelo.torneos.Vinculacion;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.UsuarioExterno;
import uniandes.dpoo.clubdeportivo.persistencia.PersistenciaClub;

public class DemoSwing {

	public static void main(String[] args) {
		boolean soloDatos = args.length == 2 && "--solo-datos".equals(args[0]);
		if (args.length != 0 && !soloDatos) {
			throw new IllegalArgumentException("Ejecuta la demo sin argumentos.");
		}
		Path destino = Paths.get(soloDatos ? args[1] : "datos/club-demo.json");
		new PersistenciaClub(destino).guardarClub(crear(LocalDate.now()));
		System.out.println("Datos de demostración: " + destino.toAbsolutePath());
		if (!soloDatos) AplicacionClub.main(new String[] { destino.toString() });
	}

	public static Club crear(LocalDate hoy) {
		DatosPrueba datos = new DatosPrueba();
		Club club = datos.club;
		prepararHistorias(datos, hoy);
		validar(club.asignarEntrenador(datos.futbolMayoresA, datos.entrenador));
		validar(club.asignarEntrenador(datos.futbolMayoresB, datos.carlos));
		validar(club.agregarDisciplina(new Disciplina("Futbol", 4)));
		Instalacion cancha = new Instalacion("Cancha principal", "Futbol");
		validar(club.agregarInstalacion(cancha));
		for (int semana = 3; semana >= 1; semana--) {
			SesionEntrenamiento sesion = club.programarEntrenamiento(datos.futbolMayoresA, datos.entrenador,
					cancha, hoy.minusWeeks(semana).toString(), 10);
			validar(sesion != null);
			for (int i = 0; i < sesion.getJugadoresConvocados().size(); i++) {
				EstadoAsistencia estado = i >= semana ? EstadoAsistencia.FALTO
						: i == 0 ? EstadoAsistencia.LLEGO_TARDE : EstadoAsistencia.ASISTIO;
				validar(club.registrarAsistencia(sesion, sesion.getJugadoresConvocados().get(i), estado));
			}
		}
		PartidoCompetencia empate = new PartidoCompetencia(LocalDate.of(2026, 11, 9), "Cancha principal",
				datos.participanteClub, datos.rivalRosario);
		datos.torneoDeLosCerros.programarPartido(empate);
		empate.registrarResultado(2, 2);
		datos.torneoDeLosCerros.procesarPartido(empate);
		PartidoCompetencia derrota = new PartidoCompetencia(LocalDate.of(2026, 11, 12), "Cancha principal",
				datos.rivalRosario, datos.participanteClub);
		datos.torneoDeLosCerros.programarPartido(derrota);
		derrota.registrarResultado(3, 1);
		datos.torneoDeLosCerros.procesarPartido(derrota);

		TorneosClub torneos = new TorneosClub(club);
		UsuarioExterno estudiante = new UsuarioExterno("DEMO-E", "estudiante", "demo123", "Estudiante demo", Vinculacion.ESTUDIANTE);
		UsuarioExterno externo = new UsuarioExterno("DEMO-X", "externo", "demo123", "Externo demo", Vinculacion.EXTERNO);
		torneos.registrarCuenta(estudiante);
		torneos.registrarCuenta(externo);
		Torneo abierto = new Torneo("Abierto de tenis", hoy.plusDays(14), "Tenis", "Intermedio", false, false,
				2, 30000, 0, hoy.minusDays(3), hoy.plusDays(12), hoy.minusDays(1));
		club.agregarTorneo(abierto);
		torneos.inscribirJugadores(abierto, estudiante, null, hoy);
		club.agregarTorneo(new Torneo("Copa de fútbol", hoy.plusDays(14), "Futbol", "Mayores", true, false,
				6, 0, 15, hoy.minusDays(3), hoy.plusDays(12), hoy.plusDays(3)));

		Torneo finalizado = new Torneo("Recreativo de tenis", hoy.minusDays(2), "Tenis", "Intermedio", false, false,
				6, 0, 15, hoy.minusDays(8), hoy.minusDays(3), hoy.minusDays(6));
		club.agregarTorneo(finalizado);
		LocalDate inscripcion = hoy.minusDays(4);
		validar(club.inscribirEnDisciplina(datos.socioPrueba, datos.tenis, "Intermedio"));
		torneos.inscribirJugadores(finalizado, datos.socioPrueba, null, inscripcion);
		torneos.inscribirJugadores(finalizado, externo, null, inscripcion);
		torneos.iniciar(finalizado);
		finalizado.registrarResultado(finalizado.getEncuentros().get(0), 2, 0);
		torneos.finalizar(finalizado);
		Torneo enCurso = new Torneo("Copa competitiva en curso", hoy.minusDays(1), "Tenis", "Intermedio",
				false, false, 4, 30000, 0, hoy.minusDays(7), hoy.minusDays(2), hoy.minusDays(5));
		club.agregarTorneo(enCurso);
		torneos.inscribirJugadores(enCurso, estudiante, null, hoy.minusDays(3));
		torneos.inscribirJugadores(enCurso, externo, null, hoy.minusDays(3));
		torneos.iniciar(enCurso);
		return club;
	}

	private static void prepararHistorias(DatosPrueba datos, LocalDate hoy) {
		datos.baloncestoMayores.getJugadores().get(0).setSuspendidoProximoPartido(true);
		datos.baloncestoMayores.getJugadores().get(1).setSuspendidoProximoPartido(true);

		ArticuloTienda conos = new ArticuloTienda("Conos demo", "Entrenamiento", 8000);
		datos.administracion.agregarArticulo(conos);
		validar(datos.administracion.reabastecerInventario(conos, datos.bodega, 6));

		Turno anterior = datos.administracion.getTurnos().stream()
				.filter(t -> "entrenador".equals(t.getIdentificacionEmpleado()) && "LUNES".equals(t.getDiaSemana())
						&& LocalTime.of(6, 0).equals(t.getHoraInicio()))
				.findFirst().orElseThrow(() -> new IllegalStateException("Falta el turno de cobertura de la demo."));
		Turno propuesto = new Turno("entrenador", Turno.ENTRENADOR, "LUNES", LocalTime.of(8, 0), LocalTime.of(14, 0));
		validar(datos.administracion.solicitarCambioTurno(hoy, anterior, propuesto) != null);
	}

	private static void validar(boolean valido) {
		if (!valido) throw new IllegalStateException("No se pudieron generar los datos de demostración.");
	}
}
