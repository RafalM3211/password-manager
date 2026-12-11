package pl.polsl.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import pl.polsl.controller.PasswordLogin;
import pl.polsl.model.UsersCollection;

/**
 * Logs the user in.
 *
 * @author Rafał Malinowski
 * @version 1
 */
@WebServlet("/login")
public class LoginServlet extends BaseServlet {
    /**
     * Checks credentials, starts the session and stores the login time in a cookie.
     *
     * @param request parameters: login, password
     * @param response server response
     * @throws IOException if the response cannot be written
     */
    @Override
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String login = request.getParameter("login");
        String password = request.getParameter("password");
        if (login == null || login.isBlank() || password == null || password.isBlank()) {
            sendFailure(response, 400, "Enter both login and password");
            return;
        }
        UsersCollection users = (UsersCollection) getServletContext().getAttribute("users");
        if (!new PasswordLogin(users, login, password).authenticate()) {
            sendFailure(response, 401, "Wrong login or password");
            return;
        }
        int userId = users.getUsersByLogin(login).getFirst().getId();
        HttpSession session = request.getSession();
        session.setAttribute("userId", userId);
        session.setAttribute("previousLogin", readCookie(request, "lastLogin" + userId));
        writeCookie(response, "lastLogin" + userId,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH:mm")));
        sendJson(response, 200, Map.of("ok", true));
    }
}
