import java.util.Scanner;

public class Resources {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt();
        int[] values = new int[n];
        int sum = 0;
        for (int i = 0; i < n; i++) {
            values[i] = in.nextInt();
            sum += values[i];
        }
        if (sum % 2 != 0) {
            System.out.println("NO");
            return;
        }

        int target = sum / 2;
        boolean[] dp = new boolean[target + 1];
        dp[0] = true;
        for (int value : values) {
            for (int s = target; s >= value; s--) {
                dp[s] = dp[s] || dp[s - value];
            }
        }
        System.out.println(dp[target] ? "YES" : "NO");
    }
}
