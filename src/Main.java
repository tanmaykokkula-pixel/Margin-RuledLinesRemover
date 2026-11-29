import  javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Main {
    static void main(String[] args) {
        //Takes in user input for the name of the file and can correctly return width and height ========================================
        int width = 0;
        int height = 0;
        int lineRgb = 0;
        int marginRgb = 0;
        String picPath;
        BufferedImage img = null;

        picPath = IO.readln("Enter the path of the image you want to edit:\n").replace("\"", "");
        while (picPath.length() == 0) {
            picPath = IO.readln("ERROR! - PLEASE ENTER A PATH\nEnter the path of the image you want to edit:\n").replace("\"", "");
        }

        try {
            img = ImageIO.read(new File(picPath));
            width = img.getWidth();
            height = img.getHeight();
        } catch (IOException e) {
            IO.println("ERROR! - COULD NOT READ SELECTED IMAGE");
            e.printStackTrace();
        } catch (IllegalArgumentException iae) {
            IO.println("ERROR! - ILLEGAL ARGUMENT");
            iae.printStackTrace();
        } catch (NullPointerException npe) {
            IO.println("ERROR! - IMAGE IS NULL");
            npe.printStackTrace();
        }

        int[][] rgbArray = new int[width][height];
        for (int x = 0; x < rgbArray.length; x++) {
            for (int y = 0; y < rgbArray[x].length; y++) {
                rgbArray[x][y] = img.getRGB(x, y);
            }
        }

        //IMAGE PROCESSESING
//======================================================================================================================
        int[][] camoArray = new int[rgbArray.length][rgbArray[0].length];
        int halo = 5; //Guardians
        int haloBottom = 15;

        for (int x = 0; x < rgbArray.length; x++) {
            for (int y = 0; y < rgbArray[x].length; y++) {
                camoArray[x][y] = rgbArray[x][y];

                boolean hit = false;
                int dSave = 0;
                for (int dist = 0; dist <= halo; dist++) {
                    if (y + dist < rgbArray[x].length && blueCheck(rgbArray, x, y + dist)) {
                        hit = true;
                        dSave = dist;
                        break;
                    }
                }

                boolean hit2 = false;
                int dSave2 = 0;
                for (int dist = 1; dist <= haloBottom; dist++) {
                    if (y - dist >= 0 && blueCheck(rgbArray, x, y - dist)) {
                        hit2 = true;
                        dSave2 = -dist;
                        break;
                    }
                }

                if (hit || hit2) {
                    int start;
                    if (hit) {
                        start = y + dSave;
                    } else {
                        start = y + dSave2;
                    }

                    int up = start;
                    while (up > 0 && blueCheck(rgbArray, x, up)) {
                        up--;
                    }
                    camoArray[x][y] = rgbArray[x][Math.max(up - 20, 0)];
                }
            }
        }

        //OUTPUT
//======================================================================================================================
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < rgbArray.length; x++) {
            for (int y = 0; y < rgbArray[x].length; y++) {
                output.setRGB(x, y, camoArray[x][y]);
            }
        }
        try {
            ImageIO.write(output, "png", new File("outputImage.png"));

        } catch (IOException e) {
            IO.println("ERROR ! - FAILURE TO WRITE NEW IMAGE FILE");
            e.printStackTrace();
        }

    }
    //======================================================================================================================
    public static int brightLevel(int[][] rgbArray, int x, int y) {
        int rgb = rgbArray[x][y];
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        return  (int) (0.299 * (r*r) + 0.587 * (g*g) + 0.114 * (b*b));
    }

    public static boolean blueCheck (int[][] rgbArray, int x, int y) {
        int line = 17;
        int difference = 12;
        int darkness = brightLevel(rgbArray, x, y);

        boolean thinness = false;
        if (y - line >= 0 && y + line < rgbArray[x].length) {
            if (darkness + difference < brightLevel(rgbArray, x, y - line)
                    && darkness + difference < brightLevel(rgbArray, x, y + line)) {
                thinness = true;
            }
        }

        return thinness;
    }
//    public static boolean redCheck() {
//
//    }
}