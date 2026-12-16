package app.service;

import app.exceptions.DataStorageException;
import app.exceptions.DuplicateUserException;
import app.exceptions.UserNotFoundException;
import app.persistance.DataManager;
import app.userTypes.Admin;
import app.userTypes.Driver;
import app.userTypes.Rider;
import app.userTypes.User;

import java.util.ArrayList;

// Handles account registration and login.
// Users are kept in an ArrayList and saved in users.txt using DataManager.
// One line in users.txt:  ID|role|name|email|phone|password

public class AuthService
{

    public static final String USERS_FILE = "users.txt";

    private final ArrayList<User> users;

    // null means "don't save" (only memory), useful for quick tests
    private DataManager dataManager;


    // memory only, nothing is saved
    public AuthService()
    {
        this.users = new ArrayList<>();
        this.dataManager = null;
    }


    // saves to users.txt and loads the users already saved there
    public AuthService(DataManager dataManager) throws DataStorageException
    {
        if (dataManager == null)
        {
            throw new IllegalArgumentException("DataManager cannot be null.");
        }

        this.users = new ArrayList<>();
        this.dataManager = dataManager;

        loadUsers();
    }


    //  registering

    // creates the user from the sign-up details, saves it and returns it
    // role is "Rider", "Driver" or "Admin"
    public User registerUser(String role, String name, String email, String phone, String password) throws DuplicateUserException, DataStorageException
    {

        // | separates the fields in the file, so it cannot be inside a value
        checkNoSeparator(role, name, email, phone, password);

        // the User constructor checks name, email, phone and password
        User user = createUser(getNextUserId(), role, name, email, phone, password);

        checkNotDuplicate(user);

        // save first: if saving fails, the user is not added
        if (dataManager != null)
        {
            dataManager.addRecord(USERS_FILE, toRecord(user, password));
        }

        users.add(user);
        return user;
    }


    //  login and searching

    public User login(String email, String password) throws UserNotFoundException
    {

        if (email == null || password == null)
        {
            throw new UserNotFoundException("Invalid email or password.");
        }

        for (User user : users)
        {
            if (user.getEmail().equalsIgnoreCase(email.trim()) && user.checkPassword(password))
            {
                return user;
            }
        }

        // same message for wrong email and wrong password, so nobody can guess which emails exist
        throw new UserNotFoundException("Invalid email or password.");
    }


    public User findUserById(int id) throws UserNotFoundException
    {

        for (User user : users)
        {
            if (user.getId() == id)
            {
                return user;
            }
        }

        throw new UserNotFoundException("No user found with ID " + id + ".");
    }


    // gives the next free ID
    public int getNextUserId()
    {

        int maxId = 0;

        for (User user : users)
        {
            if (user.getId() > maxId)
            {
                maxId = user.getId();
            }
        }

        return maxId + 1;
    }


    // returns a copy so other classes cannot change the original list
    public ArrayList<User> getAllUsers()
    {
        return new ArrayList<>(users);
    }


    //  saving and loading

    // reads users.txt and rebuilds every user
    private void loadUsers() throws DataStorageException
    {

        ArrayList<String> records = dataManager.readRecords(USERS_FILE);

        for (String record : records)
        {
            // -1 keeps empty parts, so a broken line is noticed
            String[] parts = record.split("\\|", -1);

            if (parts.length != 6)
            {
                throw new DataStorageException("broken line in users.txt: " + record);
            }

            try
            {
                int id = Integer.parseInt(parts[0].trim());
                User user = createUser(id, parts[1], parts[2], parts[3], parts[4], parts[5]);

                checkNotDuplicate(user);
                users.add(user);
            }
            catch (IllegalArgumentException | DuplicateUserException e)
            {
                // NumberFormatException is also an IllegalArgumentException
                throw new DataStorageException("bad user in users.txt (" + e.getMessage() + "): " + record);
            }
        }
    }


    // one user as one line of the file
    private String toRecord(User user, String password)
    {
        return user.getId() + "|" + user.getRole() + "|" + user.getName() + "|" + user.getEmail() + "|" + user.getPhone() + "|" + password;
    }


    //  small helpers

    // makes the right type of user from the role
    private User createUser(int id, String role, String name, String email, String phone, String password)
    {

        if (role == null)
        {
            throw new IllegalArgumentException("Role cannot be empty.");
        }

        if (role.trim().equalsIgnoreCase("Rider"))
        {
            return new Rider(id, name, email, phone, password);
        }
        else if (role.trim().equalsIgnoreCase("Driver"))
        {
            return new Driver(id, name, email, phone, password);
        }
        else if (role.trim().equalsIgnoreCase("Admin"))
        {
            return new Admin(id, name, email, phone, password);
        }

        throw new IllegalArgumentException("Role must be Rider, Driver or Admin.");
    }


    private void checkNotDuplicate(User user) throws DuplicateUserException
    {

        for (User CUser : users)
        {
            if (CUser.getId() == user.getId())
            {
                throw new DuplicateUserException("A user with this ID already exists.");
            }

            if (CUser.getEmail().equalsIgnoreCase(user.getEmail()))
            {
                throw new DuplicateUserException("This email is already registered.");
            }

            if (CUser.getPhone().equals(user.getPhone()))
            {
                throw new DuplicateUserException("This phone number is already registered.");
            }
        }
    }


    private void checkNoSeparator(String... values)
    {

        for (String value : values)
        {
            if (value != null && value.contains("|"))
            {
                throw new IllegalArgumentException("The | character is not allowed.");
            }
        }
    }
}