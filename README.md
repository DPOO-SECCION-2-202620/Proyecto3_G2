# Club Deportivo Séneca · Proyecto 3

Swing tiene paneles por rol y cuatro gráficas con filtros. Los [bocetos editables](EntregaUnica/bocetos) muestran el acceso, los paneles y los reportes.

## Ejecutar la demo en Eclipse

1. Importa **EntregaUnica** con **File → Import → General → Existing Projects into Workspace**.
2. En **test → uniandes.dpoo.clubdeportivo.pruebas**, abre **DemoSwing.java** y elige **Run As → Java Application**. Genera **datos/club-demo.json** y abre Swing con ese archivo seleccionado.
3. Ingresa con una de las cuentas de abajo. Usa **Cerrar sesión** para guardar y cambiar de rol. Para empezar de cero, cierra la ventana y vuelve a ejecutar **DemoSwing**. El archivo de demo se reinicia y **datos/club.json** se conserva.

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | admin | admin123 |
| Entrenador | entrenador | ent123 |
| Socio | socio | socio123 |
| Externo | externo | demo123 |

## Recorridos con la misma demo

Sigue el orden de la tabla. En cada cuadro de selección, elige la opción indicada y pulsa **Aceptar**.

| Cuenta y pantalla | Qué hacer | Qué debe pasar |
|---|---|---|
| **Admin → Administración → Trasladar inventario** · HU-ADM-01 | Elige **Raqueta de tenis**, origen **Bodega**, destino **Tienda**, cantidad **1**. Repite con **Conos demo**, origen **Bodega**, destino **Tienda**, cantidad **6**. | La raqueta se rechaza porque Tienda ya tiene unidades. Los 6 conos sí pasan a Tienda. Abre **Consultar inventario** para verificarlos. |
| **Admin → Administración → Revisar cambios de turno** · HU-ADM-02 | Intenta **Aprobar** primero el cambio de **lrestrepo** del lunes de 10:00–14:00 a 08:00–12:00. Intenta **Aprobar** después el cambio de **entrenador** del lunes de 06:00–14:00 a 08:00–14:00. | El primero queda **APROBADA**. El segundo se rechaza porque faltaría un entrenador entre 06:00 y 08:00. Al volver a abrir el selector, aparece como **RECHAZADA**. |
| **Admin → Reportes** | En **Resultados**, elige **Seneca Futbol Mayores A**, **2026**, **TODOS**. En **Ingresos**, escribe **2026-11-01**. En **Asistencia**, elige el mismo equipo y conserva las fechas iniciales. En **Ocupación**, elige **Tenis** e **INSCRIPCIONES**. Pulsa **Aplicar filtros** en cada pestaña. | Resultados muestra **2 victorias, 1 derrota, 1 empate**. Ingresos muestra **$50.000**, **$7.700** y **$1.950.000**. Asistencia muestra **3, 2, 1**. Ocupación muestra **1 ocupado y 7 libres**. |
| **Entrenador → Empleado → Revisar jugadores habilitados** · HU-ENT-02 | Consulta **Seneca Futbol Mayores A** y luego **Seneca Baloncesto Mayores**. | Fútbol muestra **8/7 · cumple**. Baloncesto muestra **4/5 · no cumple** y lista a las dos jugadoras suspendidas. |
| **Entrenador → Torneos → Inscribirme** | Elige **Copa de fútbol** y **Seneca Futbol Mayores A**. | Aparece **Inscripciones: 1/6**. |
| **Socio → Compras → Comprar en tienda** | Elige **Tubo de pelotas de tenis**. Escribe cantidad **1** y bono **15**. Deja vacíos puntos y código. Cierra sesión, vuelve como socio y abre **Consultar puntos y bonos**. | Se registra la compra. La lista de bonos queda vacía después de volver a entrar. |
| **Externo → Torneos → Inscribirme** | Elige **Abierto de tenis** y cierra sesión. | Aparece **Inscripciones: 2/8**, con el externo en el historial. |
| **Admin → Torneos** | En **Registrar marcador**, elige **Copa competitiva en curso**, el encuentro pendiente y escribe **2** para local y **0** para visitante. Usa **Finalizar torneo** y luego **Registrar pago**, seleccionando la misma copa cada vez. | El torneo queda **FINALIZADO**, muestra un premio de **$42.000** y registra el pago por **admin**. |

## Ejecutar las pruebas

En Eclipse, haz clic derecho en la carpeta **test** y elige **Run As → JUnit Test**. Las pruebas cubren también el traslado sin existencias en el origen, los rechazos de torneos y la reapertura del JSON.
