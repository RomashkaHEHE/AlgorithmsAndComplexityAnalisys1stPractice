import java.util.Scanner;

public class FirstAid {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt();
        int capacity = in.nextInt();
        int[] weight = new int[n];
        long[] value = new long[n];
        long[][] dp = new long[n + 1][capacity + 1];

        for (int i = 0; i < n; i++) {
            weight[i] = in.nextInt();
            value[i] = in.nextLong();
            for (int w = 0; w <= capacity; w++) {
                dp[i + 1][w] = dp[i][w];
                if (weight[i] <= w) {
                    long take = dp[i][w - weight[i]] + value[i];
                    dp[i + 1][w] = Math.max(dp[i][w], take);
                }
            }
        }

        System.out.println(dp[n][capacity]);
        int w = capacity;
        boolean[] chosen = new boolean[n];
        for (int i = n - 1; i >= 0; i--) {
            if (dp[i + 1][w] != dp[i][w]) {
                chosen[i] = true;
                w -= weight[i];
            }
        }
        StringBuilder answer = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (chosen[i]) {
                if (answer.length() > 0) answer.append(' ');
                answer.append(i);
            }
        }
        System.out.println(answer);
    }
}
