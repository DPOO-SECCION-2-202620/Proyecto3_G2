# Club Deportivo Séneca · Proyecto 3

Swing reúne los paneles de administración, socio, empleado y participantes externos. Reportes incluye resultados, ingresos netos de cinco días, asistencia semanal y ocupación de torneos. Los bocetos editables están en [EntregaUnica/bocetos](EntregaUnica/bocetos).

## Demo en Eclipse

1. Importa **EntregaUnica** con **File → Import → General → Existing Projects into Workspace**.
2. En **Package Explorer**, ejecuta **GeneradorDemoSwing** con **Run As → Java Application**. Crea **datos/club-demo-trabajo.json** con fechas nuevas para las inscripciones. Si no aparece en Eclipse, refresca el proyecto con **F5**. El archivo **datos/club-demo.json** es la muestra incluida.
3. Ejecuta **AplicacionClub** con **Run As → Java Application**. En **Abrir archivo de datos…**, elige **datos/club-demo-trabajo.json**. **Guardar** y **Cerrar sesión** escriben en el archivo seleccionado.

| Rol | Usuario | Clave |
|---|---|---|
| Administrador | admin | admin123 |
| Socio | socio | socio123 |
| Entrenador | entrenador | ent123 |
| Fisioterapeuta | fisioterapeuta | fis123 |
| Estudiante | estudiante | demo123 |
| Externo | externo | demo123 |

### Recorrido

- **Admin → Reportes.** En Resultados, selecciona *Seneca Futbol Mayores A*, temporada **2026**, origen **TODOS**. Deben verse **2 victorias, 1 derrota y 1 empate**. En Ingresos usa **2026-11-01**. En Asistencia, el mismo equipo muestra **3, 2 y 1 asistencias** en tres semanas. En Ocupación, filtra por *Tenis* y *INSCRIPCIONES* para ver **1 cupo ocupado y 7 libres**. Pulsa **Aplicar filtros** después de cambiar campos.
- **Entrenador → Torneos.** En **Copa de fútbol**, inscribe *Seneca Futbol Mayores A*. Administración puede cambiar el responsable en **Asignar entrenador**. El entrenador asignado es quien puede inscribir o retirar al equipo.
- **Admin → Torneos.** Abre **Copa competitiva en curso**, registra **2–0**, finaliza y registra el pago. El premio esperado es **$42.000**.
- **Socio → Compras.** Consulta el bono del **15 %** y úsalo en una compra de tienda o cafetería. Cierra sesión y vuelve a entrar para comprobar que quedó consumido.
- **Externo → Torneos.** Inscríbete en **Abierto de tenis**. Guarda, vuelve al administrador y comprueba que el torneo muestra la inscripción y conserva su historial. Para repetir, vuelve a ejecutar el generador.

## Pruebas

En Eclipse, selecciona la carpeta **test** y elige **Run As → JUnit Test**. Incluye pruebas de P2, torneos, asignación del entrenador, reapertura de datos y actualización de las cuatro gráficas al aplicar filtros.
