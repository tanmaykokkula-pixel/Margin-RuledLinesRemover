import  javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        //Takes in user input for the name of the file and can correctly return width and height ========================================
        int width = 0;
        int height = 0;
        int lineRgb = 0;
        int marginRgb = 0;
        String picPath;
        BufferedImage img = null;

        picPath = IO.readln("Enter the path of the image you want to edit:\n").replace("\"", "");
        while (picPath.length() == 0) {
            picPath = IO.readln("ERROR! - PLEASE ENTER A PATH\nEnter the path of the image you want to edit:\n").replace("\"", "");;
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
        long rSum = 0;
        long gSum = 0;
        long bSum = 0;
        long pTotal = (long) width * height;

        for (int x = 0; x < rgbArray.length; x++) {
            for (int y = 0; y < rgbArray[x].length; y++) {
                int r = (rgbArray[x][y] >> 16) & 0xFF;
                int g = (rgbArray[x][y] >> 8) & 0xFF;
                int b = rgbArray[x][y] & 0xFF;

                boolean redCheck = r > g + 15 && r > b + 15;

                if (!blueCheck(rgbArray, x, y, r, g, b) && !redCheck) {
                    rSum += r;
                    gSum += g;
                    bSum += b;
                }
            }
        }
        int rAvg = (int) (rSum/ pTotal);
        int gAvg = (int) (gSum/ pTotal);
        int bAvg = (int) (bSum/ pTotal);
        int paper = 0xFF000000 | (rAvg << 16) | (gAvg << 8) | bAvg;

        for (int x = 0; x < rgbArray.length; x++) {
            for (int y = 0; y < rgbArray[x].length; y++) {
                int r = (rgbArray[x][y] >> 16) & 0xFF;
                int g = (rgbArray[x][y] >> 8) & 0xFF;
                int b = rgbArray[x][y] & 0xFF;
                boolean blueCheck = b > r + 15 && b > g + 5;
                boolean redCheck = r > g + 15 && r > b + 15;
                if (blueCheck(rgbArray, x, y, r, g, b) || redCheck) {
                    rgbArray[x][y] = paper;
                }

            }
        }

        //OUTPUT
//======================================================================================================================
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < rgbArray.length; x++) {
            for (int y = 0; y < rgbArray[x].length; y++) {
                output.setRGB(x, y, rgbArray[x][y]);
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
    public static int darkLevel(int[][] rgbArray, int x, int y) {
        int rgb = rgbArray[x][y];
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        return (r + g + b) / 3;
    }

    public static boolean blueCheck (int[][] rgbArray, int x, int y, int r, int g, int b) {
        int line = 17;
        int difference = 15;
        int darkness = (r + g + b) / 3;

        boolean thinness = false;
        if (y - line >= 0 && y + line < rgbArray[x].length) {
            if (darkness + difference < darkLevel(rgbArray, x, y - line)
            && darkness + difference < darkLevel(rgbArray, x, y + line)) {
                thinness = true;
            }
        }

        return thinness;
    }
//    public static boolean redCheck() {
//
//    }
}