package pl.polsl.controller;

import java.util.ArrayList;
import pl.polsl.model.User;
import pl.polsl.model.UsersCollection;

/**
 * Handles password login
 * @author Rafał Malinowski
 * @version 1
 */
public class PasswordLogin implements LoginInterface {
    /** Users of the application */
    private final UsersCollection usersCollection;

    /**
     * User login
     */
    private String login;
    /**
     * User password
     */
    private String password;

    /**
     * PasswordLogin constructor
     * @author Rafał Malinowski
     * @param usersCollection Users of the application
     * @param login User login
     * @param password User password
     */
    public PasswordLogin(UsersCollection usersCollection, String login, String password) {
        this.usersCollection = usersCollection;
        this.login = login;
        this.password = password;
    }
    

    /**
     * Sets login and password. Used for programmatically login user instead of collecting data from console
     * @author Rafał Malinowski
     * @param login User login
     * @param password User password
     */
    public void polluteLoginData(String login, String password){
        this.login = login;
        this.password = password;
    }

    /**
     * Authenticates user
     * @author Rafał Malinowski
     * @return Information about whether authentication was successful or not
     */
    @Override
    public boolean authenticate(){
        ArrayList<User> users = usersCollection.getUsersByLogin(login);
        
        boolean isSuccessfull = false;
        if(!users.isEmpty()){
            isSuccessfull = password.equals(users.getFirst().getMainPassword());
        }
        
        return isSuccessfull;
        
    }
}
