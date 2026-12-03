# Anexo · Uso de inteligencia artificial generativa (Nivel 3)

Proyecto · Grupo 2 · Club Deportivo Séneca

## 1. Propósito

Este anexo documenta el uso de inteligencia artificial generativa (IAG) durante el desarrollo del proyecto

Los prompts se transcriben tal como se escribieron, sin corregir la ortografía, para conservar la evidencia original.

## 2. Resumen

| Proyecto | Integrante | Herramienta | Uso principal (Nivel 3) |
|---|---|---|---|
| P2 |  (`Tomimol21`) | Claude, de Anthropic | Orientación de entorno (Git y Eclipse), aclaración de enfoque frente a las historias de usuario y depuración de errores de compilación y control de versiones. |
| P3 | (`Tomimol21`) | Claude, de Anthropic | Contraste del avance del proyecto frente a los requisitos del enunciado y guía para la ejecución de pruebas JUnit y demostración. |

## 3. Proyecto 2 · Tomas Molina · Claude


### 3.1 Configuración del repositorio y del entorno en Eclipse

- **Propósito.** Aclarar el procedimiento para clonar el repositorio e importarlo correctamente en Eclipse sin conflictos con la entrega anterior.
- **Prompts principales.**
  - "tengo el siguiente repositorio de Github, como puedo abrirlo correctamente para empezar a trabajar en el proyecto 2 y ver el progreso de mis companieros en dicho proyecto"
  - "dime el paso a paso para abrir el repositorio, de doy acceso al reposiotiro como tal pero no puedes editarlo y hacerle nada como tal, unicamnete visualizarlo"
- **Respuesta de la IA.** Indicaciones para clonar el repositorio con `git clone`, retirar del workspace el proyecto previo con el mismo nombre e importar la carpeta `EntregaUnica`.
- **Uso.** Se siguieron los pasos de configuración del entorno.
- **Verificación.** El proyecto importó en Eclipse sin errores de configuración y `ProgramaAdministrador` ejecutó correctamente.

### 3.2 Aclaración de enfoque y reglas de negocio

- **Propósito.** Evaluar la conveniencia de basar el diseño de los torneos en el documento de historias de usuario y contrastar las reglas del enunciado antes de programar.
- **Prompt principal.**
  - "se considera que es mejor empezar la implementacion de torneo sin o con el docs de historias de usuario y por que"
- **Respuesta de la IA.** Explicación sobre la importancia de alinear el diseño con los supuestos y criterios de aceptación de `Historias_de_usuario_Proyecto2.docx` para evitar inconsistencias con las pruebas del equipo.
- **Uso.** Permitió definir el orden de trabajo y alinear los nombres de clases y métodos con el compañero encargado de las pruebas.
- **Verificación.** Se contrastaron las reglas directamente con el PDF del enunciado del Proyecto 2 y con el documento `Historias_de_usuario_Proyecto2.docx`.

### 3.3 Depuración de errores de Git y compilación en Eclipse

- **Propósito.** Identificar y corregir errores puntuales durante la integración de cambios y la compilación del proyecto.
- **Prompts principales.**
  - "Algo paso, como lo soluciono"
  - "Como puedo saber si se logro el push exitosamente?"
- **Respuesta de la IA.** Diagnóstico de un *push* rechazado por cambios remotos desactualizados, explicación para resolver un conflicto en `.gitignore` y detección de un error de sintaxis causado por métodos ubicados fuera de su bloque correspondiente.
- **Uso.** Se aplicaron las correcciones manualmente en el repositorio local y en Eclipse.
- **Verificación.** Los commits y *pushes* posteriores se sincronizaron sin conflictos 

## 4. Proyecto 3 · Tomas Molina · Claude

### 4.1 Revisión y contraste del avance frente al enunciado

- **Propósito.** Verificar qué requisitos del enunciado estaban cubiertos y cuáles faltaban por completar para organizar el trabajo del equipo.
- **Prompts principales.**
  - "listo, ahora se tiene la siguiente entrega del mismo proyecto, dime que insumos te puedo dar para que logres determinar el avance del proyecto hasta el momento"
  - "esos 3 puntos son todo lo que falta para la entrega total del proyecto segun el pdf?"
- **Respuesta de la IA.** Lista comparativa entre los requerimientos del PDF del Proyecto 3 y el estado actual del repositorio, señalando puntos cumplidos y pendientes.
- **Uso.** Sirvió como insumo de organización para distribuir las tareas finales entre los integrantes del grupo.
- **Verificación.** Cada punto fue validado manualmente contra el PDF oficial del enunciado y la lista interna de pendientes del equipo.

