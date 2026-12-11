package pl.polsl.servlet;

import jakarta.servlet.ServletContext;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import pl.polsl.controller.UserCrud;
import pl.polsl.model.InMemoryActivityLogRepository;
import pl.polsl.model.UsersCollection;

/**
 * Creates model objects once and stores them in the servlet context.
 *
 * @author Rafał Malinowski
 * @version 1
 */
@WebServlet(urlPatterns = "/init", loadOnStartup = 1)
public class InitializationServlet extends HttpServlet {
    /**
     * Initializes the model and creates the default user.
     */
    @Override
    public void init() {
        ServletContext context = getServletContext();
        UsersCollection users = new UsersCollection();
        users.addUser(new UserCrud(users).createUser(1, "admin", "admin"));
        context.setAttribute("users", users);
        context.setAttribute("logs", new InMemoryActivityLogRepository());
    }
}
