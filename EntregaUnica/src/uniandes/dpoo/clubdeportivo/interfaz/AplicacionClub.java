package uniandes.dpoo.clubdeportivo.interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Administrador;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Empleado;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Socio;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Usuario;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.UsuarioExterno;
import uniandes.dpoo.clubdeportivo.persistencia.PersistenciaClub;

public final class AplicacionClub extends JFrame {

	private Path archivo;
	private Club club;
	private Usuario usuario;

	public static void main(String[] args) {
		Path ruta = Paths.get(args.length == 0 ? "datos/club.json" : args[0]);
		SwingUtilities.invokeLater(() -> {
			try {
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			} catch (Exception e) {
				// Swing conserva su apariencia por defecto.
			}
			new AplicacionClub(ruta).setVisible(true);
		});
	}

	AplicacionClub(Path archivo) {
		super("Club Deportivo Séneca");
		this.archivo = archivo;
		setSize(1040, 700);
		setMinimumSize(new java.awt.Dimension(900, 610));
		setLocationRelativeTo(null);
		setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent evento) {
				if (usuario == null || guardar()) dispose();
			}
		});
		mostrarIngreso();
	}

	private void mostrarIngreso() {
		JPanel pantalla = new JPanel(new java.awt.GridBagLayout());
		JPanel ingreso = new JPanel(new GridLayout(0, 1, 6, 8));
		ingreso.setBorder(BorderFactory.createTitledBorder("Inicio de sesión"));
		JLabel ruta = new JLabel(archivo.toString());
		JTextField login = new JTextField(22);
		JPasswordField clave = new JPasswordField(22);
		JLabel mensaje = new JLabel(" ");
		JButton abrir = new JButton("Abrir archivo de datos…");
		JButton entrar = new JButton("Ingresar");
		ingreso.add(ruta);
		ingreso.add(abrir);
		ingreso.add(new JLabel("Usuario"));
		ingreso.add(login);
		ingreso.add(new JLabel("Contraseña"));
		ingreso.add(clave);
		ingreso.add(entrar);
		ingreso.add(mensaje);
		pantalla.add(ingreso);
		abrir.addActionListener(e -> {
			JFileChooser selector = new JFileChooser(archivo.toAbsolutePath().getParent().toFile());
			if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
				archivo = selector.getSelectedFile().toPath();
				ruta.setText(archivo.toString());
				mensaje.setText(" ");
			}
		});
		entrar.addActionListener(e -> {
			char[] contrasena = clave.getPassword();
			try {
				if (!Files.isRegularFile(archivo)) {
					mensaje.setText("Selecciona un archivo de datos existente.");
					return;
				}
				Club cargado = new PersistenciaClub(archivo).cargarClub();
				Usuario autenticado = cargado.autenticar(login.getText().trim(), new String(contrasena));
				if (autenticado == null) {
					mensaje.setText("Usuario o contraseña incorrectos.");
					return;
				}
				club = cargado;
				usuario = autenticado;
				mostrarSesion();
			} catch (IllegalStateException fallo) {
				mensaje.setText("No se pudo abrir el archivo.");
				JOptionPane.showMessageDialog(this, fallo.getMessage(), "Datos", JOptionPane.ERROR_MESSAGE);
			} finally {
				Arrays.fill(contrasena, '\0');
				clave.setText("");
			}
		});
		getRootPane().setDefaultButton(entrar);
		mostrar(pantalla);
	}

	static JTabbedPane paneles(Club club, Usuario usuario) {
		JTabbedPane paneles = new JTabbedPane();
		if (usuario instanceof Administrador) {
			paneles.addTab("Administración", new PanelAdministrador(club));
			paneles.addTab("Competencias", new PanelCompetencias(club, true));
			PanelReportes reportes = new PanelReportes(club);
			paneles.addTab("Reportes", reportes);
			paneles.addChangeListener(e -> {
				if (paneles.getSelectedComponent() == reportes) reportes.recargar();
			});
		} else if (usuario instanceof Socio) {
			paneles.addTab("Socio", new PanelSocio(club, (Socio) usuario));
			paneles.addTab("Compras", new PanelCompras(club, usuario));
		} else if (usuario instanceof Empleado) {
			paneles.addTab("Empleado", new PanelEmpleado(club, (Empleado) usuario));
			if (usuario instanceof uniandes.dpoo.clubdeportivo.modelo.usuarios.Entrenador) {
				paneles.addTab("Partidos del club", new PanelCompetencias(club, false));
			}
			paneles.addTab("Compras", new PanelCompras(club, usuario));
		}
		paneles.addTab("Torneos", new PanelTorneos(club, usuario));
		return paneles;
	}

	private void mostrarSesion() {
		JPanel pantalla = new JPanel(new BorderLayout());
		JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
		String rol = usuario instanceof Administrador ? "Administrador" : usuario instanceof Socio ? "Socio"
				: usuario instanceof Empleado ? "Empleado" : ((UsuarioExterno) usuario).getVinculacion().toString();
		barra.add(new JLabel(usuario.getLogin() + " · " + rol));
		JButton guardar = new JButton("Guardar");
		JButton salir = new JButton("Cerrar sesión");
		barra.add(guardar);
		barra.add(salir);
		guardar.addActionListener(e -> {
			if (guardar()) JOptionPane.showMessageDialog(this, "Datos guardados en " + archivo);
		});
		salir.addActionListener(e -> {
			if (guardar()) {
				usuario = null;
				club = null;
				mostrarIngreso();
			}
		});
		pantalla.add(barra, BorderLayout.NORTH);
		pantalla.add(paneles(club, usuario));
		getRootPane().setDefaultButton(null);
		mostrar(pantalla);
	}

	private boolean guardar() {
		try {
			new PersistenciaClub(archivo).guardarClub(club);
			return true;
		} catch (IllegalStateException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "No se pudieron guardar los datos", JOptionPane.ERROR_MESSAGE);
			return false;
		}
	}

	private void mostrar(JPanel panel) {
		setContentPane(panel);
		revalidate();
		repaint();
	}
}
