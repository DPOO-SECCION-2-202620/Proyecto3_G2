# Documento de diseño · Club Deportivo Séneca

Proyecto 3 · Grupo 2 · ISIS-1226 Diseño y Programación Orientada a Objetos

## 1. Propósito y alcance

Este documento presenta el diseño del sistema del Club Deportivo Séneca al cierre del Proyecto 3. En esta entrega la interfaz de consola se reemplaza por una interfaz gráfica construida con Swing, se agregan visualizaciones dinámicas de los datos deportivos y financieros, y se revisa el diseño del Proyecto 2 con base en la devolución recibida. Todos los requerimientos funcionales de las entregas anteriores siguen soportados.

El documento explica cómo está organizado el sistema, qué decisiones de diseño se tomaron y por qué, cómo evolucionó el diseño entre los Proyectos 1, 2 y 3, y cómo se verificó la implementación.

## 2. Cómo leer los diagramas

Todos los diagramas están en [Proyecto3-UML.drawio](Proyecto3-UML.drawio), que se abre en diagrams.net. Cada página responde a uno de los elementos que pide el enunciado.

| Elemento exigido | Página del archivo |
|---|---|
| Diagrama de clases de alto nivel con todas las clases del sistema y sus relaciones | **01 Sistema y dominio** |
| Diagrama de clases de alto nivel de la interfaz y su relación con el dominio | **02 Interfaz Swing** |
| Diagrama de clases detallado con atributos y métodos, de la interfaz y del dominio | Páginas **03 a 17**, una por paquete |
| Diagramas de secuencia | **S1** acceso y guardado, **S2** inscripción a torneo y pago, **S3** compra con bono, **S4** consulta de gráficas y dibujo |

Los [bocetos editables](../bocetos) muestran el diseño preliminar de la interfaz: la pantalla de acceso, los paneles por rol, las gráficas y los casos que se usaron para decidir cómo presentar intervalos, límites y estados vacíos.

## 3. Arquitectura general

El sistema se organiza en cinco paquetes con responsabilidades separadas.

| Paquete | Responsabilidad |
|---|---|
| `modelo` y sus subpaquetes | Reglas del negocio: usuarios, equipos, academias, entrenamiento, competencias, torneos, administración y ventas. `Club` mantiene el estado y coordina las operaciones que cruzan paquetes. |
| `modelo.reportes` | Cálculo de las series que alimentan las gráficas, a partir del `Club` cargado. |
| `interfaz` | Interfaz gráfica en Swing: ventana principal, paneles por rol y componente de dibujo de las gráficas. |
| `persistencia` | Lectura y escritura del estado completo en JSON con Gson. |
| `consola` | Programas de consola de las entregas anteriores, que se conservan para comprobar que no hubo regresiones. |

La regla principal es que **la interfaz no contiene reglas del negocio**. Los paneles recogen la selección del usuario, llaman al modelo y muestran el resultado. Toda validación, por ejemplo cupos, turnos, bonos o marcadores, vive en el modelo. Gracias a esto, la interfaz de consola y la interfaz Swing usan exactamente las mismas reglas, y las pruebas automáticas cubren el comportamiento sin depender de la pantalla.

## 4. Diseño de la interfaz gráfica

### 4.1 Del boceto a la implementación

Antes de programar se dibujaron los bocetos de la carpeta `bocetos`. A partir de ellos se definieron tres decisiones que guiaron la implementación:

- Una sola ventana que cambia de contenido, primero el acceso y luego la sesión, en lugar de varias ventanas abiertas a la vez.
- Pestañas por área de trabajo, para que cada persona encuentre primero sus operaciones.
- Un patrón común para todas las acciones: botón, diálogo de selección o formulario, y un área de texto con el resultado.

### 4.2 Clases de la interfaz

