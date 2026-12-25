import java.util.Scanner;
import java.nio.charset.StandardCharsets;

public class InformationBlock {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // テキストと情報記号数を入力する
        System.out.print("テキスト: ");
        String text = scanner.nextLine();
        System.out.print("情報記号数 k: ");
        int k = scanner.nextInt();

        byte[] data = text.getBytes(StandardCharsets.UTF_8);

        if (k <= 0 || data.length + 2 > k || data.length > 255) {
            System.out.println("入力データが容量を超えています。");
            return;
        }

        // モード指示子とバイト数を追加する
        StringBuilder bits = new StringBuilder("0100");
        bits.append(String.format("%8s",
                Integer.toBinaryString(data.length)).replace(' ', '0'));

        // 各バイトを8ビットに変換する
        for (byte b : data) {
            bits.append(String.format("%8s",
                    Integer.toBinaryString(b & 255)).replace(' ', '0'));
        }

        // 終端パターンを追加して8ビット単位にそろえる
        for (int i = 0; i < 4 && bits.length() < 8 * k; i++) {
            bits.append('0');
        }
        while (bits.length() % 8 != 0) {
            bits.append('0');
        }

        // 埋め草を交互に追加する
        int pad = 0;
        while (bits.length() < 8 * k) {
            bits.append(pad % 2 == 0 ? "11101100" : "00010001");
            pad++;
        }

        // 情報ブロックを表示する
        System.out.println("情報ブロック");
        for (int i = 0; i < bits.length(); i += 8) {
            System.out.print(bits.substring(i, i + 8) + " ");
        }
        System.out.println();
    }
}