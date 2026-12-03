# Registro de uso de IAG

Jerónimo Barrero Mejía · DPOO · Proyectos 1, 2 y 3

## Herramienta

Usé **Claude** (Anthropic), para entender los enunciados, organizar mi parte, revisar lo que yo escribía y preparar las sustentaciones. Cuando el nivel de la entrega lo permitía, también la usé para generar código de estructura, configuración y datos de prueba. Eclipse y JUnit fueron las herramientas de ejecución y pruebas.

## Proyecto 1

**Entrega 1 (Nivel 2).** Usé Claude para ubicar en el enunciado lo que pedía mi parte (restricciones y trazabilidad), para que me explicara conceptos y para que me señalara huecos en lo que yo escribía, sin redactarlo. Nada de lo que generó entró al documento. También la usé para preparar la sustentación: me hizo la presentación, un guion de cada diapositiva y una guía de estudio. El profesor permitió la presentación como apoyo opcional y no calificado.

**Entrega 2 (Nivel 3).** El detalle está en el anexo que entregamos con esa entrega, `Entrega2/docs/ANEXO-ENTREGA2.docx`, en el repositorio del Proyecto 1. En resumen:

- **Generado con la herramienta:** la estructura de mis clases de `modelo.equipos` y `modelo.competencias` a partir del UML (atributos, constructores, getters, setters, `toString` y Javadoc), la configuración del proyecto de Eclipse, `ProgramaPrueba2` a partir de mi especificación, el formato de salida de `ProgramaPrueba1` y un `Socio` provisional para poder compilar.
- **Escrito por mí:** los métodos con reglas de dominio, como `admiteEdad`, `tieneCupo`, `camisetaDisponible`, `generaSuspension`, `puedeJugarse`, `procesarPartido` y el orden de `getFilasOrdenadas`, y los escenarios de los programas de prueba.
- **Depuración:** cuando escribí `||` en vez de `&&` en `admiteEdad`, me mostró un contraejemplo y yo lo corregí. Al revisar el trabajo terminado encontró y corrigió dos errores de límites: `admiteEdad` excluía la edad máxima y `generaSuspension` usaba `==` en vez de `>=`.

## Proyecto 2 (Nivel 3)

Mi parte fueron las pruebas JUnit, los datos de prueba y el documento de historias de usuario.

- **Generado con la herramienta:** la configuración de JUnit en Eclipse (con una corrección del `.classpath`), `DatosPrueba` y `GeneradorDatosIniciales` con el `club.json` inicial, la prueba de plantilla `AccesoTest`, los esqueletos vacíos de las demás clases de prueba (nombre y descripción de cada caso) y la estructura del documento de historias, con las fichas en blanco.
- **Escrito por mí:** el contenido de las pruebas, menos `AccesoTest`, las historias de usuario y el README.
- **Torneos:** no la usé. Cuando Tomas subió las clases de torneos le pedí activar esas pruebas, y no las escribió porque los torneos eran la funcionalidad crítica y el Nivel 3 no lo permitía.
- **Apoyo:** revisiones de mi avance frente al enunciado, mensajes para el grupo, abrir el proyecto en Eclipse y subir mi parte a GitHub.

## Proyecto 3

Usé Claude el 3 de diciembre, día de la sustentación, sin cambiar el código.

- **Revisión del proyecto:** compiló el proyecto, corrió las 112 pruebas y revisó mi código de equipos y competencias contra las reglas. Encontró que la suspensión por tarjetas no se levanta después de cumplir la fecha. No lo corregimos en el repositorio.
- **Presentación de la sustentación:** hizo la presentación de 14 diapositivas que compara P1, P2 y P3, con el guion de cada una en las notas.
- **Repaso personal:** el guion de mis diapositivas y una página de repaso con mi código explicado, ejercicios y preguntas probables. Es material de estudio y no se entrega.
- **Documento de diseño y UML:** revisó el documento de diseño y el UML contra el código, y sugirió agregar limitaciones y este uso de IA.
- **Coordinación:** mensajes para el grupo y el borrador de este registro, armado a partir de mis chats. Yo lo revisé y lo corregí.

## Cómo verifiqué

- **P1 y P2:** compilando en Eclipse y corriendo los programas de prueba y las pruebas JUnit. En P2 quedaron 79 pruebas en verde al entregar.
- **P3:** se compiló el proyecto, se corrieron las 112 pruebas y las cifras de las diapositivas se compararon con el código y el README. Yo revisé la presentación y ensayé mi parte antes de la sustentación.

## Prompts principales

Copiados de los chats y de los anexos anteriores, con su redacción original. Varios fueron dictados por voz. «(…)» marca un fragmento.

| Proyecto | Fecha | Prompt | Para qué |
|---|---|---|---|
| P1 · E1 | 21-sep | «bueno instruyeme empezemos con lo primer. restricciones. que tengo que hacer» | Organizar mi parte |
| P1 · E1 | 23-sep | «Claude, hazme una presentación eh, acerca para poder presentar mañana. Es una, tiene que ser una presentación de cinco minutos. (…)» | Presentación de la sustentación |
| P1 · E1 | 24-sep | «dame un guion y explcame cada slide por aca y mas o menos que decir» | Guion de la sustentación |
| P1 · E2 | 18-oct | «necesito hacer la entrega dos divide el trabajo en tres integrantes de manera equitativa y eficiente» | Reparto. El registro completo está en `ANEXO-ENTREGA2.docx` |
| P1 · E2 | 18-oct | «Puedes crear los siguientes archivos con getters y setters: (Categoria, Deporte, Equipo, EstadisticaBaloncesto, EstadisticaFutbol, EstadisticaPartido, EstadisticaVoleibol, JugadorEquipo y Partido)» | Estructura de mis clases |
| P1 · E2 | 19-oct | Especificación de `ProgramaPrueba2`, completa en `ANEXO-ENTREGA2.docx` | `ProgramaPrueba2` |
| P2 | 8-nov | «(…) dame un documento con exactamente que tengo que hacer y como hacerlo. » | Guía para trabajar |
| P2 | 9-nov | «ya hice todo revisa que o que» | Revisión de mi avance |
| P2 | 9-nov | «Puedes mandar push a GitHub para que ellos puedan ver mi trabajo. (…)» | Subir mi parte |
| P2 | 9-nov | Pegué el mensaje de Tomas: «Ya puedes activar las 11 primeras pruebas de TorneosTest» | Pruebas de torneos  |
| P2 | 9-nov | «(…) hazle un docs y la documentacion.» y «mira hice este documento de diseño que tal me quedo. me puedes ayudar a mejoralo para la entregga. las ideas estan un tris mal escrita» | Documento de diseño |
| P3 | 3-dic | «has todas las diapositivas y todo lo mio y revisa que o que y tambien has los artefactos para explicarme y el script de mis diapositivas y la divisiobn de los slides» | Presentación, guion, repaso y revisión |
| P3 | 3-dic | Adjunté el documento de diseño de Tomas y una captura del chat | Revisar el documento y el UML |
| P3 | 3-dic | «resumeme que pedi de ayuda en p2» | Preparar este registro |
| P3 | 3-dic | «(…) haz un borrador del anexo de ella con lo que hizo Luis para añadir nuestra parte en ese anexo de ella (…)». «Ella» es «IA», por el dictado | Borrador de este registro |
