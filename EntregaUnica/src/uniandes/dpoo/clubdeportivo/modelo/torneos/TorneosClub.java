package uniandes.dpoo.clubdeportivo.modelo.torneos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.academias.InscripcionDisciplina;
import uniandes.dpoo.clubdeportivo.modelo.administracion.Turno;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Entrenador;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Administrador;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.UsuarioExterno;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Equipo;
import uniandes.dpoo.clubdeportivo.modelo.equipos.JugadorEquipo;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Empleado;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Socio;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Usuario;

public class TorneosClub {

	private Club club;

	public TorneosClub(Club club) {
		this.club = club;
	}

	public void inscribirEquipo(Torneo torneo, Equipo equipo, Entrenador entrenador) {
		inscribirEquipo(torneo, equipo, entrenador, LocalDate.now());
	}

	public void inscribirEquipo(Torneo torneo, Equipo equipo, Entrenador entrenador, LocalDate dia) {
		if (entrenador == null || !club.getUsuarios().contains(entrenador)) {
			throw new IllegalArgumentException("Solo un entrenador registrado puede inscribir equipos.");
		}
		if (!club.dirigeEquipo(entrenador, equipo)) {
			throw new IllegalArgumentException("Solo el entrenador asignado puede inscribir al equipo.");
		}
		revisarTorneo(torneo);
		if (torneo.esPorEquipos() == false || club.getEquipos().contains(equipo) == false
				|| coincideCategoria(torneo, equipo) == false || club.equipoCumpleMinimo(equipo) == false) {
			throw new IllegalArgumentException("El equipo no cumple el deporte, la categoria o la nomina minima.");
		}
		List<String> integrantes = new ArrayList<String>();
		for (JugadorEquipo jugador : equipo.getJugadores()) {
			integrantes.add(clave(jugador.getJugador()));
		}
		double puntos = promedioEquipo(torneo, equipo);
		int equiposPorDelante = 0;
		for (Equipo otro : club.getEquipos()) {
			if (coincideCategoria(torneo, otro) && club.equipoCumpleMinimo(otro) && promedioEquipo(torneo, otro) > puntos) {
				equiposPorDelante++;
			}
		}
		boolean preferencial = equiposPorDelante < torneo.getCuposPreferenciales();
		torneo.inscribir(equipo.getNombre(), integrantes, preferencial, false, dia);
	}

	private boolean coincideCategoria(Torneo torneo, Equipo equipo) {
		return equipo.getDeporte().getNombre().equalsIgnoreCase(torneo.getActividad())
				&& equipo.getCategoria().getNombre().equalsIgnoreCase(torneo.getCategoria());
	}

	private double promedioEquipo(Torneo torneo, Equipo equipo) {
		double suma = 0;
		for (JugadorEquipo jugador : equipo.getJugadores()) {
			int ranking = 1000;
			for (InscripcionDisciplina inscripcion : club.getInscripcionesDisciplina()) {
				if (inscripcion.getSocio() == jugador.getJugador()
						&& inscripcion.getDisciplina().getNombre().equalsIgnoreCase(torneo.getActividad())) {
					ranking = inscripcion.getPuntajeRanking();
					break;
				}
			}
			suma += ranking;
		}
		return suma / equipo.getJugadores().size();
	}

	public void inscribirJugadores(Torneo torneo, Usuario jugador, Usuario pareja) {
		inscribirJugadores(torneo, jugador, pareja, LocalDate.now());
	}

	public void inscribirJugadores(Torneo torneo, Usuario jugador, Usuario pareja, LocalDate dia) {
		revisarTorneo(torneo);
		if (torneo.esPorEquipos() || torneo.esDobles() != (pareja != null)) {
			throw new IllegalArgumentException("Seleccione la cantidad de jugadores que pide la modalidad.");
		}
		int puntaje = revisarJugador(torneo, jugador);
		boolean empleado = jugador instanceof Empleado;
		List<String> integrantes = new ArrayList<String>();
		integrantes.add(clave(jugador));
		String nombre = nombreJugador(jugador);
		if (pareja != null) {
			if (empleado != (pareja instanceof Empleado)) {
				throw new IllegalArgumentException("Inscriba una pareja de socios o una pareja de empleados.");
			}
			puntaje = Math.min(puntaje, revisarJugador(torneo, pareja));
			integrantes.add(clave(pareja));
			nombre += " / " + nombreJugador(pareja);
		}

		int jugadoresPorDelante = 0;
		for (InscripcionDisciplina inscripcion : club.getInscripcionesDisciplina()) {
			if (inscripcion.getSocio() != jugador && inscripcion.getSocio() != pareja
					&& coincideNivel(torneo, inscripcion) && inscripcion.getPuntajeRanking() > puntaje) {
				jugadoresPorDelante++;
			}
		}
		// En dobles hacen falta dos rivales para formar una pareja mejor ubicada.
		int cuposPorDelante = pareja == null ? jugadoresPorDelante : jugadoresPorDelante / 2;
		boolean preferencial = jugador instanceof Socio && (pareja == null || pareja instanceof Socio) && cuposPorDelante < torneo.getCuposPreferenciales();
		torneo.inscribir(nombre, integrantes, preferencial, empleado, dia);
	}

