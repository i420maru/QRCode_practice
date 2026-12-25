import java.util.Scanner;

public class Codeword {
    static int multiply(int a, int b) {
        int result = 0;
        // GF(2^8) 上で乗算する
        while (b != 0) {
            if ((b & 1) != 0) result ^= a;
            b >>= 1;
            a <<= 1;
            if ((a & 256) != 0) a ^= 0x11D;
        }
        return result;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("情報記号数 k: ");
        int k = scanner.nextInt();
        System.out.print("符号長 n: ");
        int n = scanner.nextInt();
        if (k <= 0 || n < k || n > 255) {
            System.out.println("入力が無効です。");
            return;
        }
        int[] u = new int[k];
        int[][] g = new int[k][n];

        // 情報ブロックを入力する
        System.out.println("情報ブロックを8ビットずつ入力");
        for (int i = 0; i < k; i++) u[i] = Integer.parseInt(scanner.next(), 2);

        // 生成行列を行ごとに入力する
        System.out.println("生成行列を8ビットずつ入力");
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < n; j++) g[i][j] = Integer.parseInt(scanner.next(), 2);
        }

        // c = uG を計算する
        int[] c = new int[n];
        for (int j = 0; j < n; j++) {
            for (int i = 0; i < k; i++) c[j] ^= multiply(u[i], g[i][j]);
        }

        // 符号語を表示する
        System.out.println("符号語");
        for (int value : c) {
            System.out.print(String.format("%8s", Integer.toBinaryString(value)).replace(' ', '0') + " ");
        }
        System.out.println();
    }
}
