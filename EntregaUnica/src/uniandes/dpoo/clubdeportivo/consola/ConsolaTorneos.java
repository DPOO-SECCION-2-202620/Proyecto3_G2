package uniandes.dpoo.clubdeportivo.consola;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Equipo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.EncuentroTorneo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.InscripcionTorneo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.PosicionTorneo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.Torneo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.TorneosClub;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Administrador;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Entrenador;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.UsuarioExterno;
import uniandes.dpoo.clubdeportivo.modelo.torneos.Vinculacion;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Usuario;

class ConsolaTorneos {

	private Club club;
	private TorneosClub torneos;
	private Scanner entrada;

	ConsolaTorneos(Club club, Scanner entrada) {
		this.club = club;
		this.torneos = new TorneosClub(club);
		this.entrada = entrada;
	}

	void administrar(Administrador administrador) {
		System.out.println("1. Crear torneo");
		System.out.println("2. Consultar historial");
		System.out.println("3. Crear cuenta de estudiante o externo");
		System.out.println("4. Retirar inscripcion");
		System.out.println("5. Liberar cupos preferenciales");
		System.out.println("6. Iniciar torneo");
		System.out.println("7. Registrar marcador");
		System.out.println("8. Finalizar torneo");
		System.out.println("9. Registrar pago de premio");
		System.out.println("0. Volver");
		int opcion = ConsolaUtil.leerEntero(entrada, "Opcion: ", 0, 9);
		if (opcion <= 0) return;
		try {
			if (opcion == 1) {
				crearTorneo();
				return;
			}
			if (opcion == 3) {
				registrarCuenta();
				return;
			}
			Torneo torneo = elegir("Torneos", club.getTorneos());
			if (torneo == null) return;
			if (opcion == 2) consultar(torneo);
			else if (opcion == 4) retirar(torneo, null);
			else if (opcion == 5) {
				torneo.liberarCuposPreferenciales();
				System.out.println("Cupos liberados.");
			} else if (opcion == 6) {
				torneos.iniciar(torneo);
				System.out.println("Torneo iniciado.");
			} else if (opcion == 7) registrarResultado(torneo);
			else if (opcion == 9) {
				torneos.registrarPagoPremio(torneo, administrador, LocalDate.now());
				System.out.println("Pago registrado.");
			}
			else {
				torneos.finalizar(torneo);
				System.out.println("Torneo finalizado.");
				consultar(torneo);
			}
		} catch (IllegalArgumentException e) {
			System.out.println(e.getMessage());
		}
	}

	boolean participar(Usuario usuario) {
		System.out.println("1. Consultar historial");
		System.out.println("2. Inscribirme");
		System.out.println("3. Retirar mi inscripcion");
		System.out.println("0. Volver");
		int opcion = ConsolaUtil.leerEntero(entrada, "Opcion: ", 0, 3);
		if (opcion <= 0) return false;
		Torneo torneo = elegir("Torneos", club.getTorneos());
		if (torneo == null) return true;
		try {
			if (opcion == 1) consultar(torneo);
			else if (opcion == 2) inscribirse(torneo, usuario);
			else retirar(torneo, usuario);
		} catch (IllegalArgumentException e) {
			System.out.println(e.getMessage());
		}
		return true;
	}

	private void crearTorneo() {
		String nombre = ConsolaUtil.leerTexto(entrada, "Nombre: ");
		String fechaTexto = ConsolaUtil.leerTexto(entrada, "Fecha (AAAA-MM-DD): ");
		if (fechaTexto == null) return;
		LocalDate fecha;
		try {
			fecha = LocalDate.parse(fechaTexto);
		} catch (DateTimeParseException e) {
			System.out.println("Fecha invalida.");
			return;
		}
		String actividad = ConsolaUtil.leerTexto(entrada, "Deporte o disciplina: ");
		String categoria = ConsolaUtil.leerTexto(entrada, "Categoria o nivel: ");
		System.out.println("1. Equipos  2. Individual  3. Dobles");
		int modalidad = ConsolaUtil.leerEntero(entrada, "Modalidad: ", 1, 3);
		int cupos = ConsolaUtil.leerEntero(entrada, "Cupos: ", 2, Integer.MAX_VALUE);
		System.out.println("1. Recreativo  2. Competitivo");
		int tipo = ConsolaUtil.leerEntero(entrada, "Tipo: ", 1, 2);
		if (tipo < 0 || modalidad < 0 || cupos < 0) return;
		int tarifa = 0;
		int bono = 0;
		if (tipo == 1) bono = ConsolaUtil.leerEntero(entrada, "Porcentaje del bono: ", 1, 100);
		else tarifa = ConsolaUtil.leerEntero(entrada, "Tarifa en pesos: ", 1, Integer.MAX_VALUE);
		if (tarifa < 0 || bono < 0) return;
		LocalDate apertura = leerFecha("Apertura de inscripciones (AAAA-MM-DD): ");
		LocalDate cierre = leerFecha("Cierre de inscripciones (AAAA-MM-DD): ");
		LocalDate limite = leerFecha("Ultimo dia preferencial (AAAA-MM-DD): ");
		if (apertura == null || cierre == null || limite == null) return;
		club.agregarTorneo(new Torneo(nombre, fecha, actividad, categoria, modalidad == 1, modalidad == 3,
				cupos, tarifa, bono, apertura, cierre, limite));
		System.out.println("Torneo creado.");
	}

