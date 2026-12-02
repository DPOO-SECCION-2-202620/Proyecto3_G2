package uniandes.dpoo.clubdeportivo.interfaz;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.academias.Disciplina;
import uniandes.dpoo.clubdeportivo.modelo.academias.Instalacion;
import uniandes.dpoo.clubdeportivo.modelo.administracion.AdministracionComercial;
import uniandes.dpoo.clubdeportivo.modelo.administracion.Existencia;
import uniandes.dpoo.clubdeportivo.modelo.administracion.SolicitudCambioTurno;
import uniandes.dpoo.clubdeportivo.modelo.administracion.Sugerencia;
import uniandes.dpoo.clubdeportivo.modelo.administracion.Turno;
import uniandes.dpoo.clubdeportivo.modelo.administracion.UbicacionInventario;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Categoria;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Deporte;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Equipo;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Empleado;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Entrenador;
import uniandes.dpoo.clubdeportivo.modelo.ventas.ArticuloTienda;
import uniandes.dpoo.clubdeportivo.modelo.ventas.Bebida;
import uniandes.dpoo.clubdeportivo.modelo.ventas.Snack;

final class PanelAdministrador extends PanelAcciones {

	private final Club club;
	private final AdministracionComercial comercio;

	PanelAdministrador(Club club) {
		this.club = club;
		comercio = club.getAdministracion();
		accion("Equipos y nóminas", this::equipos);
		accion("Crear equipo", this::crearEquipo);
		accion("Asignar entrenador", this::asignar);
		accion("Crear disciplina e instalación", this::instalacion);
		accion("Registrar producto", this::producto);
		accion("Consultar inventario", this::inventario);
		accion("Trasladar inventario", this::trasladar);
		accion("Reabastecer", this::reabastecer);
		accion("Registrar turno", this::turno);
		accion("Revisar cambios de turno", this::solicitud);
		accion("Revisar sugerencias", this::sugerencias);
		accion("Reporte de ventas", this::ventas);
	}

	private void equipos() {
		StringBuilder texto = new StringBuilder();
		for (Equipo equipo : club.getEquipos()) {
			texto.append(equipo.getNombre()).append(" · entrenador: ")
					.append(equipo.getLoginEntrenador() == null ? "sin asignar" : equipo.getLoginEntrenador())
					.append(" · habilitados: ").append(equipo.contarJugadoresHabilitados()).append('/')
					.append(equipo.getDeporte().getMinimoJugadoresHabilitados()).append('\n');
		}
		mostrar(texto.length() == 0 ? "No hay equipos." : texto.toString());
	}

	private void crearEquipo() {
		Deporte deporte = elegir("Deporte", Arrays.asList(new Deporte("Futbol", 7), new Deporte("Baloncesto", 5),
				new Deporte("Voleibol", 6)));
		Categoria categoria = elegir("Categoría", Arrays.asList(new Categoria("Sub-13", 0, 13), new Categoria("Sub-15", 14, 15),
				new Categoria("Sub-17", 16, 17), new Categoria("Mayores", 18, 99)), Categoria::getNombre);
		String[] datos = formulario("Crear equipo", "Nombre", "Cupo");
		verificar(club.agregarEquipo(new Equipo(requerido(datos[0]), entero(datos[1], 1, 40), deporte, categoria)),
				"Equipo creado. Puedes asignarle un entrenador.", "Revisa el nombre y el cupo del equipo.");
	}

	private void asignar() {
		Equipo equipo = elegir("Equipo", club.getEquipos());
		List<Entrenador> entrenadores = club.getUsuarios().stream().filter(u -> u instanceof Entrenador)
				.map(u -> (Entrenador) u).collect(Collectors.toList());
		Entrenador entrenador = elegir("Entrenador", entrenadores, Entrenador::getLogin);
		verificar(club.asignarEntrenador(equipo, entrenador), "Entrenador asignado.", "Equipo o entrenador inválido.");
	}

