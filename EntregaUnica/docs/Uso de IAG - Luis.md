# Registro de uso de IAG

Luis Alejandro Rodríguez Arenas · DPOO · Proyectos 1, 2 y 3

## Herramienta

Usé **OpenAI Codex** para consultar dudas sobre Java, revisar código y documentos del proyecto y aplicar cambios que después se podían comprobar en Eclipse. Eclipse y JUnit fueron las herramientas de ejecución y pruebas.

## Proyecto 1

Usé IAG para adelantar tareas repetitivas del diseño y la implementación. Por ejemplo, generar getters, setters y constructores a partir de atributos ya definidos, y aplicar cambios de nombres y formato en varias clases. Son tareas que también se pueden hacer con scripts o con las herramientas de Eclipse. También la usé para probar formas de ordenar el UML inicial, agrupar clases relacionadas y mejorar la lectura de las relaciones.

## Proyecto 2

Usé IAG para revisar y mejorar los diagramas de flujo, ordenar los pasos de cada operación y hacer más claros los caminos de aceptación y rechazo. También le pedí ideas de casos para probar con JUnit y ayuda para escribir las primeras versiones de esas pruebas. Para cada caso le pedí datos ficticios parecidos a los del club, con los valores y estados necesarios para reproducirlo. Después revisé que las aserciones correspondieran a lo que pedía cada historia. También usé IAG para buscar casos de falla y depurar errores en Java.

## Proyecto 3

Usé IAG con más frecuencia al trabajar en la interfaz de **Swing**, que estaba aprendiendo. Le pedí ejemplos pequeños de cómo usar paneles, pestañas, formularios, eventos de botones y dibujo con Java2D. También la usé para iterar pantallas y gráficas, probar cambios en los filtros y mejorar la presentación de los bocetos finales. En los bocetos quedaron notas sobre decisiones concretas, como mostrar los valores debajo de las gráficas y distinguir una semana sin sesión de una con cero asistentes.

También usé IAG para actualizar el UML a partir del código y preparar casos de borde para la demo, como ocupar el último cupo de un torneo y rechazar una inscripción duplicada.

Otros usos que tuve en P3:

- **Revisión de la rúbrica.** Le pedí a Codex que comparara el enunciado y la devolución de P2 con el código. Eso ayudó a ubicar qué reglas faltaban y qué pruebas podían demostrar cada corrección.
- **Pruebas pendientes de P2.** Usé Codex para revisar los casos de torneos que estaban deshabilitados, completar sus aserciones y volver a correr la suite anterior para comprobar que los cambios no rompieran lo que ya funcionaba.
- **Guardado y reapertura.** Le pedí que ejecutara recorridos hasta cerrar la aplicación y volver a abrir el JSON. Por ejemplo, comprobamos que el bono consumido siguiera sin aparecer después de volver a ingresar.
- **Demo en Eclipse.** Usé Codex para reunir los escenarios en un solo generador que prepara el JSON y abre Swing. También le pedí que siguiera los pasos del README y comprobara los resultados.
- **Preparación de la sustentación.** Le pedí ejemplos del propio código para repasar qué objetos se crean al iniciar la demo, cómo funciona la herencia de los roles y qué método se llama al pulsar un botón.

## Organización, cambios grandes y documentación

En los tres proyectos usé IAG para pedir sugerencias de organización, ubicar clases o métodos que necesitaban explicación y hacer más consistentes los comentarios. La usé también para aplicar cambios repetidos en muchos archivos cuando un merge era grande o cuando tomábamos una decisión de diseño que afectaba varias clases. Eso incluyó ajustar nombres, firmas, imports y llamadas a métodos.

Para comprobar los resultados usé la compilación de Java, las pruebas JUnit y los recorridos de la aplicación. En P3 también se probaron las gráficas con datos guardados y rangos sin resultados.

## Ejemplos de prompts

Estos ejemplos están reconstruidos para mostrar el tipo de pedido que hice. La redacción puede variar respecto a los mensajes originales.

| Proyecto | Uso | Ejemplo |
|---|---|---|
| P1 | Código repetitivo | «Con los atributos que ya están en el UML, genera los getters, setters y constructores de estas clases. Conserva sus nombres y tipos». |
| P1 | UML inicial | «Reordena el diagrama para agrupar las clases relacionadas y reducir los cruces entre líneas. Conserva las relaciones definidas». |
| P2 | Diagramas de flujo | «Separa los pasos del usuario y del sistema. Muestra dónde se valida la entrada y qué pasa si la operación se rechaza». |
| P2 y P3 | Ideas, borradores y datos para JUnit | «Propón casos de JUnit para la historia de traslado de inventario, incluidos stock suficiente, stock insuficiente y destino ocupado. Escribe una primera versión de las pruebas y crea los datos ficticios para cada caso. Incluye aserciones para comparar el inventario antes y después». |
| P2 y P3 | Casos de falla y depuración | «Reproduce el error con el caso más pequeño. Dime en qué método cambia el estado y agrega una prueba para comprobar la corrección». |
| P3 | Aprender Swing e iterar pantallas | «Muéstrame un ejemplo pequeño con JFrame, JPanel y JTabbedPane. Conecta un botón a una operación del modelo y muestra el resultado en el panel». |
| P3 | Bocetos y gráficas | «Ajusta el boceto para que se vean los filtros y los valores debajo de la gráfica. Prueba cómo se muestra una semana sin sesión y otra con cero asistentes». |
| P3 | UML final | «Actualiza el UML a partir del código actual. Incluye herencia, interfaces, atributos y métodos, y separa el detalle por paquetes». |
| P1 a P3 | Organización, merges y cambios de diseño | «Identifica qué archivos dependen de esta firma. Aplica el cambio de forma consistente en imports, llamadas y pruebas. Compila para detectar referencias que quedaron pendientes». |
| P1 a P3 | Documentación del código | «Busca métodos cuya regla sea difícil de deducir al leerlos. Sugiere comentarios de una línea con // para explicar esa decisión». |
