import javafx.scene.Parent;
import java.util.List;

public abstract class User {
    private int id;
    private String name;
    private String password;

    public User(int id, String name, String password) {
        validateId(id);
        validateName(name);
        validatePassword(password);
        this.id = id;
        this.name = name;
        this.password = password;
    }

    // ID must be a positive number
    private void validateId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive number.");
        }
    }

    // Name can only have letters (and spaces between words)
    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (!Character.isLetter(c) && c != ' ') {
                throw new IllegalArgumentException("Name can only have letters (no numbers or special characters).");
            }
        }
    }

    // Password can be anything, but not empty and no spaces
    private void validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        if (password.contains(" ")) {
            throw new IllegalArgumentException("Password cannot have spaces.");
        }
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public boolean checkPassword(String input) { return password.equals(input); }

    public abstract String getRole();

    // Polymorphism: Admin and Student each build their own panel
    public abstract Parent buildPanel(List<User> users, Runnable onLogout);

    // Used for saving to the file: ROLE,id,name,password
    public String toFileString() {
        return getRole() + "," + id + "," + name + "," + password;
    }

    @Override
    public String toString() {
        return getRole() + " - " + name + " (" + id + ")";
    }
}