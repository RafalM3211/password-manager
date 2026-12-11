package pl.polsl.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Arrays;
import java.util.Map;
import pl.polsl.enums.Action;
import pl.polsl.model.ActivityLogFilter;
import pl.polsl.model.ActivityLogRepositoryInterface;
import pl.polsl.model.User;

/**
 * Read-only access to the activity history. The last filter is kept in cookies.
 *
 * @author Rafał Malinowski
 * @version 1
 */
@WebServlet("/logs")
public class ActivityLogServlet extends BaseServlet {
    /**
     * Returns filtered logs. Without parameters the filter from cookies is used.
     *
     * @param request optional parameters: type, phrase
     * @param response server response
     * @throws IOException if the response cannot be written
     */
    @Override
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = currentUser(request, response);
        if (user == null) {
            return;
        }
        String type = request.getParameter("type");
        String phrase = request.getParameter("phrase");
        if (type == null && phrase == null) {
            type = readCookie(request, "filterType");
            phrase = readCookie(request, "filterPhrase");
        }
        type = type == null ? "" : type;
        phrase = phrase == null ? "" : phrase;
        String wanted = type;
        Action action = Arrays.stream(Action.values())
                .filter(a -> a.name().equals(wanted)).findFirst().orElse(null);
        if (!type.isEmpty() && action == null) {
            sendFailure(response, 400, "Unknown action type");
            return;
        }
        writeCookie(response, "filterType", type);
        writeCookie(response, "filterPhrase", phrase);
        ActivityLogRepositoryInterface repository =
                (ActivityLogRepositoryInterface) getServletContext().getAttribute("logs");
        // Gson cannot serialize LocalDateTime, so logs are mapped to strings
        var logs = repository.findByFilter(new ActivityLogFilter(user.getId(), action, phrase, null, null))
                .stream().map(log -> Map.of(
                        "date", log.getData().toString().substring(0, 16).replace('T', ' '),
                        "action", log.getAction().name(),
                        "origin", log.getOrigin(),
                        "details", log.getDetails()))
                .toList();
        sendJson(response, 200, Map.of("type", type, "phrase", phrase, "logs", logs));
    }
}
