import java.util.Scanner;

public class Warehouse {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int rows = in.nextInt();
        int cols = in.nextInt();
        long[] dp = new long[cols];
        dp[0] = 1;
        for (int i = 0; i < rows; i++) {
            String row = in.next();
            for (int j = 0; j < cols; j++) {
                if (row.charAt(j) == '#') {
                    dp[j] = 0;
                } else if (j > 0) {
                    dp[j] += dp[j - 1];
                }
            }
        }
        System.out.println(dp[cols - 1]);
    }
}
