package uniandes.dpoo.clubdeportivo.pruebas.integracion;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.academias.Instalacion;
import uniandes.dpoo.clubdeportivo.modelo.academias.PartidoPractica;
import uniandes.dpoo.clubdeportivo.modelo.academias.Reserva;
import uniandes.dpoo.clubdeportivo.modelo.administracion.EstadoSolicitud;
import uniandes.dpoo.clubdeportivo.modelo.administracion.Turno;
import uniandes.dpoo.clubdeportivo.modelo.competencias.CompetenciaLiga;
import uniandes.dpoo.clubdeportivo.modelo.competencias.Participante;
import uniandes.dpoo.clubdeportivo.modelo.competencias.PartidoCompetencia;
import uniandes.dpoo.clubdeportivo.modelo.entrenamiento.SesionEntrenamiento;
import uniandes.dpoo.clubdeportivo.modelo.reportes.ReportesClub;
import uniandes.dpoo.clubdeportivo.modelo.reportes.ReportesClub.Origen;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Socio;
import uniandes.dpoo.clubdeportivo.persistencia.PersistenciaClub;
import uniandes.dpoo.clubdeportivo.pruebas.DatosPrueba;

class CasosLimiteTest {

    @TempDir
    Path temporal;

    @Test
    void aprobacionVuelveAComprobarCrucesAgregadosDespuesDeSolicitar() {
        DatosPrueba datos = new DatosPrueba();
        Turno otroTurno = new Turno("lrestrepo", Turno.ENTRENADOR, "LUNES",
                LocalTime.of(8, 0), LocalTime.of(10, 0));
        assertTrue(datos.administracion.agregarTurno(otroTurno));

        assertFalse(datos.administracion.aprobarCambioTurno(datos.solicitudPendiente));
        assertEquals(EstadoSolicitud.RECHAZADA, datos.solicitudPendiente.getEstado());
        assertTrue(datos.administracion.getTurnos().contains(datos.turnoExtraLina));
        assertTrue(datos.administracion.getTurnos().contains(otroTurno));
        assertTrue(datos.administracion.mantieneCobertura());
    }

    @Test
    void coberturaDetectaUnHuecoDeTreintaSegundos() {
        DatosPrueba datos = new DatosPrueba();
        Turno turno = datos.administracion.getTurnos().stream()
                .filter(t -> t.getIdentificacionEmpleado().equals("fisioterapeuta") && t.getDiaSemana().equals("MARTES"))
                .findFirst().get();
        turno.setHoraFin(LocalTime.of(13, 59, 30));

        assertFalse(datos.administracion.mantieneCobertura());
    }

    @Test
    void dosReservasConsecutivasNoAgotanElCupoSimultaneo() {
        DatosPrueba datos = new DatosPrueba();
        String dia = "2026-11-25";
        Instalacion tercera = new Instalacion("Tercera cancha", "Tenis");
        assertTrue(datos.club.agregarInstalacion(tercera));
        assertTrue(datos.club.reservarInstalacion(new Reserva(dia, 8, 1, 2, datos.canchaTenis1, datos.andres)));
        assertTrue(datos.club.reservarInstalacion(new Reserva(dia, 9, 1, 2, datos.canchaTenis2, datos.valentina)));
        assertTrue(datos.club.reservarInstalacion(new Reserva(dia, 8, 2, 2, tercera, datos.camila)));
        assertFalse(datos.club.reservarInstalacion(new Reserva(dia, 9, 1, 2, datos.canchaTenis1, datos.andres)));
    }

    @Test
    void reservaRechazaDuracionQueDesbordaElRangoDelDia() {
        DatosPrueba datos = new DatosPrueba();
        Reserva reserva = new Reserva("2026-11-25", 8, Integer.MAX_VALUE, 2, datos.canchaTenis1, datos.andres);
        assertFalse(reserva.esReservaValida());
        assertFalse(datos.club.reservarInstalacion(reserva));
    }

    @Test
    void reservaYEntrenamientoSeBloqueanEnAmbosOrdenes() {
        DatosPrueba datos = new DatosPrueba();
        String dia = "2026-11-25";
        assertTrue(datos.club.agregarSesionEntrenamiento(new SesionEntrenamiento(dia, 10,
                datos.entrenador, datos.canchaTenis1)));
        assertFalse(datos.club.reservarInstalacion(new Reserva(dia, 9, 2, 2, datos.canchaTenis1, datos.andres)));
        assertTrue(datos.club.reservarInstalacion(new Reserva(dia, 9, 1, 2, datos.canchaTenis1, datos.andres)));
        assertFalse(datos.club.agregarSesionEntrenamiento(new SesionEntrenamiento(dia, 9,
                datos.entrenador, datos.canchaTenis1)));
    }

    @Test
    void resultadoPendienteNoPermiteCerrarNiCambiarRankingDosVeces() {
        DatosPrueba datos = new DatosPrueba();
        PartidoPractica partido = datos.partidoPracticaPendiente;
        assertFalse(datos.club.finalizarPartidoPractica(partido, " Pendiente ", datos.valentina, datos.andres));
        assertEquals("Pendiente", partido.getResultadoFinal());
        assertTrue(datos.club.finalizarPartidoPractica(partido, "6-4", datos.valentina, datos.andres));
        assertFalse(datos.club.finalizarPartidoPractica(partido, "6-0", datos.valentina, datos.andres));
        assertEquals("6-4", partido.getResultadoFinal());
    }