| Clase | Responsabilidad |
|---|---|
| `AplicacionClub` | Ventana principal. Muestra el acceso, autentica contra `Club`, arma las pestañas según el rol y guarda al cerrar sesión o al cerrar la ventana. |
| `PanelAcciones` | Clase base de los paneles de operaciones. Ofrece los métodos comunes `accion`, `elegir`, `formulario`, `verificar` y `mostrar`, y traduce las excepciones del modelo en mensajes para el usuario. |
| `PanelAdministrador` | Equipos, entrenadores, disciplinas, inventario, turnos, sugerencias y reporte de ventas. |
| `PanelSocio` | Consulta de equipos, inscripción a equipos y disciplinas, reservas. |
| `PanelEmpleado` | Jugadores habilitados, entrenamientos, asistencia, turnos y sugerencias. |
| `PanelCompetencias` | Ligas, rivales, partidos oficiales y partidos del club. |
| `PanelCompras` | Compras en tienda y cafetería, puntos de fidelidad y bonos. |
| `PanelTorneos` | Creación, inscripción, retiro, inicio, marcadores, cierre y pago de premios de los torneos internos. |
| `PanelReportes` | Pestañas de gráficas con sus filtros. |
| `Grafica` | Componente que dibuja con Java2D el pastel, las barras, las líneas y la gráfica de ocupación. |

### 4.3 Pestañas según el rol

`AplicacionClub.paneles(club, usuario)` decide qué pestañas se muestran usando la jerarquía de `Usuario`:

| Rol | Pestañas |
|---|---|
| Administrador | Administración, Competencias, Reportes y Torneos |
| Socio | Socio, Compras y Torneos |
| Entrenador | Empleado, Partidos del club, Compras y Torneos |
| Fisioterapeuta | Empleado, Compras y Torneos |
| Estudiante o externo | Torneos |

### 4.4 Justificación de `PanelAcciones`

Las entregas anteriores tenían cerca de cincuenta operaciones de consola. Si cada una se construyera con su propia ventana, la interfaz tendría cientos de líneas repetidas para crear campos, validar números y mostrar errores. `PanelAcciones` concentra ese trabajo:

- `elegir(...)` muestra una lista desplegable y devuelve el objeto del modelo elegido.
- `formulario(...)` muestra campos de texto y devuelve los valores escritos.
- `verificar(...)` muestra el mensaje de éxito o lanza el de rechazo según la respuesta del modelo.
- Si el usuario cancela, se lanza `CancellationException` y la acción termina sin mostrar error.
- Si el modelo lanza `IllegalArgumentException`, su mensaje se muestra en el área de resultados.

Así, cada panel concreto solo describe **qué** pide y **qué** método del modelo llama. Esto cumple el pedido del Proyecto 2 de evitar clases de interfaz complejas con miles de líneas de validación, y hace que agregar una operación nueva sea sencillo.

### 4.5 Ciclo de la sesión y guardado

1. Al iniciar, se elige el archivo de datos y se escribe el usuario y la contraseña.
2. `PersistenciaClub` carga el `Club` y `Club.autenticar` valida las credenciales.
3. Se muestran las pestañas del rol.
4. Los cambios quedan en memoria mientras se trabaja.
5. Al pulsar **Guardar**, **Cerrar sesión** o cerrar la ventana, se escribe el JSON. Si el guardado falla, la sesión no se cierra, para no perder cambios.

Así se cumple la regla de las entregas anteriores: los datos se cargan automáticamente de archivos predeterminados y se persisten al terminar, sin pedir el nombre del archivo en cada operación.

## 5. Visualizaciones

### 5.1 Separación entre cálculo y dibujo

Las gráficas se dividen en tres responsabilidades:

| Clase | Responsabilidad |
|---|---|
| `ReportesClub` | Calcula las series a partir del `Club` cargado. No sabe nada de Swing. |
| `PanelReportes` | Arma los filtros de cada pestaña y, al pulsar **Aplicar filtros**, pide la serie y la entrega a la gráfica. |
| `Grafica` | Recibe etiquetas y valores y los dibuja. No sabe de dónde vienen los datos. |

Con esta separación, las gráficas siempre se generan con la información dinámica del sistema, como exige el enunciado, y los cálculos se pueden probar con JUnit sin abrir ventanas. Junto a cada dibujo se muestran los valores en texto, para que el administrador pueda comparar las cifras exactas.

