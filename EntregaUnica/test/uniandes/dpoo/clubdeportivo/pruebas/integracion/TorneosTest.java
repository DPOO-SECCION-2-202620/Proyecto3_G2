package uniandes.dpoo.clubdeportivo.pruebas.integracion;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.academias.Disciplina;
import uniandes.dpoo.clubdeportivo.modelo.administracion.Turno;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Categoria;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Deporte;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Equipo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.EstadoTorneo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.Torneo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.TorneosClub;
import uniandes.dpoo.clubdeportivo.modelo.torneos.Vinculacion;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Administrador;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Entrenador;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Socio;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.UsuarioExterno;
import uniandes.dpoo.clubdeportivo.modelo.ventas.ArticuloTienda;
import uniandes.dpoo.clubdeportivo.modelo.ventas.VentaTienda;
import uniandes.dpoo.clubdeportivo.persistencia.PersistenciaClub;

class TorneosTest {

	private static final LocalDate APERTURA = LocalDate.of(2026, 12, 1);
	private static final LocalDate LIMITE = APERTURA.plusDays(2);
	private static final LocalDate CIERRE = APERTURA.plusDays(4);
	private static final LocalDate FECHA = APERTURA.plusDays(5);

	private Club club;
	private TorneosClub torneos;
	private Disciplina tenis;
	private Socio ana;
	private Socio leo;
	private Entrenador entrenador;
	private Administrador administrador;

	@TempDir
	Path temporal;

	@BeforeEach
	void prepararDatos() {
		club = new Club();
		torneos = new TorneosClub(club);
		tenis = new Disciplina("Tenis", 4);
		club.agregarDisciplina(tenis);
		ana = agregarSocio("ana", tenis);
		leo = agregarSocio("leo", tenis);
		entrenador = new Entrenador("profe", "clave", "DES");
		administrador = new Administrador("admin", "clave");
		club.agregarUsuario(entrenador);
		club.agregarUsuario(administrador);
	}

	@Test
	void crearTorneoRecreativo() {
		Torneo torneo = crear(4, 0);
		assertEquals(EstadoTorneo.INSCRIPCIONES, torneo.getEstado());
		assertEquals(0, torneo.getTarifa());
		assertEquals(APERTURA, torneo.getAperturaInscripciones());
		assertThrows(IllegalArgumentException.class, () -> crear(0, 0));
		assertThrows(IllegalArgumentException.class, () -> new Torneo("Copa", FECHA, "Tenis", "Intermedio",
				false, false, 4, 0, 15, CIERRE, APERTURA, LIMITE));
	}

	@Test
	void crearTorneoCompetitivo() {
		Torneo torneo = crear(4, 5000);
		assertEquals(5000, torneo.getTarifa());
		assertThrows(IllegalArgumentException.class, () -> crear(4, -1));
		assertEquals(0.0, torneo.getPremioEfectivo());
	}

	@Test
	void inscribirEquipoEnTorneoDeConjunto() {
		Equipo equipo = crearEquipo("Halcones");
		Torneo torneo = crearLiga(4);
		Entrenador ajeno = new Entrenador("otro", "clave", "OTRO");
		club.agregarUsuario(ajeno);
		assertThrows(IllegalArgumentException.class, () -> torneos.inscribirEquipo(torneo, equipo, ajeno, APERTURA));
		torneos.inscribirEquipo(torneo, equipo, entrenador, APERTURA);
		assertEquals(1, torneo.getInscritos().size());
		assertEquals(2, torneo.getInscritos().get(0).getIntegrantes().size());
		assertEquals("Halcones", torneo.getInscritos().get(0).getNombre());
	}

