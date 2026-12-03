package uniandes.dpoo.clubdeportivo.interfaz;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.swing.JButton;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.administracion.ResumenVentas;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Equipo;
import uniandes.dpoo.clubdeportivo.modelo.reportes.ReportesClub;
import uniandes.dpoo.clubdeportivo.modelo.reportes.ReportesClub.Origen;
import uniandes.dpoo.clubdeportivo.modelo.torneos.EstadoTorneo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.TorneosClub;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Entrenador;
import uniandes.dpoo.clubdeportivo.persistencia.PersistenciaClub;
import uniandes.dpoo.clubdeportivo.pruebas.DemoSwing;

public class ReportesSwingTest {

	private static final LocalDate HOY = LocalDate.of(2026, 12, 2);
	private static final String EQUIPO = "Seneca Futbol Mayores A";

	@TempDir
	Path carpeta;

	@Test
	void cuatroSeriesCoincidenConLaCopiaGuardada() {
		Club club = reabrir();
		ReportesClub reportes = new ReportesClub(club);
		Equipo equipo = equipo(club);
		assertArrayEquals(new int[] { 2, 1, 1 }, reportes.resultados(equipo, 2026, Origen.TODOS));
		assertArrayEquals(new int[] { 1, 1, 1 }, reportes.resultados(equipo, 2026, Origen.COMPETENCIAS_EXTERNAS));
		assertArrayEquals(new int[3], reportes.resultados(equipo, 2025, Origen.TODOS));
		ResumenVentas ventas = reportes.ingresosCincoDias(LocalDate.of(2026, 11, 1));
		assertEquals(7700, ventas.getCafeteria(), 0.01);
		assertEquals(1950000, ventas.getMensualidades(), 0.01);
		assertEquals(50000, ventas.getTienda(), 0.01);
		ResumenVentas fuera = reportes.ingresosCincoDias(LocalDate.of(2026, 10, 31));
		assertEquals(0, fuera.getMensualidades(), 0.01);
		assertEquals(0, reportes.ingresosCincoDias(HOY).getTienda(), 0.01);
		assertEquals(Arrays.asList(3, 2, 1), new ArrayList<Integer>(
				reportes.asistenciaSemanal(equipo, HOY.minusWeeks(5), HOY).values()));
		assertTrue(reportes.asistenciaSemanal(equipo, HOY, HOY).isEmpty());
		assertArrayEquals(new int[] { 1, 1 }, reportes.ocupacion("Tenis", EstadoTorneo.INSCRIPCIONES,
				HOY, HOY.plusDays(14)).get(EstadoTorneo.INSCRIPCIONES));
		assertArrayEquals(new int[] { 2, 2 }, reportes.ocupacion("Tenis", EstadoTorneo.EN_CURSO,
				HOY.minusDays(1), HOY).get(EstadoTorneo.EN_CURSO));
		assertTrue(reportes.ocupacion("Baloncesto", null, HOY, HOY.plusMonths(1)).isEmpty());
		assertThrows(IllegalArgumentException.class, () -> reportes.ocupacion(null, null, HOY, HOY.minusDays(1)));
	}

	@Test
	void entrenadorAsignadoConservaPermisoAlReabrir() {
		Club club = reabrir();
		Equipo equipo = equipo(club);
		Entrenador titular = (Entrenador) club.autenticar("entrenador", "ent123");
		Entrenador otro = (Entrenador) club.autenticar("cmendoza", "cmendoza123");
		assertTrue(club.dirigeEquipo(titular, equipo));
		assertFalse(club.dirigeEquipo(otro, equipo));
		uniandes.dpoo.clubdeportivo.modelo.torneos.Torneo copa = club.getTorneos().get(1);
		TorneosClub torneos = new TorneosClub(club);
		assertThrows(IllegalArgumentException.class, () -> torneos.inscribirEquipo(copa, equipo, otro, HOY));
		torneos.inscribirEquipo(copa, equipo, titular, HOY);
		assertEquals(1, torneos.inscripcionesDe(copa, titular).size());
		torneos.retirarInscripcion(copa, copa.getInscritos().get(0), titular, HOY);
		assertTrue(copa.getInscritos().isEmpty());
	}

