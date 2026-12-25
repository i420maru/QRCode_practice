import java.util.Scanner;

public class GeneratorMatrix {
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
        System.out.print("バージョン (1, 2): ");
        int version = scanner.nextInt();
        System.out.print("訂正レベル (L, M, Q, H): ");
        String level = scanner.next().toUpperCase();
        int index = "LMQH".indexOf(level);
        if (version < 1 || version > 2 || level.length() != 1 || index < 0) {
            System.out.println("入力が無効です。");
            return;
        }
        int[][] sizes = {{19, 16, 13, 9}, {34, 28, 22, 16}};
        int n = version == 1 ? 26 : 44;
        int k = sizes[version - 1][index];
        int r = n - k;

        // 生成多項式を求める
        int[] g = {1};
        int root = 1;
        for (int i = 0; i < r; i++) {
            int[] next = new int[g.length + 1];
            for (int j = 0; j < g.length; j++) {
                next[j] ^= g[j];
                next[j + 1] ^= multiply(g[j], root);
            }
            g = next;
            root = multiply(root, 2);
        }

        // 係数列をずらして初期行列を作る
        int[][] matrix = new int[k][n];
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < g.length; j++) matrix[i][i + j] = g[j];
        }

        // 掃き出し法で左側を単位行列にする
        for (int i = k - 1; i >= 0; i--) {
            for (int row = 0; row < i; row++) {
                int factor = matrix[row][i];
                for (int col = i; col < n; col++) {
                    matrix[row][col] ^= multiply(factor, matrix[i][col]);
                }
            }
        }

        // 生成行列を表示する
        System.out.println("生成行列 G = " + k + " × " + n);
        for (int[] row : matrix) {
            for (int value : row) {
                System.out.print(String.format("%8s", Integer.toBinaryString(value)).replace(' ', '0') + " ");
            }
            System.out.println();
        }
    }
}