	@Test
	void inscribirJugadorOParejaEnTorneoIndividual() {
		Torneo individual = crear(4, 0);
		torneos.inscribirJugadores(individual, ana, null, APERTURA);
		assertEquals(1, individual.getInscritos().size());
		Torneo dobles = new Torneo("Dobles", FECHA, "Tenis", "Intermedio", false, true, 4, 0, 15,
				APERTURA, CIERRE, LIMITE);
		club.agregarTorneo(dobles);
		assertThrows(IllegalArgumentException.class, () -> torneos.inscribirJugadores(dobles, ana, null, APERTURA));
		torneos.inscribirJugadores(dobles, ana, leo, APERTURA);
		assertThrows(IllegalArgumentException.class, () -> torneos.inscribirJugadores(dobles, leo, ana, APERTURA));
		assertEquals(1, dobles.getInscritos().size());
	}

	@Test
	void rechazarInscripcionSinCupos() {
		Torneo torneo = crear(2, 5000);
		inscribirSocios(torneo);
		Socio tercero = agregarSocio("lu", tenis);
		assertThrows(IllegalArgumentException.class, () -> torneos.inscribirJugadores(torneo, tercero, null, APERTURA));
		assertEquals(2, torneo.getInscritos().size());
		assertEquals(10000, torneo.getTotalRecaudado());
	}

	@Test
	void salirseAntesDeIniciarLiberaElCupo() {
		Torneo torneo = crear(2, 0);
		inscribirSocios(torneo);
		torneos.retirarInscripcion(torneo, torneo.getInscritos().get(0), ana, LIMITE);
		Socio tercero = agregarSocio("lu", tenis);
		torneos.inscribirJugadores(torneo, tercero, null, LIMITE);
		assertTrue(torneo.getHistorial().get(2).contains("Retiro"));
		assertEquals(Arrays.asList("socio:lu"), torneo.getInscritos().get(1).getIntegrantes());
	}

	@Test
	void rechazarSalirseDespuesDeIniciado() {
		Torneo torneo = crear(2, 0);
		inscribirSocios(torneo);
		assertThrows(IllegalArgumentException.class,
				() -> torneos.retirarInscripcion(torneo, torneo.getInscritos().get(0), ana, FECHA));
		torneos.iniciar(torneo);
		assertThrows(IllegalArgumentException.class,
				() -> torneos.retirarInscripcion(torneo, torneo.getInscritos().get(0), ana, FECHA));
		assertEquals(2, torneo.getInscritos().size());
		assertEquals(2, torneos.inscripcionesDe(torneo, ana).size() + torneos.inscripcionesDe(torneo, leo).size());
	}

	@Test
	void reservarVeintePorCientoDeCuposPreferenciales() {
		assertEquals(3, crear(11, 0).getCuposPreferenciales());
		Disciplina futbol = new Disciplina("Futbol", 4);
		club.agregarDisciplina(futbol);
		Equipo mejor = crearEquipo("Mejor");
		Equipo otro = crearEquipo("Otro");
		for (int i = 0; i < mejor.getJugadores().size(); i++) {
			Socio socio = mejor.getJugadores().get(i).getJugador();
			assertTrue(club.inscribirEnDisciplina(socio, futbol, "Intermedio"));
		}
		club.getInscripcionesDisciplina().get(2).setPuntajeRanking(1600);
		club.getInscripcionesDisciplina().get(3).setPuntajeRanking(600);
		Torneo torneo = crearLiga(2);
		torneos.inscribirEquipo(torneo, otro, entrenador, APERTURA);
		assertFalse(torneo.getInscritos().get(0).esPreferencial());
		torneos.inscribirEquipo(torneo, mejor, entrenador, APERTURA);
		assertTrue(torneo.getInscritos().get(1).esPreferencial());
	}

	@Test
	void liberarCuposPreferencialesNoUsados() {
		Torneo torneo = crear(2, 0);
		UsuarioExterno uno = registrarCuenta("est", Vinculacion.ESTUDIANTE);
		UsuarioExterno dos = registrarCuenta("ext", Vinculacion.EXTERNO);
		torneos.inscribirJugadores(torneo, uno, null, LIMITE);
		assertThrows(IllegalArgumentException.class, () -> torneos.inscribirJugadores(torneo, dos, null, LIMITE));
		assertThrows(IllegalArgumentException.class, () -> torneos.inscribirJugadores(torneo, dos, null, FECHA));
		torneos.inscribirJugadores(torneo, dos, null, LIMITE.plusDays(1));
		assertEquals(2, torneo.getInscritos().size());
	}