	private void instalacion() {
		String[] datos = formulario("Crear instalación", "Disciplina", "Nombre de instalación", "Máximo simultáneo si es nueva");
		String disciplina = requerido(datos[0]);
		String nombre = requerido(datos[1]);
		if (club.getInstalaciones().stream().anyMatch(i -> i.getNombreCancha().equalsIgnoreCase(nombre))) {
			throw new IllegalArgumentException("Ya hay una instalación con ese nombre.");
		}
		Disciplina registrada = club.getDisciplinas().stream().filter(d -> d.getNombre().equalsIgnoreCase(disciplina))
				.findFirst().orElse(null);
		if (registrada == null) {
			registrada = new Disciplina(disciplina, entero(datos[2], 1, 20));
			if (!club.agregarDisciplina(registrada)) throw new IllegalArgumentException("Disciplina inválida.");
		}
		verificar(club.agregarInstalacion(new Instalacion(nombre, registrada.getNombre())),
				"Instalación registrada.", "Instalación inválida.");
	}

	private void producto() {
		String tipo = elegir("Tipo", Arrays.asList("Artículo", "Bebida", "Snack"));
		String[] datos = formulario("Registrar producto", "Nombre", "Precio (COP)", "Cantidad inicial");
		String nombre = requerido(datos[0]);
		double precio = decimal(datos[1], 1);
		int cantidad = entero(datos[2], 1, 10000);
		if (tipo.equals("Artículo")) {
			if (comercio.getArticulos().stream().anyMatch(a -> a.getNombre().equalsIgnoreCase(nombre))) {
				throw new IllegalArgumentException("Ya existe el artículo.");
			}
			String[] extra = formulario("Datos del artículo", "Categoría", "Ubicación inicial");
			ArticuloTienda articulo = new ArticuloTienda(nombre, requerido(extra[0]), precio);
			UbicacionInventario ubicacion = ubicacion(requerido(extra[1]));
			comercio.agregarArticulo(articulo);
			verificar(comercio.reabastecerInventario(articulo, ubicacion, cantidad), "Artículo registrado.", "Inventario inválido.");
		} else {
			if (comercio.getProductosCafeteria().stream().anyMatch(p -> p.getNombre().equalsIgnoreCase(nombre))) {
				throw new IllegalArgumentException("Ya existe el producto.");
			}
			if (tipo.equals("Bebida")) comercio.agregarProductoCafeteria(new Bebida(nombre, precio, cantidad, confirmar("¿Bebida caliente?")));
			else {
				String texto = formulario("Datos del snack", "Alérgenos (separados por coma)")[0];
				List<String> alergenos = Arrays.stream(texto.split(",")).map(String::trim).filter(a -> !a.isEmpty())
						.collect(Collectors.toList());
				comercio.agregarProductoCafeteria(new Snack(nombre, precio, cantidad, alergenos));
			}
			mostrar("Producto registrado.");
		}
	}

	private UbicacionInventario ubicacion(String nombre) {
		return nombre.equalsIgnoreCase(comercio.getUbicacionTienda().getNombre())
				? comercio.getUbicacionTienda() : new UbicacionInventario(nombre);
	}

	private void inventario() {
		StringBuilder texto = new StringBuilder("Tienda\n");
		comercio.getArticulos().forEach(a -> {
			texto.append(a.getNombre()).append('\n');
			a.getExistencias().forEach(e -> texto.append("  ").append(e.getUbicacion().getNombre())
					.append(": ").append(e.getCantidad()).append('\n'));
		});
		texto.append("\nCafetería\n");
		comercio.getProductosCafeteria().forEach(p -> texto.append(p.getNombre()).append(": ").append(p.getCantidadDisponible()).append('\n'));
		mostrar(texto.toString());
	}