	private int revisarJugador(Torneo torneo, Usuario jugador) {
		if (club.getUsuarios().contains(jugador) == false) {
			throw new IllegalArgumentException("Seleccione un jugador registrado.");
		}
		if (jugador instanceof UsuarioExterno) return 1000;
		if (jugador instanceof Empleado) {
			revisarTurno(torneo, jugador.getLogin());
			return 0;
		}
		for (InscripcionDisciplina inscripcion : club.getInscripcionesDisciplina()) {
			if (inscripcion.getSocio() == jugador && coincideNivel(torneo, inscripcion)) {
				return inscripcion.getPuntajeRanking();
			}
		}
		throw new IllegalArgumentException("El socio debe estar inscrito en la disciplina y nivel del torneo.");
	}

	private boolean coincideNivel(Torneo torneo, InscripcionDisciplina inscripcion) {
		return inscripcion.getDisciplina().getNombre().equalsIgnoreCase(torneo.getActividad())
				&& inscripcion.getNivel().equalsIgnoreCase(torneo.getCategoria());
	}

	public void registrarCuenta(UsuarioExterno externo) {
		if (externo == null) throw new IllegalArgumentException("Faltan los datos de la cuenta.");
		for (Usuario usuario : club.getUsuarios()) {
			if (usuario.getLogin().equals(externo.getLogin())
					|| (usuario instanceof UsuarioExterno && ((UsuarioExterno) usuario).getIdentificacion()
							.equals(externo.getIdentificacion()))
					|| (usuario instanceof Socio && ((Socio) usuario).getIdentificacion()
							.equals(externo.getIdentificacion()))) {
				throw new IllegalArgumentException("Ya existe una cuenta con ese login o documento.");
			}
		}
		club.agregarUsuario(externo);
	}

	public void inscribirExternos(Torneo torneo, String nombre, List<String> documentos) {
		revisarTorneo(torneo);
		if (documentos == null) throw new IllegalArgumentException("Faltan los documentos.");
		if (torneo.getAperturaInscripciones() != null) {
			throw new IllegalArgumentException("Cada participante externo debe usar su propia cuenta.");
		}
		if (torneo.esPorEquipos() && documentos.size() < minimoJugadores(torneo.getActividad())) {
			throw new IllegalArgumentException("El equipo externo no cumple la nomina minima.");
		}
		List<String> integrantes = new ArrayList<String>();
		for (String documento : documentos) {
			if (documento == null || documento.trim().isEmpty()) {
				throw new IllegalArgumentException("Falta el documento del participante.");
			}
			for (Usuario usuario : club.getUsuarios()) {
				if (usuario instanceof Socio && ((Socio) usuario).getIdentificacion().equals(documento.trim())) {
					throw new IllegalArgumentException("El participante ya esta registrado como socio.");
				}
			}
			integrantes.add("externo:" + documento.trim());
		}
		torneo.inscribir(nombre, integrantes, false, false, LocalDate.now());
	}

	private int minimoJugadores(String actividad) {
		for (Equipo equipo : club.getEquipos()) {
			if (equipo.getDeporte().getNombre().equalsIgnoreCase(actividad)) {
				return equipo.getDeporte().getMinimoJugadoresHabilitados();
			}
		}
		if ("Futbol".equalsIgnoreCase(actividad) || "Fútbol".equalsIgnoreCase(actividad)) return 7;
		if ("Baloncesto".equalsIgnoreCase(actividad)) return 5;
		if ("Voleibol".equalsIgnoreCase(actividad)) return 6;
		throw new IllegalArgumentException("El deporte de conjunto no esta registrado.");
	}

