package pl.polsl.servlet;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import pl.polsl.exception.UserNotFoundException;
import pl.polsl.model.User;
import pl.polsl.model.UsersCollection;

/**
 * Common behaviour of servlets: same handling of GET and POST, JSON and cookies.
 *
 * @author Rafał Malinowski
 * @version 1
 */
public abstract class BaseServlet extends HttpServlet {
    /**
     * Handles both GET and POST requests.
     *
     * @param request client request
     * @param response server response
     * @throws IOException if the response cannot be written
     */
    protected abstract void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws IOException;

    /**
     * Handles GET.
     *
     * @param request client request
     * @param response server response
     * @throws ServletException if the servlet fails
     * @throws IOException if the response cannot be written
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        processRequest(request, response);
    }

    /**
     * Handles POST.
     *
     * @param request client request
     * @param response server response
     * @throws ServletException if the servlet fails
     * @throws IOException if the response cannot be written
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    /**
     * Writes an object as JSON.
     *
     * @param response server response
     * @param status HTTP status
     * @param body object to serialize
     * @throws IOException if the response cannot be written
     */
    protected void sendJson(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(new Gson().toJson(body));
    }

    /**
     * Writes an error message as JSON.
     *
     * @param response server response
     * @param status HTTP status
     * @param message error description
     * @throws IOException if the response cannot be written
     */
    protected void sendFailure(HttpServletResponse response, int status, String message) throws IOException {
        sendJson(response, status, Map.of("error", message));
    }

    /**
     * Finds the user of the current session. Sends an error if there is none.
     *
     * @param request client request
     * @param response server response
     * @return logged in user or null
     * @throws IOException if the response cannot be written
     */
    protected User currentUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            sendFailure(response, 401, "You are not logged in");
            return null;
        }
        try {
            UsersCollection users = (UsersCollection) getServletContext().getAttribute("users");
            return users.getUserById((Integer) session.getAttribute("userId"));
        } catch (UserNotFoundException e) {
            sendFailure(response, 401, e.getMessage());
            return null;
        }
    }

    /**
     * Reads a cookie.
     *
     * @param request client request
     * @param name cookie name
     * @return decoded value or an empty string
     */
    protected String readCookie(HttpServletRequest request, String name) {
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (cookie.getName().equals(name)) {
                    return URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
                }
            }
        }
        return "";
    }

    /**
     * Saves a cookie for 30 days.
     *
     * @param response server response
     * @param name cookie name
     * @param value cookie value
     */
    protected void writeCookie(HttpServletResponse response, String name, String value) {
        Cookie cookie = new Cookie(name, URLEncoder.encode(value, StandardCharsets.UTF_8));
        cookie.setMaxAge(30 * 24 * 60 * 60);
        response.addCookie(cookie);
    }
}