	@Test
	void rolesTienenPestanasYSePintanLasCuatroGraficasAlAplicarFiltros() throws Exception {
		Club club = reabrir();
		SwingUtilities.invokeAndWait(() -> {
			JTabbedPane admin = AplicacionClub.paneles(club, club.autenticar("admin", "admin123"));
			assertTrue(admin.indexOfTab("Reportes") >= 0);
			assertEquals(-1, AplicacionClub.paneles(club, club.autenticar("socio", "socio123")).indexOfTab("Reportes"));
			assertTrue(AplicacionClub.paneles(club, club.autenticar("entrenador", "ent123")).indexOfTab("Empleado") >= 0);
			assertEquals(1, AplicacionClub.paneles(club, club.autenticar("externo", "demo123")).getTabCount());
			assertEquals(1, AplicacionClub.paneles(club, club.autenticar("estudiante", "demo123")).getTabCount());
			PanelReportes panel = new PanelReportes(club);
			JTabbedPane pestanas = buscar(panel, JTabbedPane.class).get(0);
			String[][] campos = { {"2026"}, {"2026-11-01"}, {"2026-10-28", "2026-12-02"},
					{"2026-11-01", "2026-12-31"} };
			String[] resultados = { "Victorias: 2", "1950000", "  3", "ocupados" };
			for (int i = 0; i < campos.length; i++) {
				Container vista = (Container) pestanas.getComponentAt(i);
				List<JTextField> textos = buscar(vista, JTextField.class);
				textos.removeIf(campo -> !"filtro".equals(campo.getName()));
				for (int j = 0; j < textos.size(); j++) textos.get(j).setText(campos[i][j]);
				buscar(vista, JButton.class).stream().filter(b -> "Aplicar filtros".equals(b.getText())).findFirst().get().doClick(0);
				assertTrue(buscar(vista, JTextArea.class).get(0).getText().contains(resultados[i]));
				Grafica grafica = buscar(vista, Grafica.class).get(0);
				assertTrue(pixelesDeSerie(grafica) > 50, pestanas.getTitleAt(i));
				if (i == 0) textos.get(0).setText("2025");
				else {
					textos.get(0).setText("2025-01-01");
					if (textos.size() > 1) textos.get(1).setText("2025-01-31");
				}
				buscar(vista, JButton.class).stream().filter(b -> "Aplicar filtros".equals(b.getText())).findFirst().get().doClick(0);
				assertEquals(0, pixelesDeSerie(grafica), pestanas.getTitleAt(i));
			}
		});
	}

	@Test
	void laLineaDistingueUnaSemanaVaciaDeUnaConCeroAsistencias() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			Grafica linea = new Grafica(Grafica.Tipo.LINEA);
			LocalDate lunes = LocalDate.of(2026, 11, 2);
			Map<LocalDate, Integer> semanas = new TreeMap<LocalDate, Integer>();
			semanas.put(lunes, 2);
			semanas.put(lunes.plusWeeks(2), 2);

			linea.actualizarSemanas(semanas);
			int sinRegistro = pixelesDeSerie(linea);
			assertTrue(sinRegistro > 0);

			semanas.put(lunes.plusWeeks(1), 0);
			linea.actualizarSemanas(semanas);
			assertTrue(pixelesDeSerie(linea) > sinRegistro + 200);
		});
	}

	private int pixelesDeSerie(Grafica grafica) {
		grafica.setSize(760, 340);
		BufferedImage imagen = new BufferedImage(760, 340, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = imagen.createGraphics();
		grafica.paint(g);
		g.dispose();
		int cantidad = 0;
		int azul = new Color(29, 102, 144).getRGB();
		int verde = new Color(44, 128, 113).getRGB();
		for (int y = 0; y < imagen.getHeight(); y++) {
			for (int x = 0; x < imagen.getWidth(); x++) {
				if (imagen.getRGB(x, y) == azul || imagen.getRGB(x, y) == verde) cantidad++;
			}
		}
		return cantidad;
	}

	private Club reabrir() {
		PersistenciaClub persistencia = new PersistenciaClub(carpeta.resolve("demo.json"));
		persistencia.guardarClub(DemoSwing.crear(HOY));
		return persistencia.cargarClub();
	}

	private Equipo equipo(Club club) {
		return club.getEquipos().stream().filter(e -> e.getNombre().equals(EQUIPO)).findFirst().get();
	}

	private <T extends Component> List<T> buscar(Container contenedor, Class<T> tipo) {
		List<T> resultado = new ArrayList<T>();
		for (Component hijo : contenedor.getComponents()) {
			if (tipo.isInstance(hijo)) resultado.add(tipo.cast(hijo));
			if (hijo instanceof Container) resultado.addAll(buscar((Container) hijo, tipo));
		}
		return resultado;
	}
}
