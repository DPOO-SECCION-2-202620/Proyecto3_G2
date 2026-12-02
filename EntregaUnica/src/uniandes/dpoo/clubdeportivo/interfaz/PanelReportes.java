package uniandes.dpoo.clubdeportivo.interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.administracion.ResumenVentas;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Equipo;
import uniandes.dpoo.clubdeportivo.modelo.reportes.ReportesClub;
import uniandes.dpoo.clubdeportivo.modelo.reportes.ReportesClub.Origen;
import uniandes.dpoo.clubdeportivo.modelo.torneos.EstadoTorneo;
import uniandes.dpoo.clubdeportivo.modelo.torneos.Torneo;

public final class PanelReportes extends JPanel {

	private final Club club;
	private final ReportesClub reportes;

	public PanelReportes(Club club) {
		this.club = club;
		reportes = new ReportesClub(club);
		setLayout(new BorderLayout());
		recargar();
	}

	public void recargar() {
		removeAll();
		JTabbedPane pestanas = new JTabbedPane();
		pestanas.addTab("Resultados", resultados());
		pestanas.addTab("Ingresos", ingresos());
		pestanas.addTab("Asistencia", asistencia());
		pestanas.addTab("Ocupación", ocupacion());
		add(pestanas);
		revalidate();
		repaint();
	}

	private JPanel resultados() {
		Vista vista = new Vista(Grafica.Tipo.PASTEL);
		JComboBox<Equipo> equipo = equipos();
		JTextField temporada = campo(Integer.toString(LocalDate.now().getYear()), 5);
		JComboBox<Origen> origen = new JComboBox<Origen>(Origen.values());
		vista.filtro("Equipo", equipo);
		vista.filtro("Temporada", temporada);
		vista.filtro("Origen", origen);
		vista.accion(() -> {
			Equipo elegido = (Equipo) equipo.getSelectedItem();
			int anio = Integer.parseInt(temporada.getText().trim());
			if (anio < 1 || anio > 9999) throw new IllegalArgumentException("Temporada inválida.");
			Origen fuente = (Origen) origen.getSelectedItem();
			int[] c = reportes.resultados(elegido, anio, fuente);
			vista.mostrar(new String[] { "Victorias", "Derrotas", "Empates" }, new double[] { c[0], c[1], c[2] },
					new double[0], elegido == null ? "No hay equipos." : reportes.reporteDeportivo(elegido, anio, fuente));
		});
		return vista;
	}

	private JPanel ingresos() {
		Vista vista = new Vista(Grafica.Tipo.BARRAS);
		JTextField inicio = fecha(LocalDate.now().minusDays(4));
		vista.filtro("Inicio (AAAA-MM-DD)", inicio);
		vista.accion(() -> {
			LocalDate dia = dia(inicio);
			ResumenVentas ingresos = reportes.ingresosCincoDias(dia);
			double[] valores = { ingresos.getTienda(), ingresos.getCafeteria(), ingresos.getMensualidades() };
			vista.mostrar(new String[] { "Tienda", "Cafetería", "Mensualidades" }, valores, new double[0],
					String.format("COP netos del %s al %s%nTienda: %.2f   Cafetería: %.2f   Mensualidades: %.2f",
							dia, dia.plusDays(4), valores[0], valores[1], valores[2]));
		});
		return vista;
	}

	private JPanel asistencia() {
		Vista vista = new Vista(Grafica.Tipo.LINEA);
		JComboBox<Equipo> equipo = equipos();
		JTextField inicio = fecha(LocalDate.now().minusWeeks(5));
		JTextField fin = fecha(LocalDate.now());
		vista.filtro("Equipo", equipo);
		vista.filtro("Desde", inicio);
		vista.filtro("Hasta", fin);
		vista.accion(() -> {
			Map<LocalDate, Integer> semanas = reportes.asistenciaSemanal((Equipo) equipo.getSelectedItem(), dia(inicio), dia(fin));
			String[] etiquetas = new String[semanas.size()];
			double[] valores = new double[semanas.size()];
			StringBuilder texto = new StringBuilder("Asistencias y llegadas tarde. Cada fecha es el lunes de la semana.\n");
			int i = 0;
			for (Map.Entry<LocalDate, Integer> semana : semanas.entrySet()) {
				etiquetas[i] = semana.getKey().toString().substring(5);
				valores[i++] = semana.getValue();
				texto.append(semana.getKey()).append("  ").append(semana.getValue()).append('\n');
			}
			vista.mostrar(etiquetas, valores, new double[0], texto.toString());
		});
		return vista;
	}