### 5.2 Gráficas implementadas

| Requisito del enunciado | Pestaña | Método de `ReportesClub` | Filtros |
|---|---|---|---|
| Pastel con victorias, derrotas y empates de un equipo en la temporada | Resultados | `resultados(equipo, temporada, origen)` | Equipo, temporada y origen del resultado: partidos del club, competencias externas o torneos internos |
| Barras con los ingresos de tienda, cafetería y mensualidades en 5 días, sin impuestos | Ingresos | `ingresosCincoDias(inicio)` | Fecha de inicio. El rango es de 5 días inclusivos |
| Líneas con la asistencia a entrenamientos de un equipo durante varias semanas | Asistencia | `asistenciaSemanal(equipo, inicio, fin)` | Equipo, fecha inicial y fecha final |
| Gráfica complementaria | Ocupación | `ocupacion(disciplina, estado, inicio, fin)` | Disciplina, estado del torneo y fechas |

**Ingresos sin impuestos.** `ReportesClub` llama a `AdministracionComercial.resumirVentas(inicio, inicio + 4 días, true)`. El último parámetro indica que a cada venta se le resta su impuesto antes de sumarla.

**Semanas sin datos en la asistencia.** Se diferencia una semana sin registros de una semana con asistencia cero. La primera deja un corte en la línea y la segunda aparece como un punto en cero, para no confundir falta de información con ausencia real.

**Justificación de la gráfica complementaria.** Las gráficas base muestran resultados, dinero y asistencia, pero ninguna responde si los torneos internos se están aprovechando. La gráfica de ocupación compara cupos ocupados y libres por estado del torneo. Esto ayuda a la administración a detectar capacidad sobrante y decidir si abre menos cupos o promociona más un torneo, que fue la motivación original de crear torneos internos.

### 5.3 Por qué Java2D y no una librería externa

Se evaluaron tres opciones:

| Opción | Ventaja | Desventaja |
|---|---|---|
| JavaFX | Gráficas listas | El enunciado advierte problemas de hilos al combinarlo con Swing |
| Librería compatible con Swing, como JFreeChart o XChart | Menos código de dibujo | Dependencia adicional que hay que configurar en cada equipo |
| Java2D, incluido en Java | Sin dependencias y con control total del dibujo y de los estados vacíos | Más código propio |

Se eligió **Java2D** porque las cuatro gráficas son sencillas, el proyecto ya dependía solo de Gson y era importante controlar cómo se ven los casos sin datos. `Grafica` concentra todo el dibujo en un solo componente de unas 150 líneas.

## 6. Cambios en el dominio para esta entrega

### 6.1 Rediseño de los torneos internos

La devolución del Proyecto 2 señaló que los torneos no estaban conectados con las consolas y que sus pruebas de integración estaban vacías. Al conectarlos con la interfaz, el diseño se simplificó:

| Proyecto 2 | Proyecto 3 | Motivo del cambio |
|---|---|---|
| Clase abstracta `Torneo` con subclases `TorneoRecreativo` y `TorneoCompetitivo` | Una sola clase `Torneo` con `tarifa` y `porcentajeBono` | Las dos subclases solo cambiaban el cobro y el premio. Con un atributo se evita la herencia, y la persistencia ya no necesita un adaptador polimórfico |
| `ParticipanteTorneo` con tipo y vinculación | `InscripcionTorneo` | Representa la inscripción concreta: nombre, integrantes, tarifa pagada y si usó cupo preferencial |
| Estado calculado con las fechas | `EstadoTorneo` almacenado, con fechas de apertura, cierre y límite preferencial | Permite iniciar y finalizar el torneo explícitamente desde la interfaz |
| Ganador elegido al finalizar | `PosicionTorneo` y encuentros todos contra todos | El ganador sale de la tabla de posiciones, ordenada por puntos y diferencia |
| Reglas repartidas en `Club` | `TorneosClub` | Coordina cuentas, turnos y entrenador asignado sin llenar `Club` de métodos de torneos |
| `BonoDescuento` guardado en `Socio` | Porcentajes de bono por documento en `AdministracionComercial` | El bono se aplica en el mismo lugar donde se registran las ventas, y funciona para cualquier comprador |

