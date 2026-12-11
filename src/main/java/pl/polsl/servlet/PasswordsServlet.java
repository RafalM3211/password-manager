package pl.polsl.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;
import pl.polsl.controller.PasswordsCrud;
import pl.polsl.exception.UnauthorizedException;
import pl.polsl.model.ActivityLogRepositoryInterface;
import pl.polsl.model.User;

/**
 * CRUD operations on passwords.
 *
 * @author Rafał Malinowski
 * @version 1
 */
@WebServlet("/passwords")
public class PasswordsServlet extends BaseServlet {
    /**
     * Performs the requested action and returns the password list.
     *
     * @param request parameters: action (list, add, edit, delete), origin, password, oldOrigin
     * @param response server response
     * @throws IOException if the response cannot be written
     */
    @Override
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = currentUser(request, response);
        if (user == null) {
            return;
        }
        String action = request.getParameter("action");
        String origin = request.getParameter("origin");
        String password = request.getParameter("password");
        String oldOrigin = request.getParameter("oldOrigin");
        Map<String, String> stored = user.getPasswordManager().getStoredPasswords();
        PasswordsCrud crud = new PasswordsCrud(
                (ActivityLogRepositoryInterface) getServletContext().getAttribute("logs"), user);
        if (action == null) {
            sendFailure(response, 400, "Missing parameter: action");
            return;
        }
        try {
            switch (action) {
                case "list" -> { }
                case "add" -> {
                    if (isBlank(origin) || isBlank(password)) {
                        sendFailure(response, 400, "Enter both domain and password");
                        return;
                    }
                    if (stored.containsKey(origin)) {
                        sendFailure(response, 409, "This domain already exists");
                        return;
                    }
                    crud.addPassword(origin, password);
                }
                case "edit" -> {
                    if (isBlank(oldOrigin) || isBlank(origin) || isBlank(password)) {
                        sendFailure(response, 400, "Enter both domain and password");
                        return;
                    }
                    if (!stored.containsKey(oldOrigin)) {
                        sendFailure(response, 404, "Entry not found");
                        return;
                    }
                    if (!origin.equals(oldOrigin)) {
                        if (stored.containsKey(origin)) {
                            sendFailure(response, 409, "This domain already exists");
                            return;
                        }
                        crud.editOrigin(oldOrigin, origin);
                    }
                    if (!password.equals(stored.get(origin))) {
                        crud.editPassword(origin, password);
                    }
                }
                case "delete" -> {
                    if (isBlank(origin) || !stored.containsKey(origin)) {
                        sendFailure(response, 404, "Entry not found");
                        return;
                    }
                    crud.removePassword(origin);
                }
                default -> {
                    sendFailure(response, 400, "Unknown action");
                    return;
                }
            }
            sendJson(response, 200, Map.of("login", user.getLogin(),
                    "previousLogin", request.getSession().getAttribute("previousLogin"),
                    "passwords", stored));
        } catch (UnauthorizedException e) {
            sendFailure(response, 401, "You are not logged in");
        }
    }

    /**
     * Checks if a parameter is missing.
     *
     * @param value parameter value
     * @return true if null or blank
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
