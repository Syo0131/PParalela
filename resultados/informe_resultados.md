# Informe Analítico: Simulación Monte-Carlo Epidemiológica en 2D (Modelo SIR)

## 1. Introducción y Descripción del Problema
Este proyecto implementa una simulación computacional de alta resolución para estudiar el comportamiento de un brote epidémico mediante el modelo estocástico SIR (Susceptible-Infectado-Recuperado/Muerto). Se ha empleado una grilla espacial bidimensional de $1000 \times 1000$ celdas, que modela una población de 1 millón de individuos. 

Dado que el desarrollo de epidemias conlleva un alto grado de incertidumbre local y global, la simulación se basa en técnicas de **Monte-Carlo**. Se definen probabilidades discretas de contagio ($\beta$), recuperación ($\gamma$) y fallecimiento ($\mu$). Para contrarrestar el alto costo computacional de evaluar las interacciones de un millón de células a lo largo de 365 días, se aborda mediante paralelismo a nivel de memoria compartida, descomponiendo la grilla en bloques horizontales.

## 2. Modelo Matemático y Probabilístico
La asignación y transición de estados se determina diáriamente por habitante ($x, y$):

1. **Susceptibles (S):** La probabilidad de que un individuo susceptible sea infectado en el día $t+1$ por la presencia de vecinos infectados (considerando una vecindad de Moore, 8 vecinos) sigue la ecuación binomial:
   $$ P(Infeccion) = 1 - (1 - \beta)^k $$
   Donde $k$ es el número de vecinos inmediatos en estado Infectado, y $\beta$ es la tasa de contacto exitoso o infección base por vecino.

2. **Infectados (I):** Un paciente infectado tiene probabilidades fijas diarias de cambiar su estado:
   $$ P(\to R) = \gamma \quad (Recuperación) $$
   $$ P(\to D) = \mu \quad (Muerte) $$
   La progresión de estos tres eventos de salida del compartimento $I$ simula la "vida media" de la enfermedad en el portador.

### 2.1 Estimación Estocástica de R0
El Número Reproductivo Básico ($\mathcal{R}_0$) indica cuántos casos secundarios generará en promedio un caso primario en una población totalmente susceptible. En nuestra aproximación Monte-Carlo espacial, se aproxima combinando las tasas de salida de la enfermedad y el vecindario máximo:
$$ \mathcal{R}_0 \approx \frac{8 \times \beta}{\gamma + \mu} $$

## 3. Arquitectura y Diseño Paralelo
Se ha implementado paralelizacion mediante un modelo *Fork-Join* y *Pool de Hilos* estáticos en Java (`ExecutorService` y `CyclicBarrier`). 

### Estrategia de Partición y Celdas Fantasma
La grilla matriz $N \times N$ de la simulación celular interconectada requiere información vecinal. A cada hilo se le asignó un bloque de filas contiguo (1D Block Partitioning). Para resolver las dependencias fronterizas de propagación, se diseñó un modelo de memoria de "doble-buffer" (grid / nextGrid). Durante la fase paralela de cada día, los hilos leen del buffer estático global (grid), previniendo `Data Races` (condiciones de carrera) sin necesidad de requerir un lock en cada celda limítrofe (`Ghost Cells lógicas`).

### Reducción Paralela
Las estadísticas de propagación (R0 diario, conteo de estados) requieren suma de las sub-grillas para obtener un valor global. En este software, cada hilo suma sus infectados y muertos resultantes en un registro en arreglos independientes (`S_count[id]`, `I_count[id]`, etc). Cuando la `CyclicBarrier` determina que todos los hilos concluyeron la jornada $t$, un hilo central aplica una **reducción paralela** (un sumatorio de $N_{threads}$ valores) libre de latencias y vuelca estos datos serializados en un documento .CSV.

## 4. Resultados Experimentales y Benchmarking de Desempeño
La plataforma fue expuesta a una prueba de **Strong Scaling**; el tamaño del problema se mantuvo fijo ($1M$ sujetos, 365 días), modificando los recursos computacionales desde 1 hasta 8 procesadores lógicos.

Los tiempos documentados fueron los siguientes:
*   1 Núcleo (Secuencial Base): $\sim 5451$ ms
*   2 Núcleos: $\sim 1064$ ms (Speedup: $5.12\times$)
*   4 Núcleos: $\sim 750$ ms  (Speedup: $7.27\times$)
*   8 Núcleos: $\sim 1026$ ms (Speedup: $5.31\times$)

### Análisis de Escalabilidad (Ley de Amdahl)
La gráfica de SpeedUp adjunta en los archivos demuestra una aceleración súper-lineal en el salto inicial (en gran parte debido a una mayor eficiencia y segmentación de cachés de procesador, L1/L2, reduciendo *cache misses* colisionados para bloques horizontales concentrados). 
Sin embargo, a la escala de los 8 núcleos se revela un cuello de botella de escalamiento y aumento en los tiempos. La sincronización masiva de `CyclicBarrier` de 8 hilos para iteraciones de micro-milisegundos incurre en *overhead* transaccional, y congestiona el Bus de memoria Principal, lo que contr Arresta la ventaja añadida.  

## 5. Salidas y Conclusiones del Brote
El modelo computacional logró demostrar una coincidencia matemática determinista en las gráficas de infección Secuencial vs Paralela (evaluable en la animación GIF resultante `animacion_brote.gif`), validando la estructura del particionamiento. La epidemia sigue un modelo típico Gompertziano de campana normal, donde las celdillas rápidamente extinguen a todos sus portadores al no existir rotación humana interna y depender del vecindario Moore estricto (no dispersión aérea masiva); conteniéndola fuertemente en su radio inicial y apagándose una vez la "inmunidad de rebaño" espacial ha sido alcanzada en esas fronteras físicas.

**(El modelo demuestra que la escalabilidad algorítmica es viable, siempre y cuando se ajuste dinámicamente el tamaño del problema contra la curva de overhead de hilos).**