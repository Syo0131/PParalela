package paralelo;
import common.Config;
import common.Util;
import java.io.File;
import java.util.Random;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
public class SIRParalelo {
    private int[][] grid;
    private int[][] nextGrid;
    private int numThreads;
    private long startTime;
    private ExecutorService executor;
    private int[] S_count;
    private int[] I_count;
    private int[] R_count;
    private int[] D_count;
    private int[] nuevosInfectados;
    public SIRParalelo(int numThreads) {
        this.numThreads = numThreads;
        grid = new int[Config.N][Config.N];
        nextGrid = new int[Config.N][Config.N];
        S_count = new int[numThreads];
        I_count = new int[numThreads];
        R_count = new int[numThreads];
        D_count = new int[numThreads];
        nuevosInfectados = new int[numThreads];
        Random random = new Random(12345); 
        for (int i = 0; i < Config.N; i++) {
            for (int j = 0; j < Config.N; j++) {
                grid[i][j] = (random.nextDouble() < Config.INIT_INFECTED_RATIO) ? Config.I : Config.S;
            }
        }
    }
    public long ejecutar() {
        executor = Executors.newFixedThreadPool(numThreads);
        CyclicBarrier barrier = new CyclicBarrier(numThreads, new Runnable() {
            int currentDay = 0;
            @Override
            public void run() {
                int totalS = 0, totalI = 0, totalR = 0, totalD = 0, totalNuevos = 0;
                for (int i = 0; i < numThreads; i++) {
                    totalS += S_count[i];
                    totalI += I_count[i];
                    totalR += R_count[i];
                    totalD += D_count[i];
                    totalNuevos += nuevosInfectados[i];
                }
                if (currentDay == 0 && numThreads == 1) { 
                    new File("resultados/paralelo_stats.csv").delete();
                    Util.guardarCSV("resultados/paralelo_stats.csv", "Dia,Susceptibles,Infectados,Recuperados,Muertos,Nuevos_Infectados");
                }
                if (numThreads > 0) { 
                    Util.guardarCSV("resultados/paralelo_stats.csv", 
                        String.format("%d,%d,%d,%d,%d,%d", currentDay, totalS, totalI, totalR, totalD, totalNuevos));
                }
                if (currentDay % 5 == 0 && numThreads == 1) { 
                     Util.guardarImagen(grid, "resultados/imagenes/par/frame_" + String.format("%03d", currentDay) + ".png");
                }
                int[][] temp = grid;
                grid = nextGrid;
                nextGrid = temp;
                currentDay++;
            }
        });
        int clienPerThread = Config.N / numThreads;
        startTime = System.currentTimeMillis();
        for (int i = 0; i < numThreads; i++) {
            final int id = i;
            final int startRow = i * clienPerThread;
            final int endRow = (i == numThreads - 1) ? Config.N : (i + 1) * clienPerThread;
            executor.submit(() -> {
                Random threadRandom = new Random(12345 + id); 
                for (int day = 0; day < Config.DAYS; day++) {
                    int localS = 0, localI = 0, localR = 0, localD = 0;
                    int localNuevos = 0;
                    for (int r = startRow; r < endRow; r++) {
                        for (int c = 0; c < Config.N; c++) {
                            int estadoActual = grid[r][c];
                            int estadoSiguiente = estadoActual;
                            if (estadoActual == Config.S) {
                                int inf = contarVecinosInfectados(r, c);
                                if (inf > 0) {
                                    double probInfeccion = 1.0 - Math.pow(1.0 - Config.BETA, inf);
                                    if (threadRandom.nextDouble() < probInfeccion) {
                                        estadoSiguiente = Config.I;
                                        localNuevos++;
                                    }
                                }
                            } else if (estadoActual == Config.I) {
                                double rnd = threadRandom.nextDouble();
                                if (rnd < Config.GAMMA) {
                                    estadoSiguiente = Config.R;
                                } else if (rnd < Config.GAMMA + Config.MU) {
                                    estadoSiguiente = Config.D;
                                }
                            }
                            nextGrid[r][c] = estadoSiguiente;
                            if (estadoSiguiente == Config.S) localS++;
                            else if (estadoSiguiente == Config.I) localI++;
                            else if (estadoSiguiente == Config.R) localR++;
                            else localD++;
                        }
                    }
                    S_count[id] = localS;
                    I_count[id] = localI;
                    R_count[id] = localR;
                    D_count[id] = localD;
                    nuevosInfectados[id] = localNuevos;
                    try {
                        barrier.await();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }
        executor.shutdown();
        while (!executor.isTerminated()) {
        }
        long totalTime = System.currentTimeMillis() - startTime;
        return totalTime;
    }
    private int contarVecinosInfectados(int r, int c) {
        int infectados = 0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                int nr = r + i;
                int nc = c + j;
                if (nr >= 0 && nr < Config.N && nc >= 0 && nc < Config.N) {
                    if (grid[nr][nc] == Config.I) infectados++;
                }
            }
        }
        return infectados;
    }
}
