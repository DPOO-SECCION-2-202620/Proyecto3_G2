package uniandes.dpoo.clubdeportivo.interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

class PanelAcciones extends JPanel {

	private final JPanel botones = new JPanel(new GridLayout(0, 2, 6, 6));
	private final JTextArea salida = new JTextArea(12, 50);

	PanelAcciones() {
		super(new BorderLayout(8, 12));
		setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		salida.setEditable(false);
		salida.setLineWrap(true);
		salida.setWrapStyleWord(true);
		add(botones, BorderLayout.NORTH);
		add(new JScrollPane(salida), BorderLayout.CENTER);
	}

	void accion(String titulo, Runnable accion) {
		JButton boton = new JButton(titulo);
		botones.add(boton);
		boton.addActionListener(evento -> {
			try {
				accion.run();
			} catch (CancellationException e) {
				return;
			} catch (DateTimeParseException | NumberFormatException e) {
				mostrar("Revisa las fechas (AAAA-MM-DD), las horas (HH:MM) y los números.");
			} catch (IllegalArgumentException e) {
				mostrar(e.getMessage());
			}
		});
	}

	void mostrar(String texto) {
		salida.setText(texto);
		salida.setCaretPosition(0);
	}

	void verificar(boolean valido, String exito, String rechazo) {
		if (!valido) throw new IllegalArgumentException(rechazo);
		mostrar(exito);
	}

	boolean confirmar(String pregunta) {
		return JOptionPane.showConfirmDialog(this, pregunta, "Confirmar", JOptionPane.YES_NO_OPTION)
				== JOptionPane.YES_OPTION;
	}

	String[] formulario(String titulo, String... etiquetas) {
		JTextField[] campos = new JTextField[etiquetas.length];
		for (int i = 0; i < campos.length; i++) campos[i] = new JTextField(20);
		pedir(titulo, etiquetas, campos);
		String[] valores = new String[campos.length];
		for (int i = 0; i < campos.length; i++) valores[i] = campos[i].getText().trim();
		return valores;
	}

	void pedir(String titulo, String[] etiquetas, JComponent... campos) {
		JPanel panel = new JPanel(new GridLayout(0, 2, 8, 6));
		for (int i = 0; i < campos.length; i++) {
			JLabel etiqueta = new JLabel(etiquetas[i]);
			etiqueta.setLabelFor(campos[i]);
			panel.add(etiqueta);
			panel.add(campos[i]);
		}
		if (JOptionPane.showConfirmDialog(this, panel, titulo, JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) throw new CancellationException();
	}

	<T> T elegir(String titulo, List<T> opciones, Function<T, String> etiqueta) {
		if (opciones.isEmpty()) throw new IllegalArgumentException("No hay opciones para " + titulo.toLowerCase() + ".");
		JComboBox<String> selector = new JComboBox<String>();
		for (T opcion : opciones) selector.addItem(etiqueta.apply(opcion));
		pedir(titulo, new String[] { titulo }, selector);
		return opciones.get(selector.getSelectedIndex());
	}

	<T> T elegir(String titulo, List<T> opciones) {
		return elegir(titulo, opciones, Object::toString);
	}

	int entero(String dato, int minimo, int maximo) {
		int numero = Integer.parseInt(dato);
		if (numero < minimo || numero > maximo) throw new IllegalArgumentException("El valor debe estar entre " + minimo + " y " + maximo + ".");
		return numero;
	}

	double decimal(String dato, double minimo) {
		double numero = Double.parseDouble(dato);
		if (!Double.isFinite(numero) || numero < minimo) throw new IllegalArgumentException("Valor inválido.");
		return numero;
	}

	String requerido(String texto) {
		if (texto.isEmpty()) throw new IllegalArgumentException("Completa los campos requeridos.");
		return texto;
	}

	LocalDate fecha(String texto) {
		return LocalDate.parse(texto);
	}
}