	public List<InscripcionTorneo> inscripcionesDe(Torneo torneo, Usuario usuario) {
		List<InscripcionTorneo> resultado = new ArrayList<InscripcionTorneo>();
		for (InscripcionTorneo inscripcion : torneo.getInscritos()) {
			if (inscripcion.getIntegrantes().contains(clave(usuario))) {
				resultado.add(inscripcion);
			} else if (usuario instanceof Entrenador && torneo.esPorEquipos()) {
				for (Equipo equipo : club.getEquipos()) {
					if (equipo.getNombre().equals(inscripcion.getNombre()) && club.dirigeEquipo((Entrenador) usuario, equipo)) {
						resultado.add(inscripcion);
						break;
					}
				}
			}
		}
		return resultado;
	}

	public void retirarInscripcion(Torneo torneo, InscripcionTorneo inscripcion, Usuario usuario) {
		retirarInscripcion(torneo, inscripcion, usuario, LocalDate.now());
	}

	public void retirarInscripcion(Torneo torneo, InscripcionTorneo inscripcion, Usuario usuario, LocalDate dia) {
		revisarTorneo(torneo);
		if (inscripcionesDe(torneo, usuario).contains(inscripcion) == false) {
			throw new IllegalArgumentException("Solo puede retirar su propia inscripcion.");
		}
		torneo.retirar(inscripcion, dia);
	}

	private void revisarTurno(Torneo torneo, String login) {
		String[] dias = { "LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO" };
		String dia = dias[torneo.getFecha().getDayOfWeek().getValue() - 1];
		for (Turno turno : club.getAdministracion().getTurnos()) {
			if (turno.getIdentificacionEmpleado().equals(login) && turno.getDiaSemana().equals(dia)) {
				throw new IllegalArgumentException(login + " tiene turno el dia del torneo.");
			}
		}
	}

	public void iniciar(Torneo torneo) {
		revisarTorneo(torneo);
		if (torneo.getEstado() == EstadoTorneo.INSCRIPCIONES) {
			// Puede que se haya agregado un turno despues de la inscripcion.
			for (InscripcionTorneo inscripcion : torneo.getInscritos()) {
				if (inscripcion.esEmpleado()) {
					for (String integrante : inscripcion.getIntegrantes()) {
						revisarTurno(torneo, integrante.substring("empleado:".length()));
					}
				}
			}
		}
		torneo.iniciar();
	}

	public void finalizar(Torneo torneo) {
		revisarTorneo(torneo);
		torneo.finalizar();
		if (torneo.getPorcentajeBono() > 0) {
			InscripcionTorneo ganadora = torneo.getPosiciones().get(0).getInscripcion();
			for (String integrante : ganadora.getIntegrantes()) {
				if (integrante.startsWith("socio:")) {
					String documento = integrante.substring("socio:".length());
					club.getAdministracion().agregarBono(documento, torneo.getPorcentajeBono());
				}
			}
		}
	}

	private void revisarTorneo(Torneo torneo) {
		if (club.getTorneos().contains(torneo) == false) {
			throw new IllegalArgumentException("El torneo no esta registrado.");
		}
	}

	public void registrarPagoPremio(Torneo torneo, Administrador responsable, LocalDate dia) {
		revisarTorneo(torneo);
		if (responsable == null || !club.getUsuarios().contains(responsable) || dia == null) {
			throw new IllegalArgumentException("El pago requiere un administrador registrado y una fecha.");
		}
		torneo.registrarPagoPremio(responsable.getLogin(), dia);
	}

	private String clave(Usuario usuario) {
		if (usuario instanceof UsuarioExterno) {
			UsuarioExterno externo = (UsuarioExterno) usuario;
			return externo.getVinculacion().name().toLowerCase(java.util.Locale.ROOT) + ":" + externo.getIdentificacion();
		}
		if (usuario instanceof Socio) return "socio:" + ((Socio) usuario).getIdentificacion();
		return "empleado:" + usuario.getLogin();
	}

	private String nombreJugador(Usuario usuario) {
		if (usuario instanceof UsuarioExterno) return ((UsuarioExterno) usuario).getNombre();
		if (usuario instanceof Socio) return ((Socio) usuario).getNombre();
		return usuario.getLogin();
	}
}