Las reglas del Proyecto 2 se conservan: el 20 % de cupos preferenciales redondeado hacia arriba, la liberación en la fecha límite, la exclusión de empleados con turno, la tarifa cero para empleados en torneos competitivos, el premio del 70 % del recaudo, el pago registrado por un administrador y el bono de un solo uso que no se acumula con otros descuentos.

### 6.2 Otros cambios

- **Entrenador asignado a cada equipo.** El equipo guarda el login de su entrenador. Solo ese entrenador puede inscribir el equipo en un torneo, y la asignación se cambia desde Administración.
- **Cobertura de turnos.** Al aprobar un cambio de turno se vuelve a validar que no haya cruces y que en todo el horario de atención haya dos entrenadores distintos y un fisioterapeuta.
- **`ResumenVentas`.** Agrupa los ingresos por tienda, cafetería y mensualidades, para la gráfica de barras y el reporte de ventas.

## 7. Persistencia

- `PersistenciaClub` usa Gson con adaptadores para `LocalDate` y `LocalTime`, y adaptadores polimórficos para `Usuario`, `Competencia`, `EstadisticaPartido`, `ProductoCafeteria` y `Venta`. Cada objeto se guarda con un campo `tipo` que indica su clase concreta.
- Al cargar, `Club.reconstruirRelaciones()` vuelve a enlazar las referencias que el JSON no guarda como objetos compartidos, por ejemplo una reserva con su instalación y su titular.
- **Guardado seguro.** Se escribe primero un archivo temporal y luego se reemplaza el JSON. Si el programa falla a mitad del guardado, el archivo anterior no se daña.
- `datos/club.json` contiene los datos de trabajo. `datos/club-demo.json` lo genera `DemoSwing` para la demostración y no se sube al repositorio.

## 8. Decisiones clave

| Decisión | Alternativa descartada | Justificación |
|---|---|---|
| Ninguna regla del negocio en la interfaz | Validar en los paneles | Las reglas quedan en un solo lugar, la consola y Swing se comportan igual y las pruebas no dependen de la pantalla |
| `PanelAcciones` como base de los paneles | Una ventana a medida por operación | Evita código repetido en cerca de cincuenta operaciones |
| Pestañas según la clase concreta del usuario | Un menú único con opciones deshabilitadas | Cada persona ve solo lo que puede hacer |
| Gráficas en Java2D | JavaFX o una librería externa | Sin dependencias ni problemas de hilos, con control de los estados vacíos |
| `ReportesClub` separado de `Grafica` | Calcular dentro del panel | Los cálculos se prueban con JUnit y el dibujo se puede cambiar sin tocar los datos |
| Una sola clase `Torneo` | Herencia recreativo y competitivo | Las diferencias eran solo de valores, y se simplifica la persistencia |
| Guardado con archivo temporal | Escribir directo sobre el JSON | Protege los datos si el guardado falla |
| Conservar las consolas | Borrarlas | Permiten comprobar que las reglas no cambiaron al pasar a Swing |

## 9. Evolución entre entregas

| Entrega | Qué se construyó | Decisiones principales |
|---|---|---|
| **Proyecto 1** | Modelo del dominio del club y programas de demostración: usuarios, equipos, academias, entrenamiento, competencias, administración y ventas | Separar el modelo por paquetes según el área del club |
| **Proyecto 2** | Acceso por tipo de usuario en consola, historias de usuario, pruebas JUnit, torneos internos y persistencia en JSON | Herencia para usuarios y torneos, y adaptadores polimórficos en la persistencia |
| **Proyecto 3** | Interfaz Swing por roles, cuatro gráficas con filtros, rediseño de torneos, demo reproducible y más pruebas | Interfaz sin reglas, plantilla común de paneles, separación entre cálculo y dibujo, y simplificación de torneos |

## 10. Estrategia de pruebas

