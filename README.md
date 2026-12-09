# GMM
Proyecto final de primer trimestre  de Programación de Servicios y Procesos. Realizado por Miguel Bedmar alumno de segundo de grado superior de Desarrollo de Aplicaciones Multimedia (DAM)


# 📋 Descripcion.
**GMM-Java (Gestor Multiproceso Multiplataforma)** es una aplicación modular de consola desarrollada en Java 21 que permite crear, ejecutar, comunicar, supervisar y planificar procesos de forma multiplataforma (**Windows** y **Linux**) sin modificar el código fuente.

La herramienta reúne en un menú interactivo ocho funcionalidades principales:
1. **Información del sistema:** Inspección de propiedades del SO, memoria del heap de la JVM y variables de entorno.
2. **Ejecutor multiplataforma de comandos:** Lanzamiento controlado de comandos equivalentes en Windows y Linux mediante `ProcessBuilder`.
3. **Control y supervisión de procesos:** Gestión del ciclo de vida con esperas síncronas (`waitFor()`), timeouts, cancelación escalonada (`destroy()` $\rightarrow$ `destroyForcibly()`) y batería de pruebas.
4. **Gestión de entrada/salida y logs:** Captura separada o combinada de `stdout`/`stderr`, redirección a ficheros de log, comunicación bidireccional padre-hijo con `EcoLector` y herencia de consola (`inheritIO()`).
5. **Procesamiento paralelo de ficheros:** Conteo concurrente de las cinco vocales repartido en 5 procesos Java independientes (`ProcesaFichero`) con comparativa frente a ejecución secuencial.
6. **Análisis de dependencias de Bernstein:** Evaluación estática de conflictos RAW, WAR y WAW entre tareas, matriz de compatibilidad y grafo textual de dependencias.
7. **Simulador planificador de CPU:** Simulación con diagramas de Gantt textuales y comparativa de métricas para FCFS, SJF, SRTF, Round Robin y Prioridades (con y sin expropiación).
8. **Consultar registros de ejecución:** Historial detallado de los subprocesos lanzados durante la sesión.


# 🎯 Objetivos
* Construir una arquitectura modular en Java que separe la interfaz de consola (`Consola`, `MenuPrincipal`), los modelos de datos y la lógica de gestión de procesos.
* Garantizar la portabilidad entre **Windows** y **Linux** detectando el sistema operativo en tiempo de ejecución y adaptando los comandos nativos y codificaciones de caracteres.
* Aplicar buenas prácticas en programación concurrente y multiproceso: paso de argumentos separados en `ProcessBuilder`, lectura paralela de flujos para evitar interbloqueos, cierre seguro de recursos con `try-with-resources` y manejo controlado de excepciones.
* Analizar empíricamente el coste de creación de procesos frente al paralelismo real y estudiar modelos teóricos de concurrencia (Bernstein) y planificación de CPU.


# ➡️ Requisitos.
* **Java Development Kit (JDK):** Versión **21** o superior (con soporte `--enable-preview` configurado en `pom.xml`).
* **Apache Maven:** Versión **3.8+** (o el wrapper `./mvnw` / `mvnw.cmd` incluido en el proyecto).
* **Sistema Operativo:** Windows 10/11 o GNU/Linux.


# 🏗️ Estructura de Proyecto
````text
miguelbedmar-gmm/
├── pom.xml
├── README.md
└── src/
    ├── datos/
    │   ├── texto_prueba.txt
    │   └── planificacion/
    │       └── fichero_relleno.txt
    ├── docs/
    │   └── Memoria_Tecnica.pdf
    ├── evidencias/
    │   └── resultados_planificacion_M07.txt
    ├── logs/
    ├── resultados/
    └── main/
        └── java/
            └── es/ilerna/psp/gmm/
                ├── Main.java
                ├── MenuPrincipal.java
                ├── entorno/
                │   └── MonitorEntorno.java
                ├── procesos/
                │   ├── ControlCicloVida.java
                │   ├── EjecutorMultiplataforma.java
                │   ├── HistorialProcesos.java
                │   ├── Lanzador.java
                │   └── ResultadoProceso.java
                ├── comunicacion/
                │   └── GestorComunicacionIO.java
                ├── bernstein/
                │   ├── AnalizadorBernstein.java
                │   └── TareaBernstein.java
                ├── planificacion/
                │   ├── ProcesoPlanificacion.java
                │   └── SimuladorPlanificacion.java
                ├── worker/
                │   ├── ClaseAuxiliar.java
                │   ├── EcoLector.java
                │   └── ProcesaFichero.java
                └── util/
                    ├── Consola.java
                    └── Modulo.java