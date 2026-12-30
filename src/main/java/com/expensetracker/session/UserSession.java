
package com.expensetracker.session;

import com.expensetracker.model.User;

public class UserSession {

    private static User currentUser;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static int getCurrentUserId() {

        if (currentUser == null) {
            throw new IllegalStateException(
                    "User is not logged in."
            );
        }

        return currentUser.getUserId();
    }

    public static void logout() {
        currentUser = null;
    }
}