	@Test
	void rechazarEmpleadoDeTurnoElDiaDelTorneo() {
		Torneo torneo = crear(4, 0);
		assertTrue(club.getAdministracion().agregarTurno(new Turno("profe", Turno.ENTRENADOR, "DOMINGO",
				LocalTime.of(8, 0), LocalTime.of(10, 0))));
		assertThrows(IllegalArgumentException.class,
				() -> torneos.inscribirJugadores(torneo, entrenador, null, APERTURA));
		assertTrue(torneo.getInscritos().isEmpty());
	}

	@Test
	void empleadoNoPagaTorneoCompetitivoNiRecibePremio() {
		Torneo torneo = crear(4, 5000);
		torneos.inscribirJugadores(torneo, entrenador, null, APERTURA);
		torneos.inscribirJugadores(torneo, ana, null, APERTURA);
		assertEquals(0, torneo.getInscritos().get(0).getTarifa());
		jugarYCerrar(torneo);
		assertEquals(0.0, torneo.getPremioEfectivo());
		assertThrows(IllegalArgumentException.class, () -> torneos.registrarPagoPremio(torneo, administrador, FECHA));
	}

	@Test
	void inscribirEstudianteOExterno() {
		Torneo torneo = crear(4, 0);
		for (Vinculacion tipo : Arrays.asList(Vinculacion.ESTUDIANTE, Vinculacion.EXTERNO)) {
			UsuarioExterno cuenta = registrarCuenta(tipo.name(), tipo);
			assertSame(cuenta, club.autenticar(cuenta.getLogin(), "clave"));
			torneos.inscribirJugadores(torneo, cuenta, null, APERTURA);
		}
		assertTrue(torneo.getInscritos().get(0).getIntegrantes().get(0).startsWith("estudiante:"));
		assertTrue(torneo.getInscritos().get(1).getIntegrantes().get(0).startsWith("externo:"));
	}

	@Test
	void consultarEstadoEHistorialDelTorneo() {
		Torneo torneo = crear(2, 0);
		inscribirSocios(torneo);
		torneos.iniciar(torneo);
		PersistenciaClub archivo = new PersistenciaClub(temporal.resolve("club.json"));
		archivo.guardarClub(club);
		Club recargado = archivo.cargarClub();
		Torneo abierto = recargado.getTorneos().get(0);
		assertEquals(EstadoTorneo.EN_CURSO, abierto.getEstado());
		assertEquals(torneo.getHistorial(), abierto.getHistorial());
		assertEquals(LIMITE, abierto.getLimitePreferencial());
		abierto.registrarResultado(abierto.getEncuentros().get(0), 2, 0);
		new TorneosClub(recargado).finalizar(abierto);
		assertEquals(EstadoTorneo.FINALIZADO, abierto.getEstado());
		assertEquals(1, abierto.getPosiciones().get(0).getGanados());
	}

	@Test
	void ganadorRecreativoRecibeBono() {
		Torneo torneo = crear(2, 0);
		inscribirSocios(torneo);
		assertThrows(IllegalArgumentException.class, () -> torneos.finalizar(torneo));
		jugarYCerrar(torneo);
		assertEquals(Arrays.asList(15), club.getAdministracion().getBonos("ana"));
		assertThrows(IllegalArgumentException.class, () -> torneos.finalizar(torneo));
		assertEquals(1, club.getAdministracion().getBonos("ana").size());
	}

