package uniandes.dpoo.clubdeportivo.interfaz;

import java.util.Arrays;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.academias.Disciplina;
import uniandes.dpoo.clubdeportivo.modelo.academias.Instalacion;
import uniandes.dpoo.clubdeportivo.modelo.academias.Reserva;
import uniandes.dpoo.clubdeportivo.modelo.academias.PartidoPractica;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Equipo;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Socio;

final class PanelSocio extends PanelAcciones {

	PanelSocio(Club club, Socio socio) {
		accion("Consultar equipos y cupos", () -> {
			StringBuilder texto = new StringBuilder();
			for (Equipo equipo : club.getEquipos()) {
				texto.append(equipo).append(" · ").append(equipo.getJugadores().size()).append('/')
						.append(equipo.getCupoMaximo()).append('\n');
			}
			mostrar(texto.length() == 0 ? "No hay equipos." : texto.toString());
		});
		accion("Inscribirme a un equipo", () -> {
			Equipo equipo = elegir("Equipo", club.getEquipos());
			String[] datos = formulario("Inscripción", "Posición", "Número de camiseta");
			verificar(club.inscribirJugador(equipo, socio, requerido(datos[0]), entero(datos[1], 1, 99)),
					"Inscripción registrada.", "Revisa categoría, cupo, dorsal y pertenencia a otro equipo.");
		});
		accion("Inscribirme a una disciplina", () -> {
			Disciplina disciplina = elegir("Disciplina", club.getDisciplinas(), Disciplina::getNombre);
			String nivel = elegir("Nivel", Arrays.asList("Principiante", "Intermedio", "Avanzado"));
			verificar(club.inscribirEnDisciplina(socio, disciplina, nivel), "Inscripción registrada.", "Ya existe una inscripción o los datos son inválidos.");
		});
		accion("Reservar instalación", () -> {
			Instalacion instalacion = elegir("Instalación", club.getInstalaciones(), Instalacion::getNombreCancha);
			String[] datos = formulario("Reserva", "Fecha (AAAA-MM-DD)", "Hora de inicio (0–23)", "Duración en horas", "Jugadores");
			Reserva reserva = new Reserva(fecha(datos[0]).toString(), entero(datos[1], 0, 23), entero(datos[2], 1, 24),
					entero(datos[3], 1, 4), instalacion, socio);
			verificar(club.reservarInstalacion(reserva), "Reserva registrada.", "Revisa modalidad, disponibilidad e inscripción en la disciplina.");
		});
		accion("Mis reservas", () -> {
			StringBuilder texto = new StringBuilder();
			for (Reserva reserva : socio.getMisReservas()) {
				texto.append(reserva.getFecha()).append(" · ").append(reserva.getHoraInicio()).append(":00 · ")
						.append(reserva.getDuracionHoras()).append(" h · ").append(reserva.getNombreInstalacion()).append('\n');
			}
			mostrar(texto.length() == 0 ? "No hay reservas." : texto.toString());
		});
		accion("Programar partido de práctica", () -> {
			Reserva reserva = elegir("Reserva", socio.getMisReservas(),
					r -> r.getFecha() + " " + r.getHoraInicio() + ":00 · " + r.getNombreInstalacion());
			java.util.List<Socio> opciones = new java.util.ArrayList<Socio>();
			for (uniandes.dpoo.clubdeportivo.modelo.usuarios.Usuario usuario : club.getUsuarios()) {
				if (usuario instanceof Socio && usuario != socio) opciones.add((Socio) usuario);
			}
			java.util.List<Socio> participantes = new java.util.ArrayList<Socio>();
			participantes.add(socio);
			while (participantes.size() < reserva.getCantidadJugadores()) {
				Socio elegido = elegir("Jugador", opciones);
				participantes.add(elegido);
				opciones.remove(elegido);
			}
			PartidoPractica partido = club.programarPartidoPractica(reserva, participantes);
			verificar(partido != null, "Partido programado.", "Revisa la reserva, la disciplina y los niveles.");
		});
	}
}
