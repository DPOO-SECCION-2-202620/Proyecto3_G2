# Diseño actualizado · Club Deportivo Séneca

Proyecto 3 · Grupo 2

## Cómo leer el diseño

Abre [Proyecto3-UML.drawio](Proyecto3-UML.drawio) en diagrams.net. **01 Sistema y dominio** ubica las clases de producción por paquete y muestra sus dependencias principales. **02 Interfaz Swing** relaciona la ventana, los paneles y sus dependencias del modelo. Las páginas de detalle incluyen atributos, constructores y métodos declarados, con su visibilidad. Las últimas cuatro páginas muestran secuencias de acceso y guardado, torneo, compra con bono y aplicación de filtros. Los [bocetos editables](../bocetos) muestran las pantallas por rol, las gráficas y las razones para presentar el intervalo, los límites y los estados.

## Evolución y responsabilidades

En P1 se construyeron el modelo del club y las demostraciones deportivas, administrativas y comerciales. P2 agregó el acceso por tipo de usuario en consola y modeló los torneos internos. La devolución de P2 identificó torneos sin conexión con las consolas y pruebas de integración vacías. P3 completó ese recorrido y añadió una interfaz de Swing, gráficas, una demo reproducible y pruebas con persistencia. Se conservaron los programas de consola para comprobar regresiones.

- **Modelo.** Club mantiene el estado y coordina las operaciones que cruzan paquetes. Equipo mantiene la nómina. TorneosClub consulta cuentas, turnos y entrenador asignado. Torneo valida estados y conserva inscripciones, encuentros y resultados. AdministracionComercial controla cambios de turno, ventas, inventarios, fidelidad y bonos.
- **Interfaz.** AplicacionClub autentica a través de Club y abre pestañas según el tipo concreto de Usuario. PanelAcciones comparte formularios y mensajes. Los paneles pasan las selecciones al modelo y muestran el resultado. En competencias, el modelo valida el marcador y actualiza la tabla. La interfaz recoge los dos números.
- **Persistencia.** Gson usa adaptadores para fechas y tipos concretos. Club recompone las referencias al cargar, por ejemplo, la reserva con su instalación y su titular. El guardado prepara un temporal y reemplaza el JSON al terminar. Cada sesión de demostración usa el archivo generado para ese fin.
- **Reportes.** ReportesClub calcula series desde el Club cargado. PanelReportes aplica filtros y Grafica dibuja con Java2D. Se conservan los conteos junto al dibujo para comparar las cifras. En asistencia, una semana sin registro deja un corte y una semana con asistencia cero aparece en el eje.

## Decisiones y reglas que conviene defender

- La separación por paneles permite que una persona encuentre primero sus operaciones. La decisión del rol usa la jerarquía Usuario → Empleado → Entrenador o Fisioterapeuta, además de Socio, Administrador y UsuarioExterno. La interfaz persiste a través de PersistenciaClub.
- Un entrenador dirige a los equipos que guardan su login. Una asignación se conserva en el JSON y se puede cambiar desde Administración. Un equipo de datos anteriores necesita asignación antes de inscribirse.
- Torneo fija la lista ordenada de inscritos al iniciar y genera encuentros todos contra todos. Se registran los resultados una sola vez. Las posiciones comparan puntos, diferencia y, si persiste el empate, se conserva el orden de inscripción. Los cupos reservados son el 20 % redondeado hacia arriba. La fecha límite determina cuándo se liberan.
- La aprobación de un turno vuelve a validar el cruce y comprueba dos entrenadores distintos y un fisioterapeuta durante el horario. Se verifica la apertura y cada fin de turno dentro de la jornada. Esos son los instantes en que puede bajar la cobertura.
- Las gráficas se producen al aplicar los filtros. El pastel trabaja por equipo, temporada y origen del resultado. Ingresos compara las tres categorías en cinco días inclusivos y resta los impuestos. Asistencia agrega por lunes y equipo. Ocupación compara cupos usados y libres por disciplina, estado y fechas para detectar capacidad sobrante.

## Trazabilidad para la entrega

| Requisito | Código y evidencia |
|---|---|
| HU-ENT-02 · Habilitados | Equipo, JugadorEquipo, Club y PanelEmpleado. Demo con fútbol en el mínimo y baloncesto bajo el mínimo después de excluir suspendidas. |
| HU-ADM-01 · Trasladar | AdministracionComercial, ArticuloTienda, Existencia y PanelAdministrador. Demo de stock insuficiente, destino ocupado y traslado exacto. |
| HU-ADM-02 · Aprobar turno | AdministracionComercial, Turno y SolicitudCambioTurno. Demo de aceptación y rechazo. CasosLimiteTest prueba cruces posteriores y huecos de menos de un minuto. |
| Torneos y premios | PanelTorneos, TorneosClub, Torneo, InscripcionTorneo y EncuentroTorneo. TorneosTest cubre los 16 casos recuperados de P2. La demo reproduce último cupo, duplicado, cierre prematuro y pago duplicado. |
| Gráficas de P3 | ReportesClub, PanelReportes y Grafica. ReportesSwingTest verifica series reabiertas del JSON, eventos de filtros, dibujo sin resultados y la diferencia entre una semana ausente y una con cero. |
| Datos y ejecución | [README](../../README.md) y DemoSwing. Eclipse incluye src, test, JUnit 5 y Gson. La suite final pasó 112 pruebas sin fallos ni omisiones. |

## Uso de IAG y validación del grupo

En este trabajo se usó Codex para contrastar la devolución y las fuentes disponibles, proponer y aplicar cambios de código, preparar pruebas y bocetos, reconstruir el UML a partir del código y redactar material de repaso. La comprobación incluyó compilación, JUnit, pruebas auxiliares, recorridos de consola y Swing y revisión visual de las gráficas. El grupo debe completar su registro de uso durante P1 y P2 y preparar la explicación individual de los métodos que va a defender.
