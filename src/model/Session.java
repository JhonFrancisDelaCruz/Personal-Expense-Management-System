package model;

/** Holds the currently signed-in user for the whole app. */
public final class Session {
    private static User currentUser;

    private Session() {}

    public static void setUser(User user) {
        currentUser = user;
    }

    public static User getUser() {
        return currentUser;
    }

    public static int getUserId() {
        if (currentUser == null) {
            throw new IllegalStateException("No user is signed in.");
        }
        return currentUser.getId();
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void clear() {
        currentUser = null;
    }
}
