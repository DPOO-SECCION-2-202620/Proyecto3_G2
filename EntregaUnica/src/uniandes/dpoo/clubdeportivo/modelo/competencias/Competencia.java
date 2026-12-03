package uniandes.dpoo.clubdeportivo.modelo.competencias;

import java.util.ArrayList;
import java.util.List;

import uniandes.dpoo.clubdeportivo.modelo.equipos.Categoria;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Deporte;
import uniandes.dpoo.clubdeportivo.modelo.equipos.Equipo;
import uniandes.dpoo.clubdeportivo.modelo.equipos.JugadorEquipo;

/**
 * Competencia externa en la que el club inscribe equipos (regla RD07). Es
 * abstracta porque el formato de juego cambia entre circuitos: el Torneo de los
 * Cerros se juega como liga y ASCUN por fases.
 */
public abstract class Competencia {

	private String nombre;
	private String entidadOrganizadora;
	private int temporada;
	private int nominaMinima;
	private Deporte deporte;
	private Categoria categoriaHabilitada;
	private List<Participante> participantes;
	private List<PartidoCompetencia> partidos;

	public Competencia(String nombre, String entidadOrganizadora, int temporada, int nominaMinima, Deporte deporte,
			Categoria categoriaHabilitada) {
		this.nombre = nombre;
		this.entidadOrganizadora = entidadOrganizadora;
		this.temporada = temporada;
		this.nominaMinima = nominaMinima;
		this.deporte = deporte;
		this.categoriaHabilitada = categoriaHabilitada;
		this.participantes = new ArrayList<Participante>();
		this.partidos = new ArrayList<PartidoCompetencia>();
	}

	/** Nombre del formato, para mostrarlo por consola. */
	public abstract String getFormato();

	/** Procesa un partido ya jugado segun el formato de la competencia. */
	public abstract void procesarPartido(PartidoCompetencia partido);

	/**
	 * Inscribe un equipo del club en la competencia.
	 *
	 * REGLA RD08: para inscribirse, el equipo debe cumplir los requisitos del
	 * circuito. Hay que verificar dos cosas antes de aceptarlo:
	 * 1. que la categoria del equipo sea la categoria habilitada de la competencia
	 * 2. que la nomina tenga al menos nominaMinima jugadores habilitados
	 *
	 * La nomina que se recibe es la lista de jugadores que el club inscribe;
	 * solo esos podran disputar los partidos oficiales. Recuerda que un jugador
	 * suspendido no cuenta como habilitado.
	 *
	 * Devuelve el Participante creado, o null si la inscripcion se rechaza.
	 */
	public Participante inscribirEquipo(Equipo equipo,List<JugadorEquipo> nomina)
	{
		if (equipo == null || nomina == null || equipo.getCategoria() == null || equipo.getDeporte() == null
				|| participantes.stream().anyMatch(p -> p.getEquipoClub() == equipo)
				|| !equipo.getCategoria().getNombre().equals(categoriaHabilitada.getNombre())) {
			return null;
		}


		if (equipo.getDeporte().getNombre().equals(deporte.getNombre()) == false)
		{
			return null;
		}
		int jugadoresHabilitados=0;

		List<JugadorEquipo> revisados = new ArrayList<JugadorEquipo>();
		for (JugadorEquipo jugador : nomina) {
			if (jugador == null || !equipo.getJugadores().contains(jugador) || revisados.contains(jugador)) return null;
			revisados.add(jugador);
			if (jugador.estaSuspendido() == false)
				jugadoresHabilitados++;
		}


		if(jugadoresHabilitados < nominaMinima) {
			return null;
		}

		Participante nuevo=new Participante(equipo.getNombre(),
				"Club Deportivo Seneca", equipo);
		participantes.add(nuevo);

		return nuevo;
	}

	/** Agrega un rival de otra institucion a la competencia. */
	public Participante inscribirRival(String nombre, String institucion) {
		Participante rival = new Participante(nombre, institucion, null);
		participantes.add(rival);
		return rival;
	}

	/** Programa un partido entre dos participantes ya inscritos. */
	public PartidoCompetencia programarPartido(PartidoCompetencia partido) {
		if (partido == null || partido.getFecha() == null || partido.getEscenario() == null
				|| partido.getEscenario().trim().isEmpty() || partido.getLocal() == partido.getVisitante()
				|| !participantes.contains(partido.getLocal()) || !participantes.contains(partido.getVisitante())
				|| partidos.contains(partido)) return null;
		partidos.add(partido);
		return partido;
	}

	public boolean registrarResultado(PartidoCompetencia partido, int local, int visitante) {
		if (partido == null || !partidos.contains(partido) || partido.isJugado()
				|| local < 0 || visitante < 0 || (local == visitante && !deporte.admiteEmpate())) {
			return false;
		}
		// Un resultado oficial se suma a la tabla una sola vez.
		partido.registrarResultado(local, visitante);
		procesarPartido(partido);
		return true;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getEntidadOrganizadora() {
		return entidadOrganizadora;
	}

	public void setEntidadOrganizadora(String entidadOrganizadora) {
		this.entidadOrganizadora = entidadOrganizadora;
	}

	public int getTemporada() {
		return temporada;
	}

	public void setTemporada(int temporada) {
		this.temporada = temporada;
	}

	public int getNominaMinima() {
		return nominaMinima;
	}

	public void setNominaMinima(int nominaMinima) {
		this.nominaMinima = nominaMinima;
	}

	public Deporte getDeporte() {
		return deporte;
	}

	public void setDeporte(Deporte deporte) {
		this.deporte = deporte;
	}

	public Categoria getCategoriaHabilitada() {
		return categoriaHabilitada;
	}

	public void setCategoriaHabilitada(Categoria categoriaHabilitada) {
		this.categoriaHabilitada = categoriaHabilitada;
	}

	public List<Participante> getParticipantes() {
		return participantes;
	}

	public List<PartidoCompetencia> getPartidos() {
		return partidos;
	}

	@Override
	public String toString() {
		return nombre + " " + temporada + " (" + entidadOrganizadora + ", " + deporte.getNombre() + ", "
				+ categoriaHabilitada.getNombre() + ", " + getFormato() + ")";
	}
}
