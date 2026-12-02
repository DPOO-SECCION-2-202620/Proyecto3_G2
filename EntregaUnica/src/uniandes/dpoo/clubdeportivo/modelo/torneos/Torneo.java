package uniandes.dpoo.clubdeportivo.modelo.torneos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Torneo {

	private String nombre;
	private LocalDate fecha;
	private LocalDate aperturaInscripciones;
	private LocalDate cierreInscripciones;
	private LocalDate limitePreferencial;
	private List<String> historial = new ArrayList<String>();
	private String responsablePago;
	private LocalDate fechaPago;
	private String actividad;
	private String categoria;
	private boolean porEquipos;
	private boolean dobles;
	private int cupos;
	private int tarifa;
	private int porcentajeBono;
	private boolean cuposLiberados;
	private EstadoTorneo estado;
	private List<InscripcionTorneo> inscritos;
	private List<EncuentroTorneo> encuentros;

	// Una tarifa de cero identifica un torneo recreativo.
	public Torneo(String nombre, LocalDate fecha, String actividad, String categoria, boolean porEquipos,
			boolean dobles, int cupos, int tarifa, int porcentajeBono) {
		if (textoVacio(nombre) || fecha == null || textoVacio(actividad) || textoVacio(categoria)
				|| (porEquipos && dobles) || cupos < 2 || tarifa < 0 || porcentajeBono < 0
				|| porcentajeBono > 100 || (tarifa == 0 && porcentajeBono == 0)
				|| (tarifa > 0 && porcentajeBono > 0)) {
			throw new IllegalArgumentException("Revise los datos, cupos y premio del torneo.");
		}
		this.nombre = nombre.trim();
		this.fecha = fecha;
		this.actividad = actividad.trim();
		if (("Padel".equalsIgnoreCase(this.actividad) || "Pádel".equalsIgnoreCase(this.actividad))
				&& (porEquipos || dobles == false)) {
			throw new IllegalArgumentException("El padel se juega en dobles.");
		}
		this.categoria = categoria.trim();
		this.porEquipos = porEquipos;
		this.dobles = dobles;
		this.cupos = cupos;
		this.tarifa = tarifa;
		this.porcentajeBono = porcentajeBono;
		this.estado = EstadoTorneo.INSCRIPCIONES;
		this.inscritos = new ArrayList<InscripcionTorneo>();
		this.encuentros = new ArrayList<EncuentroTorneo>();
	}

	public Torneo(String nombre, LocalDate fecha, String actividad, String categoria, boolean porEquipos,
			boolean dobles, int cupos, int tarifa, int porcentajeBono, LocalDate apertura,
			LocalDate cierre, LocalDate limitePreferencial) {
		this(nombre, fecha, actividad, categoria, porEquipos, dobles, cupos, tarifa, porcentajeBono);
		if (apertura == null || cierre == null || limitePreferencial == null || cierre.isBefore(apertura)
				|| cierre.isAfter(fecha) || limitePreferencial.isBefore(apertura)
				|| limitePreferencial.isAfter(cierre)) {
			throw new IllegalArgumentException("Revise el intervalo de inscripcion y el limite preferencial.");
		}
		this.aperturaInscripciones = apertura;
		this.cierreInscripciones = cierre;
		this.limitePreferencial = limitePreferencial;
	}

	public LocalDate getAperturaInscripciones() { return aperturaInscripciones; }
	public LocalDate getCierreInscripciones() { return cierreInscripciones; }
	public LocalDate getLimitePreferencial() { return limitePreferencial; }

	public List<String> getHistorial() {
		return historial == null ? Collections.emptyList() : Collections.unmodifiableList(historial);
	}

	private void registrarEvento(LocalDate dia, String mensaje) {
		if (historial == null) historial = new ArrayList<String>();
		historial.add(dia + " - " + mensaje);
	}

	private void revisarPeriodo(LocalDate dia) {
		revisarInscripcionesAbiertas();
		if (dia == null || (aperturaInscripciones != null
				&& (dia.isBefore(aperturaInscripciones) || dia.isAfter(cierreInscripciones) || !dia.isBefore(fecha)))) {
			throw new IllegalArgumentException("La fecha esta fuera del periodo de inscripcion.");
		}
	}

	private boolean textoVacio(String texto) {
		return texto == null || texto.trim().isEmpty();
	}

	void inscribir(String nombre, List<String> integrantes, boolean preferencial, boolean empleado, LocalDate dia) {
		revisarPeriodo(dia);
		if (textoVacio(nombre) || integrantes == null || integrantes.isEmpty()
				|| (porEquipos == false && integrantes.size() != (dobles ? 2 : 1))
				|| (empleado && porEquipos)) {
			throw new IllegalArgumentException("La inscripcion no corresponde a la modalidad.");
		}

		List<String> unicos = new ArrayList<String>();
		for (String integrante : integrantes) {
			if (textoVacio(integrante) || unicos.contains(integrante)) {
				throw new IllegalArgumentException("Revise los integrantes de la inscripcion.");
			}
			unicos.add(integrante);
		}

		int regulares = 0;
		for (InscripcionTorneo inscripcion : inscritos) {
			if (porEquipos && inscripcion.getNombre().equalsIgnoreCase(nombre.trim())) {
				throw new IllegalArgumentException("Ya existe una inscripcion con ese nombre.");
			}
			if (Collections.disjoint(inscripcion.getIntegrantes(), integrantes) == false) {
				throw new IllegalArgumentException("Uno de los integrantes ya esta inscrito.");
			}
			if (inscripcion.esPreferencial() == false) regulares++;
		}

		if (inscritos.size() >= cupos) {
			throw new IllegalArgumentException("El torneo esta lleno.");
		}
		if (preferencial == false && estanLiberadosLosPreferenciales(dia) == false && regulares >= cupos - getCuposPreferenciales()) {
			throw new IllegalArgumentException("Solo quedan cupos preferenciales.");
		}

		int valor = tarifa;
		if (empleado) valor = 0;
		inscritos.add(new InscripcionTorneo(nombre.trim(), integrantes, preferencial, empleado, valor));
		registrarEvento(dia, "Inscripcion: " + nombre.trim());
	}

	public void retirar(InscripcionTorneo inscripcion) {
		retirar(inscripcion, LocalDate.now());
	}

	public void retirar(InscripcionTorneo inscripcion, LocalDate dia) {
		if (dia != null && estado != EstadoTorneo.INSCRIPCIONES && inscritos.contains(inscripcion)) {
			registrarEvento(dia, "Retiro rechazado: " + inscripcion.getNombre());
		}
		revisarPeriodo(dia);
		if (inscritos.remove(inscripcion) == false) {
			throw new IllegalArgumentException("La inscripcion no existe en este torneo.");
		}
		registrarEvento(dia, "Retiro: " + inscripcion.getNombre());
	}

	public void liberarCuposPreferenciales() {
		revisarInscripcionesAbiertas();
		if (limitePreferencial != null && !LocalDate.now().isAfter(limitePreferencial)) {
			throw new IllegalArgumentException("La etapa preferencial sigue abierta.");
		}
		cuposLiberados = true;
	}

	private void revisarInscripcionesAbiertas() {
		if (estado != EstadoTorneo.INSCRIPCIONES) {
			throw new IllegalArgumentException("Las inscripciones ya cerraron.");
		}
	}

	void iniciar() {
		revisarInscripcionesAbiertas();
		if (inscritos.size() < 2) {
			throw new IllegalArgumentException("Se necesitan al menos dos inscripciones.");
		}

		// Desde el inicio ya no cambia el orden de los inscritos.
		for (int i = 0; i < inscritos.size(); i++) {
			for (int j = i + 1; j < inscritos.size(); j++) {
				encuentros.add(new EncuentroTorneo(i, j));
			}
		}
		estado = EstadoTorneo.EN_CURSO;
	}

	public void registrarResultado(EncuentroTorneo encuentro, int local, int visitante) {
		if (estado != EstadoTorneo.EN_CURSO || encuentros.contains(encuentro) == false) {
			throw new IllegalArgumentException("El encuentro no esta programado en un torneo en curso.");
		}
		if (encuentro.estaJugado() || local < 0 || visitante < 0) {
			throw new IllegalArgumentException("Revise el marcador. Cada resultado se registra una sola vez.");
		}
		if (local == visitante && actividad.equalsIgnoreCase("Futbol") == false
				&& actividad.equalsIgnoreCase("Fútbol") == false) {
			throw new IllegalArgumentException("Este deporte necesita un ganador.");
		}
		encuentro.registrarResultado(local, visitante);
		registrarEvento(LocalDate.now(), inscritos.get(encuentro.getLocal()).getNombre() + " " + local
				+ " - " + visitante + " " + inscritos.get(encuentro.getVisitante()).getNombre());
	}

	void finalizar() {
		if (estado != EstadoTorneo.EN_CURSO) {
			throw new IllegalArgumentException("Solo se puede finalizar un torneo en curso.");
		}
		for (EncuentroTorneo encuentro : encuentros) {
			if (encuentro.estaJugado() == false) {
				throw new IllegalArgumentException("Todavia faltan resultados.");
			}
		}
		estado = EstadoTorneo.FINALIZADO;
	}

	public List<PosicionTorneo> getPosiciones() {
		List<PosicionTorneo> posiciones = new ArrayList<PosicionTorneo>();
		for (InscripcionTorneo inscripcion : inscritos) {
			posiciones.add(new PosicionTorneo(inscripcion));
		}
		for (EncuentroTorneo encuentro : encuentros) {
			if (encuentro.estaJugado()) {
				int local = encuentro.getMarcadorLocal();
				int visitante = encuentro.getMarcadorVisitante();
				posiciones.get(encuentro.getLocal()).sumarResultado(local, visitante);
				posiciones.get(encuentro.getVisitante()).sumarResultado(visitante, local);
			}
		}
		Collections.sort(posiciones);
		return posiciones;
	}

	public boolean estanLiberadosLosPreferenciales() {
		return estanLiberadosLosPreferenciales(LocalDate.now());
	}

	public boolean estanLiberadosLosPreferenciales(LocalDate dia) {
		return cuposLiberados || (limitePreferencial != null && dia.isAfter(limitePreferencial));
	}

	public int getCuposPreferenciales() {
		return 1 + (cupos - 1) / 5;
	}

	public long getTotalRecaudado() {
		long total = 0;
		for (InscripcionTorneo inscripcion : inscritos) {
			total += inscripcion.getTarifa();
		}
		return total;
	}

	public double getPremioEfectivo() {
		if (tarifa == 0 || estado != EstadoTorneo.FINALIZADO) return 0;
		if (getPosiciones().get(0).getInscripcion().esEmpleado()) return 0;
		return getTotalRecaudado() * 70 / 100.0;
	}

	void registrarPagoPremio(String responsable, LocalDate dia) {
		if (getPremioEfectivo() <= 0 || responsablePago != null) {
			throw new IllegalArgumentException("El premio no esta disponible para pago.");
		}
		responsablePago = responsable;
		fechaPago = dia;
		registrarEvento(dia, "Pago del premio registrado por " + responsable);
	}

	public String getResponsablePago() { return responsablePago; }
	public LocalDate getFechaPago() { return fechaPago; }

	public String getNombre() {
		return nombre;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public String getActividad() {
		return actividad;
	}

	public String getCategoria() {
		return categoria;
	}

	public boolean esPorEquipos() {
		return porEquipos;
	}

	public boolean esDobles() {
		return dobles;
	}

	public int getCupos() {
		return cupos;
	}

	public int getTarifa() {
		return tarifa;
	}

	public int getPorcentajeBono() {
		return porcentajeBono;
	}

	public EstadoTorneo getEstado() {
		return estado;
	}

	public List<InscripcionTorneo> getInscritos() {
		return Collections.unmodifiableList(inscritos);
	}

	public List<EncuentroTorneo> getEncuentros() {
		return Collections.unmodifiableList(encuentros);
	}

	@Override
	public String toString() {
		return nombre + " - " + actividad + " " + categoria + " - " + fecha + " - " + estado;
	}
}
