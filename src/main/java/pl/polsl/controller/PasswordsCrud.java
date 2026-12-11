/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pl.polsl.controller;

import pl.polsl.enums.Action;
import java.time.LocalDateTime;
import pl.polsl.exception.UnauthorizedException;
import pl.polsl.model.ActivityLog;
import pl.polsl.model.ActivityLogRepositoryInterface;
import pl.polsl.model.User;

/**
 * Class that handles CRUD actions on passwords of the currently logged in user
 * @author Rafał Malinowski
 * @version 1
 */
public class PasswordsCrud {
    
    /** Repository of activity logs */
    private final ActivityLogRepositoryInterface logRepository;
    /** Logged in user, null if nobody is logged in */
    private final User currentUser;

    /**
     * PasswordsCrud constructor
     * @author Rafał Malinowski
     * @param logRepository Log repository
     * @param currentUser Logged in user
     */
    public PasswordsCrud(ActivityLogRepositoryInterface logRepository, User currentUser){
        this.logRepository = logRepository;
        this.currentUser = currentUser;
    }

    /**
     * Adds password to current user's password manager
     * @author Rafał Malinowski
     * @param origin Origin of the password (e.g. website name)
     * @param password Password to store
     * @throws UnauthorizedException Throws if there is no logged in user
     */
    public void addPassword(String origin, String password) throws UnauthorizedException{
        if (currentUser != null){
            currentUser.getPasswordManager().addPassword(origin, password);
            this.logRepository.save(new ActivityLog(
               LocalDateTime.now(),
                Action.ADD,
                origin,
                "Added new password",
                currentUser.getId()
            ));
        }
        else{
            throw new UnauthorizedException();
        }
    }
    
    /**
     * Removes password from current user's password manager
     * @author Rafał Malinowski
     * @param origin Origin of the password to remove
     * @throws UnauthorizedException Throws if there is no logged in user
     */
    public void removePassword(String origin) throws UnauthorizedException{
        if (currentUser != null) {
            currentUser.getPasswordManager().removePassword(origin);
            this.logRepository.save(new ActivityLog(
               LocalDateTime.now(),
                Action.DELETE,
                origin,
                "Removed password",
                currentUser.getId()
            ));
        }
        else{
            throw new UnauthorizedException();
        }
    }
    
    /**
     * Changes password for given origin
     * @author Rafał Malinowski
     * @param origin Origin of the password to change
     * @param newPassword New password to store for the origin
     * @throws UnauthorizedException Throws if there is no logged in user
     */
    public void editPassword(String origin, String newPassword) throws UnauthorizedException{
        if (currentUser != null){
            currentUser.getPasswordManager().removePassword(origin);
            currentUser.getPasswordManager().addPassword(origin, newPassword);
            this.logRepository.save(new ActivityLog(
               LocalDateTime.now(),
                Action.EDIT,
                origin,
                "Modified password",
                currentUser.getId()
            ));
        }
        else{
            throw new UnauthorizedException();
        }
    }
    
    /**
     * Changes origin of a stored password, keeping the password itself
     * @author Rafał Malinowski
     * @param oldOrigin Current origin of the entry
     * @param newOrigin New origin of the entry
     * @throws UnauthorizedException Throws if there is no logged in user
     */
    public void editOrigin(String oldOrigin, String newOrigin) throws UnauthorizedException{
        if (currentUser != null){
            String password = currentUser.getPasswordManager().getStoredPasswords().get(oldOrigin);
            currentUser.getPasswordManager().removePassword(oldOrigin);
            currentUser.getPasswordManager().addPassword(newOrigin, password);
            this.logRepository.save(new ActivityLog(
               LocalDateTime.now(),
                Action.EDIT,
                oldOrigin,
                "Modified origin. New origin: " + newOrigin,
                currentUser.getId()
            ));
        }
        else{
            throw new UnauthorizedException();
        }
    }
}
