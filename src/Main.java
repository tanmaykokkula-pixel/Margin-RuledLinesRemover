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

                boolean hit = false; //this is to check if the pixels below the current pixel gets flagged by blueCheck to get rid of the outline of the rule line
                int dSave = 0;
                for (int dist = 0; dist <= halo; dist++) {
                    if (y + dist < rgbArray[x].length && blueCheck(rgbArray, x, y + dist)) {
                        hit = true;
                        dSave = dist;
                        break;
                    }
                }

                boolean hit2 = false; //to check if the pixel above the current pixel got flagged by the rest of the outline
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
        int haloRed = 5; //vs Blue
        int haloRedLeft = 3;
        for (int x = 0; x < rgbArray.length; x++) {
            for (int y = 0; y < rgbArray[x].length; y++) {
                boolean hit = false;
                int dSave = 0;
                boolean hit2 = false;
                int dSave2 = 0;

                for (int d = 0; d <= haloRed; d++) { //same thing but for the red margin line
                    if (x + d < rgbArray.length && redCheck(rgbArray, x + d, y)) {
                        hit = true;
                        dSave = d;
                        break;
                    }
                }

                for (int d = 1; d <= haloRedLeft; d++) {
                    if (x - d >= 0 && redCheck(rgbArray, x - d, y)) {
                        hit2 = true;
                        dSave2 = -d;
                        break;
                    }
                }

                if (hit || hit2) {
                    int start;
                    if (hit) {
                        start = x + dSave;
                    } else {
                        start = x + dSave2;
                    }

                    int left = start;
                    while (left > 0 && redCheck(rgbArray, left, y)) {
                        left--;
                    }
                    camoArray[x][y] = camoArray[Math.max(left - 20, 0)][y];
                }
            }
        }

        int markerLevel = 4000;                                 //to make sure that the actual drawing doesn't get removed
        for (int x = 0; x < rgbArray.length; x++) {
            for (int y = 0; y < rgbArray[x].length; y++) {
                if (brightLevel(rgbArray, x, y) < markerLevel) {
                    camoArray[x][y] = rgbArray[x][y];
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

    public static boolean blueCheck (int[][] rgbArray, int x, int y) { //hard to measure varying color with shades, so instead it measures if its darker than the surrounding paper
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
    public static boolean redCheck(int[][] rgbArray, int x, int y) {
        int line = 17;
        int difference = 12;
        int darkness = brightLevel(rgbArray, x, y);

        boolean thinness = false;
        if (x - line >= 0 && x + line < rgbArray.length) {
            if (darkness + difference < brightLevel(rgbArray, x - line, y)
                    && darkness + difference < brightLevel(rgbArray, x + line, y)) {
                thinness = true;
            }
        }

        return thinness;
    }
}