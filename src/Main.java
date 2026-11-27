import  javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Scanner;
import java.awt.Color;

public class Main {
    public static void main(String[] args) {
        //Takes in user input for the name of the file and can correctly return width and height ========================================
        int width = 0;
        int height = 0;

        String picPath;
        BufferedImage img = null;

        //takes in image file's path from the user
        picPath = IO.readln("Enter the path of the image you want to edit:\n");
        picPath = picPath.replace("\"", "");
        while (picPath.length() == 0) {
            picPath = IO.readln("ERROR! - PLEASE ENTER A PATH\nEnter the path of the image you want to edit:\n");
        }

        //turns the user input into an actual readable image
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

        //turns the image into an array of rgb codes. Each index corresponds with a pixel
        int[][] rgbArray = new int[width][height];
        for (int x = 0; x < rgbArray.length; x++) {
            for (int y = 0; y < rgbArray[x].length; y++) {
                rgbArray[x][y] = img.getRGB(x, y);
            }
        }

        //changes the rgb values of blue into white
        for (int x = 0; x < rgbArray.length; x++) {
            for (int y = 0; y < rgbArray[x].length; y++) {
                int rgb = img.getRGB(x, y);
                int down = img.getRGB(x, Math.max(0, y - 8));                                                           //get the color of the pixel below the offending pixel
                int up = img.getRGB(x, Math.min(height - 1, y + 8));                                                    //get the color of the pixels above the offending pixel

                int paper;                                                                                                //what decides what rgb color is the color of the surrounding paper
                if (blue(up) >= blue(down)) {                                                                             //if the pixel above it is "more blue" than the pixel below it then
                    paper = down;                                                                                         //the paper color is assigned the pixel below it, the "less blue"
                } else {
                    paper = up;                                                                                           //vice versa
                }
                if (blue(rgb) - blue(paper) >= 5) {                                                                       // if the blue of the pixel is "more blue" than the blue of the regular paper within a threshold of 5, then its decided to be "blue".
                    rgbArray[x][y] = paper;                                                                               //the selected pixel is changed to be the "less blue" of the surrounding pixels.
                }

            }
        }


        //uses the edited array of pixels into a new image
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
    //check how "blue" a pixel color is
    static int blue(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        return b - (r + g) / 2;
    }


}