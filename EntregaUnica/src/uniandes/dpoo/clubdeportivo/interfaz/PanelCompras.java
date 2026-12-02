package uniandes.dpoo.clubdeportivo.interfaz;

import java.time.LocalDate;
import java.util.Arrays;

import uniandes.dpoo.clubdeportivo.modelo.Club;
import uniandes.dpoo.clubdeportivo.modelo.administracion.AdministracionComercial;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Empleado;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Socio;
import uniandes.dpoo.clubdeportivo.modelo.usuarios.Usuario;
import uniandes.dpoo.clubdeportivo.modelo.ventas.ArticuloTienda;
import uniandes.dpoo.clubdeportivo.modelo.ventas.ProductoCafeteria;
import uniandes.dpoo.clubdeportivo.modelo.ventas.VentaCafeteria;
import uniandes.dpoo.clubdeportivo.modelo.ventas.VentaTienda;

final class PanelCompras extends PanelAcciones {

	private final AdministracionComercial comercio;
	private final Usuario usuario;
	private final String comprador;

	PanelCompras(Club club, Usuario usuario) {
		this.usuario = usuario;
		comercio = club.getAdministracion();
		comprador = usuario instanceof Socio ? ((Socio) usuario).getIdentificacion() : usuario.getLogin();
		accion("Comprar en tienda", this::tienda);
		accion("Comprar en cafetería", this::cafeteria);
		accion("Consultar puntos y bonos", () -> mostrar("Puntos: " + comercio.getPuntosFidelidad(comprador)
				+ "\nBonos disponibles (%): " + comercio.getBonos(comprador)));
	}

	private void tienda() {
		ArticuloTienda articulo = elegir("Artículo", comercio.getArticulos(),
				a -> a.getNombre() + " · $" + a.getPrecio() + " · " + a.getCantidadDisponible(comercio.getUbicacionTienda()));
		String[] campos = formulario("Compra en tienda", "Cantidad", "Puntos a redimir (vacío = 0)",
				"Bono disponible % (vacío = 0)", "Código de empleado (opcional)");
		VentaTienda venta = new VentaTienda(LocalDate.now(), comprador, usuario instanceof Socio);
		if (!venta.agregarArticulo(articulo, entero(campos[0], 1, Integer.MAX_VALUE))) {
			throw new IllegalArgumentException("Cantidad de artículo inválida.");
		}
		if (!campos[3].isEmpty()) venta.setCodigoDescuentoUsado(campos[3]);
		else if (usuario instanceof Empleado && confirmar("¿Aplicar el código de empleado?")) {
			venta.setCodigoDescuentoUsado(((Empleado) usuario).getCodigoDescuento());
		}
		boolean aceptada = comercio.registrarVentaTienda(venta, opcional(campos[1]), opcional(campos[2]));
		verificar(aceptada, "Compra registrada. Total: $" + venta.getTotal(),
				"Compra rechazada. Revisa existencias, descuentos, bonos y puntos.");
	}

	private void cafeteria() {
		ProductoCafeteria producto = elegir("Producto", comercio.getProductosCafeteria(),
				p -> p.getNombre() + " · $" + p.getPrecio() + " · " + p.getCantidadDisponible());
		String[] campos = formulario("Compra en cafetería", "Cantidad", "Puntos a redimir (vacío = 0)",
				"Bono disponible % (vacío = 0)");
		VentaCafeteria venta = new VentaCafeteria(LocalDate.now(), comprador, usuario instanceof Socio);
		boolean revisados = confirmar("¿Revisaste los alérgenos?");
		boolean restringida = confirmar("¿Vas a ingresar a una instalación restringida?");
		if (!venta.agregarProducto(producto, entero(campos[0], 1, Integer.MAX_VALUE), revisados, restringida)) {
			throw new IllegalArgumentException("Revisa alérgenos, existencias y restricciones.");
		}
		boolean aceptada = comercio.registrarVentaCafeteria(venta, opcional(campos[1]), opcional(campos[2]));
		verificar(aceptada, "Compra registrada. Total: $" + venta.getTotal(), "Compra rechazada. Revisa bono y puntos.");
	}

	private int opcional(String dato) {
		return dato.isEmpty() ? 0 : entero(dato, 0, Integer.MAX_VALUE);
	}
}
