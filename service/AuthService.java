package app.service;

import app.exceptions.DuplicateUserException;
import app.exceptions.UserNotFoundException;
import app.userTypes.User;

import java.util.ArrayList;

// Handles account registration and login.

public class AuthService 
{

    private final ArrayList<User> users;

    public AuthService() 
    {
        this.users = new ArrayList<>();
    }


    // registers a new user (Rider, Driver or Admin)
  
    public void registerUser(User user) throws DuplicateUserException 
    {

        if (user == null)
        {
            throw new IllegalArgumentException("User cannot be null.");
        }

        // check that the account does not already exist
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

        users.add(user);
    }


    // logs in with email and password and returns the matching user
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
        throw new UserNotFoundException("Invalid email or password.");
    }


    // finds a user by ID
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


   
    public ArrayList<User> getAllUsers()
    {
        return new ArrayList<>(users);
    }
}