	private void inscribirse(Torneo torneo, Usuario usuario) {
		if (torneo.esPorEquipos()) {
			if (!(usuario instanceof Entrenador)) {
				throw new IllegalArgumentException("La nomina del equipo la inscribe un entrenador.");
			}
			Equipo equipo = elegir("Equipos del club", club.getEquipos());
			if (equipo == null) return;
			torneos.inscribirEquipo(torneo, equipo, (Entrenador) usuario);
		} else {
			Usuario pareja = null;
			if (torneo.esDobles()) {
				String login = ConsolaUtil.leerTexto(entrada, "Login de la pareja: ");
				String clave = ConsolaUtil.leerTexto(entrada, "Clave de la pareja para confirmar: ");
				pareja = club.autenticar(login, clave);
				if (pareja == null || pareja == usuario) {
					throw new IllegalArgumentException("La pareja debe confirmar con una cuenta diferente.");
				}
			}
			torneos.inscribirJugadores(torneo, usuario, pareja);
		}
		System.out.println("Inscripcion registrada.");
	}

	private LocalDate leerFecha(String mensaje) {
		String texto = ConsolaUtil.leerTexto(entrada, mensaje);
		if (texto == null) return null;
		try {
			return LocalDate.parse(texto);
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException("Fecha invalida.");
		}
	}

	private void registrarCuenta() {
		String documento = ConsolaUtil.leerTexto(entrada, "Documento: ");
		String nombre = ConsolaUtil.leerTexto(entrada, "Nombre: ");
		String login = ConsolaUtil.leerTexto(entrada, "Login: ");
		String password = ConsolaUtil.leerTexto(entrada, "Clave inicial: ");
		int tipo = ConsolaUtil.leerEntero(entrada, "1. Estudiante  2. Externo: ", 1, 2);
		if (tipo < 0) return;
		Vinculacion vinculacion = tipo == 1 ? Vinculacion.ESTUDIANTE : Vinculacion.EXTERNO;
		torneos.registrarCuenta(new UsuarioExterno(documento, login, password, nombre, vinculacion));
		System.out.println("Cuenta registrada.");
	}

	private void retirar(Torneo torneo, Usuario usuario) {
		List<InscripcionTorneo> opciones = torneo.getInscritos();
		if (usuario != null) opciones = torneos.inscripcionesDe(torneo, usuario);
		InscripcionTorneo inscripcion = elegir("Inscripciones", opciones);
		if (inscripcion == null) return;
		if (usuario == null) torneo.retirar(inscripcion);
		else torneos.retirarInscripcion(torneo, inscripcion, usuario);
		System.out.println("Inscripcion retirada.");
	}

	private void registrarResultado(Torneo torneo) {
		List<EncuentroTorneo> pendientes = new ArrayList<EncuentroTorneo>();
		for (EncuentroTorneo encuentro : torneo.getEncuentros()) {
			if (encuentro.estaJugado() == false) pendientes.add(encuentro);
		}
		for (int i = 0; i < pendientes.size(); i++) {
			System.out.println((i + 1) + ". " + textoEncuentro(torneo, pendientes.get(i)));
		}
		int indice = ConsolaUtil.seleccionar(entrada, "Encuentros pendientes", pendientes.size());
		if (indice < 0) return;
		int local = ConsolaUtil.leerEntero(entrada, "Marcador local: ", 0, Integer.MAX_VALUE);
		int visitante = ConsolaUtil.leerEntero(entrada, "Marcador visitante: ", 0, Integer.MAX_VALUE);
		if (local < 0 || visitante < 0) return;
		torneo.registrarResultado(pendientes.get(indice), local, visitante);
		System.out.println("Resultado guardado.");
	}

	private void consultar(Torneo torneo) {
		System.out.println(torneo);
		System.out.println("Cupos ocupados: " + torneo.getInscritos().size() + "/" + torneo.getCupos());
		if (torneo.estanLiberadosLosPreferenciales()) System.out.println("Cupos preferenciales liberados.");
		else System.out.println("Cupos reservados al abrir: " + torneo.getCuposPreferenciales());
		System.out.println("Tarifa general: $" + torneo.getTarifa());
		System.out.println("Recaudado: $" + torneo.getTotalRecaudado());
		System.out.println("Premio en efectivo: $" + torneo.getPremioEfectivo());
		if (torneo.getResponsablePago() != null) {
			System.out.println("Pago: " + torneo.getFechaPago() + " por " + torneo.getResponsablePago());
		}
		for (String evento : torneo.getHistorial()) System.out.println(evento);
		System.out.println("Posiciones");
		for (PosicionTorneo posicion : torneo.getPosiciones()) System.out.println(posicion);
		System.out.println("Encuentros");
		for (EncuentroTorneo encuentro : torneo.getEncuentros()) {
			System.out.println(textoEncuentro(torneo, encuentro));
		}
	}

	private String textoEncuentro(Torneo torneo, EncuentroTorneo encuentro) {
		String local = torneo.getInscritos().get(encuentro.getLocal()).getNombre();
		String visitante = torneo.getInscritos().get(encuentro.getVisitante()).getNombre();
		if (encuentro.estaJugado() == false) return local + " vs " + visitante + " (pendiente)";
		return local + " " + encuentro.getMarcadorLocal() + " - " + encuentro.getMarcadorVisitante() + " " + visitante;
	}

	private <T> T elegir(String titulo, List<T> opciones) {
		for (int i = 0; i < opciones.size(); i++) {
			System.out.println((i + 1) + ". " + opciones.get(i));
		}
		int indice = ConsolaUtil.seleccionar(entrada, titulo, opciones.size());
		if (indice < 0) return null;
		return opciones.get(indice);
	}
}
