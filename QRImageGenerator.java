import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Scanner;
import javax.imageio.ImageIO;

public class QRImageGenerator {
    static int size;
    static int[][] modules;
    static boolean[][] reserved;

    static void setFunction(int r, int c, int value) {
        if (r < 0 || r >= size || c < 0 || c >= size) return;
        modules[r][c] = value;
        reserved[r][c] = true;
    }

    // 位置検出パターンと分離パターンを配置する
    static void drawFinder(int row, int col) {
        for (int r = -4; r <= 4; r++) {
            for (int c = -4; c <= 4; c++) {
                int d = Math.max(Math.abs(r), Math.abs(c));
                setFunction(row + r, col + c, d == 2 || d == 4 ? 0 : 1);
            }
        }
    }

    static void drawAlignment(int row, int col) {
        for (int r = -2; r <= 2; r++) {
            for (int c = -2; c <= 2; c++) {
                int d = Math.max(Math.abs(r), Math.abs(c));
                setFunction(row + r, col + c, d == 1 ? 0 : 1);
            }
        }
    }

    static void drawFormat(int format) {
        for (int i = 0; i <= 5; i++) setFunction(i, 8, (format >> i) & 1);
        setFunction(7, 8, (format >> 6) & 1);
        setFunction(8, 8, (format >> 7) & 1);
        setFunction(8, 7, (format >> 8) & 1);
        for (int i = 9; i < 15; i++) setFunction(8, 14 - i, (format >> i) & 1);
        for (int i = 0; i < 8; i++) setFunction(8, size - 1 - i, (format >> i) & 1);
        for (int i = 8; i < 15; i++) setFunction(size - 15 + i, 8, (format >> i) & 1);
        setFunction(size - 8, 8, 1);
    }

    static void drawFunctions(int version) {
        for (int i = 0; i < size; i++) {
            setFunction(6, i, 1 - i % 2);
            setFunction(i, 6, 1 - i % 2);
        }
        drawFinder(3, 3);
        drawFinder(3, size - 4);
        drawFinder(size - 4, 3);
        if (version == 2) drawAlignment(size - 7, size - 7);
        drawFormat(0);
    }

    // 右下から符号語を配置する
    static void placeCodeword(String bits) {
        int index = 0;
        boolean upward = true;
        for (int right = size - 1; right >= 1; right -= 2) {
            if (right == 6) right = 5;
            for (int i = 0; i < size; i++) {
                int row = upward ? size - 1 - i : i;
                for (int offset = 0; offset < 2; offset++) {
                    int col = right - offset;
                    if (!reserved[row][col]) {
                        modules[row][col] = index < bits.length() ? bits.charAt(index++) - '0' : 0;
                    }
                }
            }
            upward = !upward;
        }
    }

    static boolean maskCondition(int mask, int r, int c) {
        switch (mask) {
            case 0: return (r + c) % 2 == 0;
            case 1: return r % 2 == 0;
            case 2: return c % 3 == 0;
            case 3: return (r + c) % 3 == 0;
            case 4: return (r / 2 + c / 3) % 2 == 0;
            case 5: return (r * c) % 2 + (r * c) % 3 == 0;
            case 6: return ((r * c) % 2 + (r * c) % 3) % 2 == 0;
            case 7: return ((r + c) % 2 + (r * c) % 3) % 2 == 0;
            default: return false;
        }
    }

    static void applyMask(int mask) {
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (!reserved[r][c] && maskCondition(mask, r, c)) modules[r][c] ^= 1;
            }
        }
    }

    static void saveImage() throws IOException {
        int scale = 10;
        int margin = 4;
        int dimension = (size + 2 * margin) * scale;
        BufferedImage image = new BufferedImage(dimension, dimension, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, dimension, dimension);
        graphics.setColor(Color.BLACK);
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (modules[r][c] == 1) graphics.fillRect((c + margin) * scale, (r + margin) * scale, scale, scale);
            }
        }
        graphics.dispose();
        ImageIO.write(image, "PNG", new File("QR.png"));
    }

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        System.out.println("符号語を入力");
        String bits = scanner.nextLine().replaceAll("\\s+", "");
        System.out.print("形式情報（15ビット）: ");
        String formatText = scanner.nextLine().trim();
        System.out.print("誤り訂正レベル（L、M、Q、H）: ");
        String level = scanner.nextLine().trim().toUpperCase();
        System.out.print("バージョン（1、2）: ");
        int version = scanner.nextInt();

        if (version < 1 || version > 2 || !level.matches("[LMQH]") ||
                !formatText.matches("[01]{15}") || !bits.matches("[01]+")) {
            System.out.println("入力が無効です。");
            return;
        }
        if (bits.length() != (version == 1 ? 208 : 352)) {
            System.out.println("符号語の長さが一致しません。");
            return;
        }

        // 形式情報を検証し、マスク番号を取得する
        int format = Integer.parseInt(formatText, 2);
        int data = format ^ 0x5412;
        int[] levels = {1, 0, 3, 2};
        if (((data >> 13) & 3) != levels["LMQH".indexOf(level)]) {
            System.out.println("訂正レベルが一致しません。");
            return;
        }
        int remainder = data;
        for (int i = 14; i >= 10; i--) {
            if (((remainder >> i) & 1) != 0) remainder ^= 0x537 << (i - 10);
        }
        if (remainder != 0) {
            System.out.println("形式情報が無効です。");
            return;
        }

        // QRコードを構成して画像を保存する
        size = 17 + 4 * version;
        modules = new int[size][size];
        reserved = new boolean[size][size];
        drawFunctions(version);
        placeCodeword(bits);
        applyMask((data >> 10) & 7);
        drawFormat(format);
        saveImage();
        System.out.println("QR.png を生成しました。");
    }
}
