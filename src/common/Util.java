package common;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.io.FileWriter;
import java.io.IOException;
public class Util {
    public static void guardarImagen(int[][] grid, String filename) {
        int N = grid.length;
        BufferedImage img = new BufferedImage(N, N, BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                int color = 0xFFFFFF;
                switch(grid[i][j]) {
                    case Config.S: color = 0xADD8E6; break; 
                    case Config.I: color = 0xFF0000; break; 
                    case Config.R: color = 0x00FF00; break; 
                    case Config.D: color = 0x000000; break; 
                }
                img.setRGB(j, i, color);
            }
        }
        try {
            File outputfile = new File(filename);
            outputfile.getParentFile().mkdirs();
            ImageIO.write(img, "png", outputfile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void guardarCSV(String filename, String content) {
        try {
            File f = new File(filename);
            f.getParentFile().mkdirs();
            FileWriter fw = new FileWriter(f, true);
            fw.write(content + "\n");
            fw.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
