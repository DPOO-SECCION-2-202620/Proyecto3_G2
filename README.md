# Club Deportivo Séneca · Proyecto 3

Swing tiene paneles por rol y cuatro gráficas con filtros. Los [bocetos editables](EntregaUnica/bocetos) muestran el acceso, los paneles y los reportes. Consulta también el [documento de diseño](EntregaUnica/docs/Diseno-P3.md) y el [UML](EntregaUnica/docs/Proyecto3-UML.drawio).

## Ejecutar la demo en Eclipse

1. Importa **EntregaUnica** con **File → Import → General → Existing Projects into Workspace**.
2. En **test → uniandes.dpoo.clubdeportivo.pruebas**, abre **DemoSwing.java** y elige **Run As → Java Application**. Genera **datos/club-demo.json** y abre Swing con ese archivo seleccionado.
3. Usa **Cerrar sesión** para guardar y cambiar de cuenta. Para reiniciar los datos de demo, cierra la ventana y ejecuta **DemoSwing** otra vez.

| Usuario | Contraseña | Rol |
|---|---|---|
| admin | admin123 | Administrador |
| entrenador | ent123 | Entrenador |
| externo | demo123 | Externo |
| socio | socio123 | Socio |

## Recorridos de demo

Haz los recorridos en orden. Pulsa **Aceptar** después de cada formulario o selector.

### 1. Administrador · Inventario y turnos

- **HU-ADM-01.** En **Administración → Trasladar inventario**, elige **Raqueta de tenis → Bodega → Tienda**, cantidad **1**. Se rechaza porque Tienda ya tiene unidades.
- Repite con **Conos demo → Bodega → Tienda**, cantidad **7**. Se rechaza porque Bodega solo tiene 6. Repite con **6**. En **Consultar inventario** deben quedar **Bodega: 0** y **Tienda: 6**.
- **HU-ADM-02.** En **Revisar cambios de turno**, intenta aprobar el cambio de **lrestrepo** del lunes de **10:00–14:00** a **08:00–12:00**. Queda **APROBADA**. Intenta aprobar después el de **entrenador**, de **06:00–14:00** a **08:00–14:00**. Queda **RECHAZADA** porque faltaría un entrenador entre las 06:00 y las 08:00. Abre de nuevo el selector para ver ambos estados.
- En **Torneos → Liberar cupos**, elige **Copa de fútbol**. Se rechaza porque la etapa preferencial sigue abierta.

### 2. Administrador · Gráficas

En **Reportes**, pulsa **Aplicar filtros** después de cada cambio.

| Pestaña | Filtros | Resultado esperado |
|---|---|---|
| Resultados | **Seneca Futbol Mayores A**, **2026**, **TODOS** | **2 victorias, 1 derrota y 1 empate**. Cambia a **2025** y debe aparecer **Sin datos**. |
| Ingresos | Inicio **2026-11-01** | Tienda **$50.000**, cafetería **$7.700** y mensualidades **$1.950.000**. Cambia el inicio a **2026-10-31**. El día 5 de noviembre sale de la ventana y mensualidades pasa a **$0**. |
| Asistencia | **Seneca Futbol Mayores A**, fechas iniciales | **3, 2 y 1** asistencias en tres semanas. Cambia al equipo **Seneca Futbol Mayores B** y debe aparecer **Sin datos**. |
| Ocupación | **Tenis**, **INSCRIPCIONES**, fechas iniciales | **1 ocupado y 1 libre**. Cambia el estado a **EN_CURSO** para ver **2 ocupados y 2 libres**. |

### 3. Entrenador · Habilitados e inscripción

- **HU-ENT-02.** En **Empleado → Revisar jugadores habilitados**, elige **Seneca Futbol Mayores B**. Debe mostrar **7/7 · cumple**, justo el mínimo. Luego elige **Seneca Baloncesto Mayores**. Debe mostrar **4/5 · no cumple** y listar a **Valentina Rojas** y **Camila Herrera** como suspendidas.
- En **Torneos → Inscribirme**, elige **Copa de fútbol → Seneca Futbol Mayores A**. Debe quedar **1/6**. Repite la inscripción del mismo equipo. Se rechaza y queda **1/6**.

### 4. Externo y socio · Último cupo

- Como **externo**, ve a **Torneos → Inscribirme → Abierto de tenis**. Debe quedar **2/2**. Repite la inscripción. Debe aparecer que ya estás inscrito. Cierra sesión.
- Como **socio**, intenta inscribirte al mismo torneo. Debe aparecer que está lleno. En **Consultar torneo**, verifica que sigue en **2/2**.

### 5. Socio · Bono de un solo uso

En **Compras → Comprar en tienda**, elige **Tubo de pelotas de tenis** en los tres intentos. Usa cantidad **1**, bono **15** y deja vacío el código.

1. Pon **1** en puntos a redimir. La compra se rechaza.
2. Deja los puntos vacíos. La compra se registra.
3. Cierra sesión, vuelve a ingresar como socio y repite el paso 2. Se rechaza. **Consultar puntos y bonos** muestra la lista de bonos vacía.

### 6. Administrador · Cierre y pago

En **Torneos**, elige **Copa competitiva en curso** para cada acción.

1. Pulsa **Finalizar torneo** antes de cargar el resultado. Se rechaza porque aún hay un encuentro pendiente.
2. En **Registrar marcador**, elige el encuentro pendiente e intenta **1–1**. Tenis exige un ganador. Repite con **2–0**.
3. Pulsa **Finalizar torneo** y luego **Registrar pago**. Debe quedar **FINALIZADO**, con un premio de **$42.000** y el pago registrado por **admin**. Repite **Registrar pago**. Se rechaza y conserva el registro anterior.

## Ejecutar las pruebas

En Eclipse, haz clic derecho en **test → Run As → JUnit Test**.
