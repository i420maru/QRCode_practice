import java.util.Scanner;

public class FormatInformation {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // バージョン、訂正レベル、マスク番号を入力する
        System.out.print("バージョン (1～40): ");
        int version = scanner.nextInt();
        System.out.print("訂正レベル (L, M, Q, H): ");
        String level = scanner.next().toUpperCase();
        System.out.print("マスク番号 (0～7): ");
        int mask = scanner.nextInt();
        int index = "LMQH".indexOf(level);
        if (version < 1 || version > 40 || mask < 0 || mask > 7 || level.length() != 1 || index < 0) {
            System.out.println("入力が無効です。");
            return;
        }

        // 訂正レベルとマスク番号を連結する
        int[] levels = {1, 0, 3, 2};
        int data = (levels[index] << 3) | mask;
        int remainder = data << 10;

        // 生成多項式で除算する
        for (int i = 14; i >= 10; i--) {
            if (((remainder >> i) & 1) != 0) remainder ^= 0x537 << (i - 10);
        }

        // BCH符号に固定マスクを適用する
        int format = ((data << 10) | remainder) ^ 0x5412;
        System.out.println("形式情報");
        System.out.println(String.format("%15s", Integer.toBinaryString(format)).replace(' ', '0'));
    }
}
