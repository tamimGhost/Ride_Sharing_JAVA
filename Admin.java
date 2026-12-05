import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

public class Admin extends User {

    // counts how many times the password was wrong
    private int failedAttempts = 0;

    // sends id, name and password to User
    public Admin(int id, String name, String password) {
        super(id, name, password);
    }

    // tells what type of user this is
    @Override
    public String getRole() {
        return "ADMIN";
    }

    // checks the password, locks after 3 wrong tries
    public boolean authenticate(String input) {
        if (failedAttempts >= 3) {
            return false;
        }

        if (checkPassword(input)) {
            failedAttempts = 0;
            return true;
        } else {
            failedAttempts++;
            return false;
        }
    }

    // true if the admin got the password wrong 3 times
    public boolean isLocked() {
        if (failedAttempts >= 3) {
            return true;
        }
        return false;
    }

    // manageUsers---removes a user by id, but never removes an admin
    public boolean manageUsers(List<User> users, int userId) {
        if (users == null) {
            return false;
        }

        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);

            if (u != null && u.getId() == userId) {
                if (u.getRole().equals("ADMIN")) {
                    return false;
                }
                users.remove(i);
                return true;
            }
        }

        return false;
    }

    // manageDrivers (will be connected to the Driver class later)
    public String manageDrivers() {
        return "Driver management is not connected yet.";
    }

    // assignDriver ( will be connected to Ride and Driver later)
    public String assignDriver(String rideId, String driverId) {
        if (rideId == null || rideId.isBlank()) {
            return "Ride id is required.";
        }
        if (driverId == null || driverId.isBlank()) {
            return "Driver id is required.";
        }
        return "Driver " + driverId + " assigned to ride " + rideId + ".";
    }

    // manageRides ( will be connected to the Ride class later )
    public String manageRides() {
        return "Ride management is not connected yet.";
    }

    // builds the admin screen-- a title and a logout button
    @Override
    public Parent buildPanel(List<User> users, Runnable onLogout) {
        Label title = new Label("Admin Dashboard - " + getName());

        Button logoutButton = new Button("Logout");
        logoutButton.setOnAction(e -> {
            if (onLogout != null) {
                onLogout.run();
            }
        });

        VBox layout = new VBox(10, title, logoutButton);
        return layout;
    }
}
