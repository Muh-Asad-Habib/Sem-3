public class PengolahanCitra {

    public static int[][] convertToGrayscale(int[][][] imageRGB) {
        int height = imageRGB.length;
        int width = imageRGB[0].length;
        int[][] imageGrayscale = new int[height][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int red = imageRGB[y][x][0];
                int green = imageRGB[y][x][1];
                int blue = imageRGB[y][x][2];

                int gray = (int) (0.299 * red + 0.587 * green + 0.114 * blue);

                imageGrayscale[y][x] = gray;
            }
        }
        return imageGrayscale;
    }

    public static void main(String[] args) {
        int[][][] sampleImageRGB = {
                {{255, 0, 0},   {0, 255, 0}},
                {{0, 0, 255},   {128, 128, 128}}
        };

        int[][] grayscaleImage = convertToGrayscale(sampleImageRGB);

        System.out.println("Hasil Citra Grayscale (Array 2D):");
        for (int y = 0; y < grayscaleImage.length; y++) {
            for (int x = 0; x < grayscaleImage[y].length; x++) {
                System.out.printf("%4d ", grayscaleImage[y][x]);
            }
            System.out.println();
        }
    }
}