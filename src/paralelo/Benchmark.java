package paralelo;
import common.Config;
import common.Util;
import java.io.File;
public class Benchmark {
    public static void main(String[] args) {
        int[] threadsToTest = {1, 2, 4, 8};
        System.out.println("Iniciando Benchmark de Strong Scaling (N = 1000x1000, " + Config.DAYS + " dias)");
        File f = new File("resultados/speedup.csv");
        f.delete();
        Util.guardarCSV("resultados/speedup.csv", "Threads,Tiempo(ms),SpeedUp,Eficiencia");
        long time1Thread = 0;
        for (int threads : threadsToTest) {
            System.out.println("Ejecutando con " + threads + " hilo(s)...");
            SIRParalelo sir = new SIRParalelo(threads);
            long time = sir.ejecutar();
            if (threads == 1) {
                time1Thread = time;
            }
            double speedup = (double) time1Thread / time;
            double eficiencia = speedup / threads;
            System.out.printf("Cores %d -> Tiempo: %d ms | SpeedUp: %.2fx | Eficiencia: %.2f\n", 
                threads, time, speedup, eficiencia);
            Util.guardarCSV("resultados/speedup.csv", 
                String.format("%d,%d,%.2f,%.2f", threads, time, speedup, eficiencia));
        }
        System.out.println("Resultados guardados en resultados/speedup.csv");
    }
}
