import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * StudyPlannerServer — Main entry point.
 * Uses Java's built-in HttpServer (no external libraries needed).
 *
 * Routes:
 *   GET  /api/state            → full app state (JSON)
 *   POST /api/student          → set student info
 *   POST /api/subjects/add     → add a subject
 *   POST /api/subjects/remove  → remove a subject by id
 *   POST /api/generate         → generate the roadmap
 *   POST /api/progress/update  → mark a chapter complete/pending
 *   POST /api/reset            → reset all data
 *   GET  /*                    → serve static files from frontend/
 */
public class StudyPlannerServer {

    // Directory where HTML/CSS/JS files live (relative to working dir)
    private static final String FRONTEND_DIR = "frontend";

    public static void main(String[] args) throws Exception {
        // Read PORT from environment (Replit sets this automatically)
        int port = 3000;
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isEmpty()) {
            port = Integer.parseInt(envPort.trim());
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Register API handler for all /api/* routes
        server.createContext("/api", new ApiHandler());

        // Register static file handler for everything else
        server.createContext("/", new StaticHandler());

        server.setExecutor(null); // use default executor
        server.start();
        System.out.println("Study Planner server running on port " + port);
    }

    // ── Helper: read request body ──────────────────────────────────────────────

    static String readBody(HttpExchange ex) throws IOException {
        InputStream is = ex.getRequestBody();
        StringBuilder sb = new StringBuilder();
        int b;
        while ((b = is.read()) != -1) sb.append((char) b);
        return sb.toString();
    }

    // ── Helper: send JSON response ─────────────────────────────────────────────

    static void sendJson(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes("UTF-8");
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.getResponseBody().close();
    }

    // ── Simple JSON value extractor ────────────────────────────────────────────

    /** Extract a string value from a flat JSON object for a given key */
    static String jsonGet(String json, String key) {
        String search = "\"" + key + "\":\"";
        int start = json.indexOf(search);
        if (start < 0) return null;
        start += search.length();
        int end = json.indexOf("\"", start);
        return (end < 0) ? null : json.substring(start, end);
    }

    /** Extract a numeric value from a flat JSON object */
    static String jsonGetNum(String json, String key) {
        String search = "\"" + key + "\":";
        int start = json.indexOf(search);
        if (start < 0) return null;
        start += search.length();
        // read until , or }
        int end = start;
        while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}') end++;
        return json.substring(start, end).trim();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // API Handler
    // ─────────────────────────────────────────────────────────────────────────

    static class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String method = ex.getRequestMethod();
            String path   = ex.getRequestURI().getPath();

            // Handle CORS preflight
            if ("OPTIONS".equals(method)) {
                ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                ex.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
                ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                ex.sendResponseHeaders(204, -1);
                return;
            }

            try {
                StudyPlanner planner = StudyPlanner.getInstance();

                // GET /api/state
                if ("GET".equals(method) && path.startsWith("/api/state")) {
                    sendJson(ex, 200, planner.toJson());

                // POST /api/student
                } else if ("POST".equals(method) && path.startsWith("/api/student")) {
                    String body     = readBody(ex);
                    String name     = jsonGet(body, "name");
                    String semester = jsonGet(body, "semester");
                    if (name == null || semester == null) {
                        sendJson(ex, 400, "{\"error\":\"name and semester required\"}"); return;
                    }
                    planner.setStudent(new Student(name, semester));
                    sendJson(ex, 200, "{\"ok\":true}");

                // POST /api/subjects/add
                } else if ("POST".equals(method) && path.startsWith("/api/subjects/add")) {
                    String body     = readBody(ex);
                    String name     = jsonGet(body, "name");
                    String chapStr  = jsonGetNum(body, "totalChapters");
                    if (name == null || chapStr == null) {
                        sendJson(ex, 400, "{\"error\":\"name and totalChapters required\"}"); return;
                    }
                    int chapters = Integer.parseInt(chapStr);
                    boolean added = planner.addSubject(new Subject(name, chapters));
                    sendJson(ex, 200, "{\"ok\":" + added + "}");

                // POST /api/subjects/remove
                } else if ("POST".equals(method) && path.startsWith("/api/subjects/remove")) {
                    String body = readBody(ex);
                    String id   = jsonGet(body, "id");
                    boolean removed = (id != null) && planner.removeSubject(id);
                    sendJson(ex, 200, "{\"ok\":" + removed + "}");

                // POST /api/generate
                } else if ("POST".equals(method) && path.startsWith("/api/generate")) {
                    if (planner.getStudent() == null) {
                        sendJson(ex, 400, "{\"error\":\"Student not set\"}"); return;
                    }
                    if (planner.getSubjects().isEmpty()) {
                        sendJson(ex, 400, "{\"error\":\"No subjects added\"}"); return;
                    }
                    String body      = readBody(ex);
                    String examDate  = jsonGet(body, "examDate");
                    String hoursStr  = jsonGetNum(body, "dailyStudyHours");
                    String prepLevel = jsonGet(body, "prepLevel");
                    if (examDate == null || hoursStr == null || prepLevel == null) {
                        sendJson(ex, 400, "{\"error\":\"examDate, dailyStudyHours, prepLevel required\"}"); return;
                    }
                    double hours = Double.parseDouble(hoursStr);
                    RoadmapGenerator gen = new RoadmapGenerator(
                        planner.getSubjects(), examDate, hours, prepLevel
                    );
                    Roadmap roadmap = gen.generate(planner.getStudent().getName());
                    planner.setRoadmap(roadmap);
                    sendJson(ex, 200, "{\"ok\":true}");

                // POST /api/progress/update
                } else if ("POST".equals(method) && path.startsWith("/api/progress/update")) {
                    String body          = readBody(ex);
                    String weekStr       = jsonGetNum(body, "week");
                    String dayStr        = jsonGetNum(body, "dayOfWeek");
                    String subjectId     = jsonGet(body, "subjectId");
                    String chapterStr    = jsonGetNum(body, "chapterNumber");
                    String status        = jsonGet(body, "status");
                    if (weekStr==null||dayStr==null||subjectId==null||chapterStr==null||status==null) {
                        sendJson(ex, 400, "{\"error\":\"missing fields\"}"); return;
                    }
                    boolean updated = planner.updateItemStatus(
                        Integer.parseInt(weekStr), Integer.parseInt(dayStr),
                        subjectId, Integer.parseInt(chapterStr), status
                    );
                    sendJson(ex, 200, "{\"ok\":" + updated + "}");

                // POST /api/reset
                } else if ("POST".equals(method) && path.startsWith("/api/reset")) {
                    planner.reset();
                    sendJson(ex, 200, "{\"ok\":true}");

                } else {
                    sendJson(ex, 404, "{\"error\":\"Not found\"}");
                }

            } catch (Exception e) {
                sendJson(ex, 500, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Static File Handler — serves frontend/ directory
    // ─────────────────────────────────────────────────────────────────────────

    static class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String uriPath = ex.getRequestURI().getPath();

            // Default to index.html
            if ("/".equals(uriPath) || uriPath.isEmpty()) uriPath = "/index.html";

            // Strip leading slash and resolve inside frontend/
            String relative = uriPath.startsWith("/") ? uriPath.substring(1) : uriPath;
            Path   filePath = Paths.get(FRONTEND_DIR, relative);

            if (!Files.exists(filePath) || Files.isDirectory(filePath)) {
                String msg = "404 Not Found";
                ex.sendResponseHeaders(404, msg.length());
                ex.getResponseBody().write(msg.getBytes());
                ex.getResponseBody().close();
                return;
            }

            // Determine content type
            String contentType = "text/plain";
            String name = filePath.getFileName().toString();
            if (name.endsWith(".html")) contentType = "text/html; charset=utf-8";
            else if (name.endsWith(".css"))  contentType = "text/css";
            else if (name.endsWith(".js"))   contentType = "application/javascript";
            else if (name.endsWith(".ico"))  contentType = "image/x-icon";

            byte[] bytes = Files.readAllBytes(filePath);
            ex.getResponseHeaders().add("Content-Type", contentType);
            ex.sendResponseHeaders(200, bytes.length);
            ex.getResponseBody().write(bytes);
            ex.getResponseBody().close();
        }
    }
}
