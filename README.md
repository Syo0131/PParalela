# Simulación Monte-Carlo de Epidemias Paralela (Modelo SIR 2-D)

## Descripción
Este proyecto implementa una simulación estocástica Monte-Carlo de una epidemia utilizando un modelo SIR modificado (Susceptible, Infectado, Recuperado/Muerto) en una grilla bidimensional de 1000x1000 (1 millón de individuos). Se simula el progreso durante 365 días.

## Estructura del repositorio
- `secuencial/`: Contiene la implementación secuencial del modelo SIR a modo de validación (baseline).
- `paralelo/`: Contiene la implementación paralela usando Java Threads/ForkJoin. Incluye división de la grilla en bloques y el manejo de celdas fantasma (ghost-cells).
- `resultados/`: Directorio donde se almacenarán las estadísticas (CSVs de reducción paralela, R0), datos de benchmarks de rendimiento (strong scaling), e imágenes para la animación.
- `reporte/`: Contendrá el informe de 4 páginas en PDF detallando el modelo matemático, resultados y análisis.

## Resultados Esperados
- Archivos `.csv` con estadísticas de la epidemia (infectados acumulados por día, estimación de R0).
- Archivos `.csv` con la comparativa de tiempos y speed-up en experimentos de *strong scaling* (1, 2, 4 y 8 núcleos).
- Generación de fotogramas para animación comparando las simulaciones secuenciales vs paralelas (lado a lado).

## Instrucciones de Compilación y Ejecución

### Requisitos Previos
- **Java** (JDK 8 o superior).
- **Python 3** con las siguientes librerías instaladas:
  ```bash
  pip install pandas matplotlib Pillow
  ```

### Paso 1: Compilar el código Java
Abre tu terminal, navega a la carpeta `src` y compila todos los archivos:
```bash
cd src
javac common/*.java secuencial/*.java paralelo/*.java
```

### Paso 2: Ejecutar la Simulación Secuencial
Generará los datos base y el CSV secuencial (`secuencial_stats.csv`), además de las imágenes para el lado izquierdo de la animación. *(Tardará unos segundos).*
```bash
java secuencial.SIRSecuencial
```

### Paso 3: Ejecutar el Benchmark Paralelo (Strong Scaling)
Ejecutará el modelo con 1, 2, 4 y 8 hilos, generará `speedup.csv` y extraerá los fotogramas del cálculo paralelo.
```bash
java paralelo.Benchmark
```

### Paso 4: Generar Resultados Visuales (Gráfica y Animación)
Una vez finalizadas ambas ejecuciones de Java, regresa/apunta a la carpeta raíz donde están los scripts en Python y ejecútalos para obtener los resultados finales:

Para crear la gráfica de aceleración (`grafica_speedup.png`):
```bash
python ../graficar_speedup.py
```

Para crear el video GIF side-by-side (`animacion_brote.gif`):
```bash
python ../generar_animacion.py
```

*Nota: Todos los archivos generados se ubicarán en la carpeta `/resultados` del directorio raíz.*
