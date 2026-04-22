package secuencial;
import common.Config;
import common.Util;
import java.io.File;
import java.util.Random;
public class SIRSecuencial {
    private int[][] grid;
    private int[][] nextGrid;
    private Random random;
    public SIRSecuencial() {
        grid = new int[Config.N][Config.N];
        nextGrid = new int[Config.N][Config.N];
        random = new Random(12345); 
        inicializarGrilla();
    }
    private void inicializarGrilla() {
        for (int i = 0; i < Config.N; i++) {
            for (int j = 0; j < Config.N; j++) {
                if (random.nextDouble() < Config.INIT_INFECTED_RATIO) {
                    grid[i][j] = Config.I;
                } else {
                    grid[i][j] = Config.S;
                }
            }
        }
    }
    public void ejecutar(boolean generarImagenes) {
        System.out.println("Iniciando simulación secuencial...");
        long startTime = System.currentTimeMillis();
        new File("resultados/secuencial_stats.csv").delete();
        Util.guardarCSV("resultados/secuencial_stats.csv", "Dia,Susceptibles,Infectados,Recuperados,Muertos,Nuevos_Infectados");
        for (int day = 0; day < Config.DAYS; day++) {
            int S_count = 0, I_count = 0, R_count = 0, D_count = 0;
            int nuevosInfectados = 0;
            for (int i = 0; i < Config.N; i++) {
                for (int j = 0; j < Config.N; j++) {
                    int estadoActual = grid[i][j];
                    nextGrid[i][j] = estadoActual;
                    if (estadoActual == Config.S) {
                        int infectadosVecinos = contarVecinosInfectados(i, j);
                        if (infectadosVecinos > 0) {
                            double probInfeccion = 1.0 - Math.pow(1.0 - Config.BETA, infectadosVecinos);
                            if (random.nextDouble() < probInfeccion) {
                                nextGrid[i][j] = Config.I;
                                nuevosInfectados++;
                            }
                        }
                    } else if (estadoActual == Config.I) {
                        double r = random.nextDouble();
                        if (r < Config.GAMMA) {
                            nextGrid[i][j] = Config.R;
                        } else if (r < Config.GAMMA + Config.MU) {
                            nextGrid[i][j] = Config.D;
                        }
                    }
                    switch (nextGrid[i][j]) {
                        case Config.S: S_count++; break;
                        case Config.I: I_count++; break;
                        case Config.R: R_count++; break;
                        case Config.D: D_count++; break;
                    }
                }
            }
            int[][] temp = grid;
            grid = nextGrid;
            nextGrid = temp;
            Util.guardarCSV("resultados/secuencial_stats.csv", String.format("%d,%d,%d,%d,%d,%d", day, S_count, I_count, R_count, D_count, nuevosInfectados));
            if (generarImagenes && day % 5 == 0) {
                Util.guardarImagen(grid, "resultados/imagenes/sec/frame_" + String.format("%03d", day) + ".png");
            }
        }
        long endTime = System.currentTimeMillis();
        System.out.println("Simulación secuecial terminada. Tiempo: " + (endTime - startTime) + " ms.");
    }
    private int contarVecinosInfectados(int r, int c) {
        int infectados = 0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                int nr = r + i;
                int nc = c + j;
                if (nr >= 0 && nr < Config.N && nc >= 0 && nc < Config.N) {
                    if (grid[nr][nc] == Config.I) {
                        infectados++;
                    }
                }
            }
        }
        return infectados;
    }
    public static void main(String[] args) {
        SIRSecuencial sim = new SIRSecuencial();
        sim.ejecutar(true);
    }
}