	private void trasladar() {
		ArticuloTienda articulo = elegir("Artículo", comercio.getArticulos(), ArticuloTienda::getNombre);
		Existencia origen = elegir("Origen", articulo.getExistencias(), e -> e.getUbicacion().getNombre() + " · " + e.getCantidad());
		String[] datos = formulario("Traslado", "Destino", "Cantidad");
		verificar(comercio.moverArticulo(articulo, origen.getUbicacion(), ubicacion(requerido(datos[0])),
				entero(datos[1], 1, Integer.MAX_VALUE)), "Traslado realizado.", "Revisa existencias y si el destino ya tiene el artículo.");
	}

	private void reabastecer() {
		String tipo = elegir("Inventario", Arrays.asList("Tienda", "Cafetería"));
		boolean aceptado;
		if (tipo.equals("Tienda")) {
			ArticuloTienda articulo = elegir("Artículo", comercio.getArticulos(), ArticuloTienda::getNombre);
			String[] datos = formulario("Reabastecer", "Ubicación", "Cantidad");
			aceptado = comercio.reabastecerInventario(articulo, ubicacion(requerido(datos[0])), entero(datos[1], 1, Integer.MAX_VALUE));
		} else {
			uniandes.dpoo.clubdeportivo.modelo.ventas.ProductoCafeteria producto = elegir("Producto",
					comercio.getProductosCafeteria(), p -> p.getNombre());
			int cantidad = entero(formulario("Reabastecer", "Cantidad")[0], 1, Integer.MAX_VALUE);
			aceptado = comercio.reabastecerProductoCafeteria(producto, cantidad);
		}
		verificar(aceptado, "Inventario actualizado.", "Reabastecimiento rechazado.");
	}

	private void turno() {
		List<Empleado> empleados = club.getUsuarios().stream().filter(u -> u instanceof Empleado)
				.map(u -> (Empleado) u).collect(Collectors.toList());
		Empleado persona = elegir("Empleado", empleados, Empleado::getLogin);
		String dia = elegir("Día", PanelEmpleado.DIAS);
		String[] horas = formulario("Turno", "Inicio (HH:MM)", "Fin (HH:MM)");
		String tipo = persona instanceof Entrenador ? Turno.ENTRENADOR : Turno.FISIOTERAPEUTA;
		Turno turno = new Turno(persona.getLogin(), tipo, dia, LocalTime.parse(horas[0]), LocalTime.parse(horas[1]));
		verificar(comercio.agregarTurno(turno), "Turno registrado.", "Turno inválido o cruzado.");
	}

	private void solicitud() {
		SolicitudCambioTurno solicitud = elegir("Solicitud", comercio.getSolicitudesCambio());
		String decision = elegir("Decisión", Arrays.asList("Aprobar", "Rechazar"));
		boolean aprobar = decision.equals("Aprobar");
		boolean aceptada = aprobar ? comercio.aprobarCambioTurno(solicitud) : comercio.rechazarCambioTurno(solicitud);
		verificar(aceptada, "Estado: " + solicitud.getEstado(), "No se pudo aplicar la decisión. Revisa el estado y la cobertura.");
	}

	private void sugerencias() {
		Sugerencia sugerencia = elegir("Sugerencia", comercio.getSugerencias());
		String decision = elegir("Decisión", Arrays.asList("Aprobar", "Rechazar"));
		verificar(comercio.gestionarSugerencia(sugerencia, decision.equals("Aprobar")), "Sugerencia revisada.", "Ya fue revisada.");
	}

	private void ventas() {
		String[] datos = formulario("Reporte de ventas", "Desde (AAAA-MM-DD)", "Hasta (AAAA-MM-DD)");
		LocalDate inicio = fecha(datos[0]);
		LocalDate fin = fecha(datos[1]);
		if (fin.isBefore(inicio)) throw new IllegalArgumentException("El fin no puede ser anterior al inicio.");
		mostrar(comercio.generarReporteVentas(inicio, fin));
	}
}
