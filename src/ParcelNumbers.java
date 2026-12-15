public class ParcelNumbers {
    public static void sort(int[] a) {
        int max = 0;
        for (int value : a) {
            if (value < 0 || value > 99_999_999) {
                throw new IllegalArgumentException();
            }
            max = Math.max(max, value);
        }

        for (int place = 1; max / place > 0; place *= 10) {
            int[] count = new int[10];
            for (int value : a) {
                count[value / place % 10]++;
            }
            for (int digit = 1; digit < 10; digit++) {
                count[digit] += count[digit - 1];
            }

            int[] result = new int[a.length];
            for (int i = a.length - 1; i >= 0; i--) {
                int digit = a[i] / place % 10;
                result[--count[digit]] = a[i];
            }
            System.arraycopy(result, 0, a, 0, a.length);
        }
    }
}