	private JPanel ocupacion() {
		Vista vista = new Vista(Grafica.Tipo.OCUPACION);
		JComboBox<String> disciplina = new JComboBox<String>();
		disciplina.addItem("Todas");
		Set<String> disciplinas = new LinkedHashSet<String>();
		for (Torneo torneo : club.getTorneos()) disciplinas.add(torneo.getActividad());
		for (String dato : disciplinas) disciplina.addItem(dato);
		JComboBox<String> estado = new JComboBox<String>();
		estado.addItem("Todos");
		for (EstadoTorneo dato : EstadoTorneo.values()) estado.addItem(dato.name());
		JTextField inicio = fecha(LocalDate.now().minusMonths(1));
		JTextField fin = fecha(LocalDate.now().plusMonths(2));
		vista.filtro("Disciplina", disciplina);
		vista.filtro("Estado", estado);
		vista.filtro("Desde", inicio);
		vista.filtro("Hasta", fin);
		vista.accion(() -> {
			int indice = estado.getSelectedIndex();
			Map<EstadoTorneo, int[]> grupos = reportes.ocupacion(
					disciplina.getSelectedIndex() == 0 ? null : (String) disciplina.getSelectedItem(),
					indice == 0 ? null : EstadoTorneo.values()[indice - 1], dia(inicio), dia(fin));
			String[] etiquetas = new String[grupos.size()];
			double[] usados = new double[grupos.size()];
			double[] libres = new double[grupos.size()];
			StringBuilder texto = new StringBuilder("Azul: cupos ocupados. Gris: cupos libres.\n");
			int i = 0;
			for (Map.Entry<EstadoTorneo, int[]> entrada : grupos.entrySet()) {
				etiquetas[i] = entrada.getKey().name().replace('_', ' ');
				usados[i] = entrada.getValue()[0];
				libres[i++] = entrada.getValue()[1];
				texto.append(entrada.getKey()).append("  ").append(entrada.getValue()[0])
						.append(" ocupados · ").append(entrada.getValue()[1]).append(" libres\n");
			}
			vista.mostrar(etiquetas, usados, libres, texto.toString());
		});
		return vista;
	}

	private JComboBox<Equipo> equipos() {
		return new JComboBox<Equipo>(club.getEquipos().toArray(new Equipo[0]));
	}

	private JTextField fecha(LocalDate fecha) {
		return campo(fecha.toString(), 10);
	}

	private JTextField campo(String valor, int ancho) {
		JTextField campo = new JTextField(valor, ancho);
		campo.setName("filtro");
		return campo;
	}

	private LocalDate dia(JTextField campo) {
		return LocalDate.parse(campo.getText().trim());
	}

	private static final class Vista extends JPanel {
		private final JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
		private final JTextArea detalle = new JTextArea(5, 32);
		private final Grafica grafica;

		Vista(Grafica.Tipo tipo) {
			super(new BorderLayout(6, 8));
			grafica = new Grafica(tipo);
			setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
			detalle.setEditable(false);
			add(filtros, BorderLayout.NORTH);
			add(grafica, BorderLayout.CENTER);
			add(new JScrollPane(detalle), BorderLayout.SOUTH);
		}

		void filtro(String texto, javax.swing.JComponent control) {
			JPanel grupo = new JPanel(new GridLayout(2, 1));
			JLabel etiqueta = new JLabel(texto);
			etiqueta.setLabelFor(control);
			grupo.add(etiqueta);
			grupo.add(control);
			filtros.add(grupo);
		}

		void accion(Runnable aplicar) {
			JButton boton = new JButton("Aplicar filtros");
			filtros.add(boton);
			boton.addActionListener(evento -> ejecutar(aplicar));
			ejecutar(aplicar);
		}

		void ejecutar(Runnable aplicar) {
			try {
				aplicar.run();
			} catch (DateTimeParseException | NumberFormatException e) {
				mostrar(new String[0], new double[0], new double[0], "Usa fechas AAAA-MM-DD y una temporada numérica.");
			} catch (IllegalArgumentException e) {
				mostrar(new String[0], new double[0], new double[0], e.getMessage());
			}
		}

		void mostrar(String[] etiquetas, double[] valores, double[] libres, String texto) {
			grafica.actualizar(etiquetas, valores, libres);
			detalle.setText(texto);
			detalle.setCaretPosition(0);
		}
	}
}