La suite tiene **112 pruebas JUnit 5** en la carpeta `test`. En la última verificación, del 3 de diciembre de 2026, pasaron las 112, sin errores ni fallos.

| Tipo | Clases | Pruebas |
|---|---|---|
| Unitarias del dominio | `VentasTest`, `CompetenciaLigaTest`, `TurnosTest`, `ReservaTest`, `PartidoTest` y `EquipoTest` | 29 |
| Integración por historias de usuario | `AdministradorTest`, `TorneosTest`, `EmpleadoTest`, `SocioTest` y `AccesoTest` | 67 |
| Casos límite | `CasosLimiteTest` | 12 |
| Reportes de la interfaz | `ReportesSwingTest` | 4 |

- Las pruebas de integración siguen los criterios Dado, Cuando y Entonces de las historias de usuario.
- `CasosLimiteTest` revisa situaciones extremas, como cruces de turno posteriores y huecos de cobertura menores a un minuto.
- `ReportesSwingTest` verifica que las series se calculen con datos guardados y vueltos a abrir desde el JSON, que los filtros disparen el cálculo, que el dibujo funcione sin resultados y que se distinga una semana ausente de una semana con cero.
- No se prueban con JUnit los clics de la interfaz. Para eso se usan los **seis recorridos de demostración** del [README](../../README.md), que se ejecutan con `DemoSwing` y también se verificaron el 3 de diciembre de 2026.

## 11. Trazabilidad

| Requisito | Clases y evidencia |
|---|---|
| HU-ENT-02 · Jugadores habilitados | `Equipo`, `JugadorEquipo`, `Club` y `PanelEmpleado`. Recorrido 3 de la demo. |
| HU-ADM-01 · Trasladar inventario | `AdministracionComercial`, `ArticuloTienda`, `Existencia` y `PanelAdministrador`. Recorrido 1 de la demo. |
| HU-ADM-02 · Aprobar cambio de turno | `AdministracionComercial`, `Turno` y `SolicitudCambioTurno`. Recorrido 1 de la demo y `CasosLimiteTest`. |
| Torneos internos, HU-TOR | `PanelTorneos`, `TorneosClub`, `Torneo`, `InscripcionTorneo`, `EncuentroTorneo` y `PosicionTorneo`. `TorneosTest` y recorridos 3, 4 y 6. |
| Bono de un solo uso | `AdministracionComercial` y `PanelCompras`. Recorrido 5. |
| Gráficas del Proyecto 3 | `ReportesClub`, `PanelReportes` y `Grafica`. `ReportesSwingTest` y recorrido 2. |
| Ejecución | [README](../../README.md) y `DemoSwing`. El proyecto de Eclipse incluye `src`, `test`, JUnit 5 y Gson. |

## 12. Limitaciones conocidas

- Al trasladar inventario, el mensaje de rechazo es el mismo para "el destino ya tiene el artículo" y "no hay existencias suficientes".
- En la revisión de cambios de turno, la lista muestra el texto completo de cada solicitud y el diálogo puede quedar más ancho que la pantalla.
- La pestaña de Ingresos abre con la fecha actual. Si no hay ventas en esos 5 días, muestra "Sin datos" hasta que se cambie la fecha.
- Las gráficas se filtran por equipo, temporada, origen, fechas, disciplina y estado. Todavía no hay un filtro por jugador individual.

## 13. Uso de inteligencia artificial generativa

El uso de IAG durante los Proyectos 1, 2 y 3, con la colección de prompts, se documenta en el anexo [Anexo-IAG.md](Anexo-IAG.md), como exige el enunciado. En el Proyecto 3 se usó Codex para contrastar la devolución con las fuentes, proponer y aplicar cambios de código, preparar pruebas y bocetos, reconstruir el UML a partir del código y redactar material de repaso. Para el Proyecto 2 se usó Claude como guía paso a paso en la implementación de los torneos, su persistencia y sus diagramas. En todos los casos, el grupo verificó los resultados con compilación, pruebas JUnit, recorridos de demostración y revisión visual de las gráficas.