    @Test
    void reservaConPartidoNoPuedeProgramarseOtraVezAlReabrir() {
        DatosPrueba datos = new DatosPrueba();
        PersistenciaClub archivo = new PersistenciaClub(temporal.resolve("club.json"));
        archivo.guardarClub(datos.club);
        Club club = archivo.cargarClub();
        PartidoPractica partido = club.getPartidosPractica().get(0);
        int anteriores = club.getPartidosPractica().size();
        assertNull(club.programarPartidoPractica(partido.getReservaAsociada(), partido.getJugadoresConfirmados()));
        assertEquals(anteriores, club.getPartidosPractica().size());
    }

    @Test
    void reservaUsaLaInstalacionYElSocioRegistrados() {
        DatosPrueba datos = new DatosPrueba();
        String dia = "2026-11-25";
        Instalacion copia = new Instalacion(datos.canchaPadel1.getNombreCancha(), "Tenis");
        assertFalse(datos.club.reservarInstalacion(new Reserva(dia, 8, 1, 2, copia, datos.mariana)));
        Socio copiaSocio = new Socio(datos.mariana.getIdentificacion(), "copia", "clave", "Copia", 20);
        Reserva valida = new Reserva(dia, 8, 1, 4, datos.canchaPadel1, copiaSocio);
        assertTrue(datos.club.reservarInstalacion(valida));
        assertSame(datos.mariana, valida.getSocioResponsable());
        assertTrue(datos.mariana.getMisReservas().contains(valida));
        assertTrue(copiaSocio.getMisReservas().isEmpty());
    }

    @Test
    void ligaRechazaEmpateDeBaloncestoYNoSumaDosVeces() {
        DatosPrueba datos = new DatosPrueba();
        CompetenciaLiga liga = new CompetenciaLiga("Liga prueba", "Club", 2026, 5,
                datos.baloncestoMayores.getDeporte(), datos.baloncestoMayores.getCategoria());
        Participante local = liga.inscribirEquipo(datos.baloncestoMayores, datos.baloncestoMayores.getJugadores());
        Participante rival = liga.inscribirRival("Rival", "Otra universidad");
        assertNotNull(local);
        assertNull(liga.inscribirEquipo(datos.baloncestoMayores, datos.baloncestoMayores.getJugadores()));
        assertEquals(2, liga.getTabla().getFilas().size());
        LocalDate fecha = LocalDate.of(2026, 12, 2);
        assertNull(liga.programarPartido(new PartidoCompetencia(fecha, "Cancha", rival, rival)));
        PartidoCompetencia partido = new PartidoCompetencia(fecha, "Cancha", local, rival);
        assertFalse(liga.registrarResultado(partido, 20, 18));
        assertSame(partido, liga.programarPartido(partido));
        assertFalse(liga.registrarResultado(partido, 20, 20));
        assertFalse(partido.isJugado());
        assertTrue(liga.registrarResultado(partido, 20, 18));
        assertFalse(liga.registrarResultado(partido, 25, 18));
        assertEquals(1, liga.getTabla().buscarFila(local).getPartidosJugados());
        assertEquals(20, partido.getMarcadorLocal());
    }

    @Test
    void reporteIgnoraMarcadorFueraDeRangoYRechazaUnaVentanaImposible() {
        DatosPrueba datos = new DatosPrueba();
        datos.partidoInterno.setMarcador("999999999999999999-1");
        ReportesClub reportes = new ReportesClub(datos.club);
        assertArrayEquals(new int[3], reportes.resultados(datos.futbolMayoresA, 2026, Origen.PARTIDOS_DEL_CLUB));
        assertThrows(IllegalArgumentException.class, () -> reportes.ingresosCincoDias(LocalDate.MAX.minusDays(3)));
        assertDoesNotThrow(() -> reportes.ingresosCincoDias(LocalDate.MAX.minusDays(4)));
    }

    @Test
    void archivoExistenteVacioONullNoSeConfundeConClubNuevo() throws Exception {
        Path ruta = temporal.resolve("club.json");
        PersistenciaClub archivo = new PersistenciaClub(ruta);
        assertTrue(archivo.cargarClub().getUsuarios().isEmpty());
        for (String contenido : Arrays.asList("", "null", "{")) {
            byte[] bytes = contenido.getBytes(StandardCharsets.UTF_8);
            Files.write(ruta, bytes);
            assertThrows(IllegalStateException.class, archivo::cargarClub);
            assertArrayEquals(bytes, Files.readAllBytes(ruta));
        }
    }

    @Test
    void guardadoNuloConservaElArchivoAnterior() throws Exception {
        Path ruta = temporal.resolve("club.json");
        PersistenciaClub archivo = new PersistenciaClub(ruta);
        archivo.guardarClub(new DatosPrueba().club);
        byte[] antes = Files.readAllBytes(ruta);
        assertThrows(IllegalArgumentException.class, () -> archivo.guardarClub(null));
        assertArrayEquals(antes, Files.readAllBytes(ruta));
    }
}
