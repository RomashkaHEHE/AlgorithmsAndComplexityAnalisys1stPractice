public class AccessLevels {
    public static class User {
        public final String name;
        public final int level;

        public User(String name, int level) {
            this.name = name;
            this.level = level;
        }

        public String toString() {
            return name + ":" + level;
        }
    }

    public static void sort(User[] users) {
        int[] count = new int[4];
        for (User user : users) {
            if (user.level < 0 || user.level > 3) {
                throw new IllegalArgumentException();
            }
            count[user.level]++;
        }
        for (int level = 1; level < 4; level++) {
            count[level] += count[level - 1];
        }

        User[] result = new User[users.length];
        for (int i = users.length - 1; i >= 0; i--) {
            result[--count[users[i].level]] = users[i];
        }
        System.arraycopy(result, 0, users, 0, users.length);
    }
}
