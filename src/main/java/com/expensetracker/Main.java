
/*package com.expensetracker;

import com.expensetracker.config.DBConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        try (Connection connection =
                     DBConnection.getConnection()) {

            System.out.println(
                    "Database Connected Successfully!"
            );

        } catch (SQLException e) {

            System.out.println(
                    "Database Connection Failed!"
            );

            e.printStackTrace();
        }
    }
}*/

package com.expensetracker;

import com.expensetracker.ui.Dashboard;
import com.expensetracker.ui.LoginFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
         SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}

