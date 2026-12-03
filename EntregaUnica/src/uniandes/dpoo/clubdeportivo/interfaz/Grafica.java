package uniandes.dpoo.clubdeportivo.interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import javax.swing.JPanel;

final class Grafica extends JPanel {

	enum Tipo { PASTEL, BARRAS, LINEA, OCUPACION }

	private static final Color AZUL = new Color(29, 102, 144);
	private static final Color ROJO = new Color(181, 68, 67);
	private static final Color VERDE = new Color(44, 128, 113);
	private static final Color GRIS = new Color(174, 185, 196);
	private static final Color TINTA = new Color(30, 41, 59);

	private final Tipo tipo;
	private String[] etiquetas = new String[0];
	private double[] valores = new double[0];
	private double[] libres = new double[0];
	private LocalDate[] semanas = new LocalDate[0];

	Grafica(Tipo tipo) {
		this.tipo = tipo;
		setBackground(Color.WHITE);
		setPreferredSize(new Dimension(760, 340));
	}

	void actualizar(String[] etiquetas, double[] valores, double[] libres) {
		this.etiquetas = etiquetas;
		this.valores = valores;
		this.libres = libres;
		semanas = new LocalDate[0];
		repaint();
	}

	void actualizarSemanas(Map<LocalDate, Integer> datos) {
		semanas = datos.keySet().toArray(new LocalDate[0]);
		etiquetas = new String[semanas.length];
		valores = new double[semanas.length];
		DateTimeFormatter formato = DateTimeFormatter.ofPattern("MM-dd");
		for (int i = 0; i < semanas.length; i++) {
			etiquetas[i] = semanas[i].format(formato);
			valores[i] = datos.get(semanas[i]);
		}
		repaint();
	}

	@Override
	protected void paintComponent(Graphics original) {
		super.paintComponent(original);
		Graphics2D g = (Graphics2D) original.create();
		try {
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setColor(TINTA);
			double maximo = 0;
			for (int i = 0; i < valores.length; i++) {
				double total = valores[i] + (tipo == Tipo.OCUPACION ? libres[i] : 0);
				maximo = Math.max(maximo, total);
			}
			if (valores.length == 0 || (maximo == 0 && tipo != Tipo.LINEA)) {
				g.drawString("Sin datos para los filtros seleccionados.", 24, 36);
			} else if (tipo == Tipo.PASTEL) {
				dibujarPastel(g);
			} else {
				dibujarSeries(g, Math.max(1, maximo));
			}
		} finally {
			g.dispose();
		}
	}

	private void dibujarPastel(Graphics2D g) {
		double total = 0;
		for (double valor : valores) total += valor;
		int diametro = Math.min(getHeight() - 48, getWidth() / 2);
		if (diametro < 30) return;
		double angulo = 90;
		Color[] colores = { VERDE, ROJO, AZUL };
		for (int i = 0; i < valores.length; i++) {
			double segmento = 360 * valores[i] / total;
			g.setColor(colores[i]);
			g.fill(new Arc2D.Double(24, 24, diametro, diametro, angulo, -segmento, Arc2D.PIE));
			angulo -= segmento;
			g.fillRect(diametro + 48, 48 + i * 34, 14, 14);
			g.setColor(TINTA);
			g.drawString(etiquetas[i] + " (" + (int) valores[i] + ")", diametro + 70, 60 + i * 34);
		}
	}

	private void dibujarSeries(Graphics2D g, double maximo) {
		int base = getHeight() - 43;
		int altura = base - 32;
		int ancho = getWidth() - 105;
		if (altura < 30 || ancho < 30) return;
		double paso = Math.max(1, Math.ceil(maximo / 4));
		double escala = paso * 4;
		long intervalos = valores.length;
		if (tipo == Tipo.LINEA) {
			intervalos = 1 + ChronoUnit.WEEKS.between(semanas[0], semanas[semanas.length - 1]);
		}
		double espacio = (double) ancho / intervalos;
		for (int nivel = 0; nivel <= 4; nivel++) {
			int y = base - altura * nivel / 4;
			g.setColor(new Color(224, 229, 235));
			g.drawLine(76, y, 76 + ancho, y);
			g.setColor(TINTA);
			g.drawString(String.format("%.0f", paso * nivel), 9, y + 4);
		}

		int previoX = 0;
		int previoY = 0;
		int ultimaEtiqueta = -100;
		for (int i = 0; i < valores.length; i++) {
			long columna = tipo == Tipo.LINEA ? ChronoUnit.WEEKS.between(semanas[0], semanas[i]) : i;
			int x = 76 + (int) ((columna + 0.5) * espacio);
			int unidades = (int) Math.round(valores[i] / escala * altura);
			int y = base - unidades;
			g.setColor(AZUL);
			if (tipo == Tipo.LINEA) {
				g.setStroke(new BasicStroke(2));
				// Una semana sin registro deja un hueco.
				if (i > 0 && ChronoUnit.WEEKS.between(semanas[i - 1], semanas[i]) == 1) {
					g.drawLine(previoX, previoY, x, y);
				}
				g.fillOval(x - 4, y - 4, 8, 8);
				previoX = x;
				previoY = y;
			} else {
				int barra = Math.max(1, Math.min(98, (int) (espacio * 0.58)));
				g.fillRect(x - barra / 2, y, barra, unidades);
				if (tipo == Tipo.OCUPACION) {
					int libre = (int) Math.round(libres[i] / escala * altura);
					g.setColor(GRIS);
					g.fillRect(x - barra / 2, y - libre, barra, libre);
				}
			}
			if (x - ultimaEtiqueta >= 90) {
				ultimaEtiqueta = x;
				g.setColor(TINTA);
				String etiqueta = etiquetas[i];
				g.drawString(etiqueta, x - g.getFontMetrics().stringWidth(etiqueta) / 2, base + 22);
			}
		}
	}
}