	@Test
	void usarBonoEnCompraFutura() {
		Torneo torneo = crear(2, 0);
		inscribirSocios(torneo);
		jugarYCerrar(torneo);
		ArticuloTienda articulo = new ArticuloTienda("Grips", "Tenis", 1000);
		club.getAdministracion().agregarArticulo(articulo);
		assertTrue(club.getAdministracion().reabastecerInventario(articulo, club.getAdministracion().getUbicacionTienda(), 3));
		VentaTienda venta = new VentaTienda(FECHA.plusDays(1), "ana", true);
		venta.agregarArticulo(articulo, 1);
		assertFalse(club.getAdministracion().registrarVentaTienda(venta, 1, 15));
		assertTrue(club.getAdministracion().registrarVentaTienda(venta, 0, 15));
		assertTrue(club.getAdministracion().getBonos("ana").isEmpty());
		VentaTienda segunda = new VentaTienda(FECHA.plusDays(2), "ana", true);
		segunda.agregarArticulo(articulo, 1);
		assertFalse(club.getAdministracion().registrarVentaTienda(segunda, 0, 15));
	}

	@Test
	void premioCompetitivoSegunRecaudo() {
		Torneo torneo = crear(2, 5000);
		inscribirSocios(torneo);
		assertThrows(IllegalArgumentException.class, () -> torneos.registrarPagoPremio(torneo, administrador, FECHA));
		jugarYCerrar(torneo);
		assertEquals(7000.0, torneo.getPremioEfectivo());
		torneos.registrarPagoPremio(torneo, administrador, FECHA);
		assertThrows(IllegalArgumentException.class, () -> torneos.registrarPagoPremio(torneo, administrador, FECHA));
		PersistenciaClub archivo = new PersistenciaClub(temporal.resolve("pago.json"));
		archivo.guardarClub(club);
		Torneo guardado = archivo.cargarClub().getTorneos().get(0);
		assertEquals("admin", guardado.getResponsablePago());
		assertEquals(FECHA, guardado.getFechaPago());
	}

	private Socio agregarSocio(String id, Disciplina disciplina) {
		Socio socio = new Socio(id, id, "clave", id, 24);
		club.agregarUsuario(socio);
		if (disciplina != null) assertTrue(club.inscribirEnDisciplina(socio, disciplina, "Intermedio"));
		return socio;
	}

	private UsuarioExterno registrarCuenta(String id, Vinculacion tipo) {
		UsuarioExterno cuenta = new UsuarioExterno(id, id, "clave", id, tipo);
		torneos.registrarCuenta(cuenta);
		return cuenta;
	}

	private Torneo crear(int cupos, int tarifa) {
		Torneo torneo = new Torneo("Copa", FECHA, "Tenis", "Intermedio", false, false, cupos, tarifa,
				tarifa == 0 ? 15 : 0, APERTURA, CIERRE, LIMITE);
		club.agregarTorneo(torneo);
		return torneo;
	}

	private Torneo crearLiga(int cupos) {
		Torneo torneo = new Torneo("Liga", FECHA, "Futbol", "Mayores", true, false, cupos, 0, 15,
				APERTURA, CIERRE, LIMITE);
		club.agregarTorneo(torneo);
		return torneo;
	}

	private Equipo crearEquipo(String nombre) {
		Equipo equipo = new Equipo(nombre, 4, new Deporte("Futbol", 2), new Categoria("Mayores", 18, 99));
		club.agregarEquipo(equipo);
		assertTrue(club.asignarEntrenador(equipo, entrenador));
		for (int i = 1; i <= 2; i++) {
			Socio socio = agregarSocio(nombre + i, null);
			assertTrue(club.inscribirJugador(equipo, socio, "Defensa", i));
		}
		return equipo;
	}

	private void inscribirSocios(Torneo torneo) {
		torneos.inscribirJugadores(torneo, ana, null, APERTURA);
		torneos.inscribirJugadores(torneo, leo, null, APERTURA);
	}

	private void jugarYCerrar(Torneo torneo) {
		torneos.iniciar(torneo);
		torneo.registrarResultado(torneo.getEncuentros().get(0), 2, 0);
		torneos.finalizar(torneo);
	}
}
