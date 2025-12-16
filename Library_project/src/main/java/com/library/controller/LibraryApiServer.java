package com.library.controller;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.LibraryUser;
import com.library.repository.BookRepository;
import com.library.repository.IssueRepository;
import com.library.repository.UserRepository;
import com.library.service.BookService;
import com.library.service.IssueService;
import com.library.service.UserService;
import com.library.utils.JsonUtil;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

public class LibraryApiServer {

    private final LibraryController controller;

    public LibraryApiServer(LibraryController controller) {
        this.controller = controller;
    }

    public static void main(String[] args) throws IOException {
        BookRepository bookRepository = new BookRepository();
        UserRepository userRepository = new UserRepository();
        IssueRepository issueRepository = new IssueRepository();

        BookService bookService = new BookService(bookRepository);
        UserService userService = new UserService(userRepository);
        IssueService issueService = new IssueService(bookRepository, userRepository, issueRepository, 14, 10);

        LibraryController controller = new LibraryController(bookService, userService, issueService);
        LibraryApiServer server = new LibraryApiServer(controller);
        
        // Read port from system property or command line arg, default to 8080
        int port = 8080;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port number: " + args[0] + ", using default 8080");
            }
        } else {
            String portProp = System.getProperty("port");
            if (portProp != null) {
                try {
                    port = Integer.parseInt(portProp);
                } catch (NumberFormatException e) {
                    System.err.println("Invalid port property: " + portProp + ", using default 8080");
                }
            }
        }
        
        server.start(port);
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/health", exchange -> respondJson(exchange, 200, Map.of("status", "ok")));

        server.createContext("/api/books", exchange -> {
            if ("GET".equals(exchange.getRequestMethod())) {
                List<Book> books = controller.listBooks();
                respondJson(exchange, 200, books);
            } else if ("POST".equals(exchange.getRequestMethod())) {
                try {
                    Map<String, Object> body = readJson(exchange);
                    String title = (String) body.get("title");
                    String author = (String) body.get("author");
                    String isbn = (String) body.get("isbn");
                    int copies = parseInt(body.get("totalCopies"), 1);
                    Book book = controller.addBook(title, author, isbn, copies);
                    respondJson(exchange, 201, book);
                } catch (Exception e) {
                    respondJson(exchange, 400, Map.of("error", e.getMessage()));
                }
            } else {
                respondJson(exchange, 405, Map.of("error", "Method not allowed"));
            }
        });

        server.createContext("/api/users", exchange -> {
            if ("GET".equals(exchange.getRequestMethod())) {
                List<LibraryUser> users = controller.listUsers();
                respondJson(exchange, 200, users);
            } else if ("POST".equals(exchange.getRequestMethod())) {
                try {
                    Map<String, Object> body = readJson(exchange);
                    String name = (String) body.get("name");
                    String email = (String) body.get("email");
                    LibraryUser user = controller.addUser(name, email);
                    respondJson(exchange, 201, user);
                } catch (Exception e) {
                    respondJson(exchange, 400, Map.of("error", e.getMessage()));
                }
            } else {
                respondJson(exchange, 405, Map.of("error", "Method not allowed"));
            }
        });

        server.createContext("/api/issues", exchange -> {
            if ("GET".equals(exchange.getRequestMethod())) {
                List<IssueRecord> issues = controller.listIssues();
                respondJson(exchange, 200, issues);
            } else if ("POST".equals(exchange.getRequestMethod())) {
                try {
                    Map<String, Object> body = readJson(exchange);
                    String bookId = body.get("bookId") != null ? String.valueOf(body.get("bookId")).trim() : null;
                    String userId = body.get("userId") != null ? String.valueOf(body.get("userId")).trim() : null;
                    
                    if (bookId == null || bookId.isEmpty()) {
                        respondJson(exchange, 400, Map.of("error", "Book ID is required"));
                        return;
                    }
                    if (userId == null || userId.isEmpty()) {
                        respondJson(exchange, 400, Map.of("error", "User ID is required"));
                        return;
                    }
                    
                    IssueRecord issue = controller.issueBook(bookId, userId, LocalDate.now());
                    respondJson(exchange, 201, issue);
                } catch (Exception e) {
                    respondJson(exchange, 400, Map.of("error", e.getMessage() != null ? e.getMessage() : "Failed to issue book"));
                }
            } else {
                respondJson(exchange, 405, Map.of("error", "Method not allowed"));
            }
        });

        server.createContext("/api/returns", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                try {
                    Map<String, Object> body = readJson(exchange);
                    String issueId = body.get("issueId") != null ? String.valueOf(body.get("issueId")).trim() : null;
                    
                    if (issueId == null || issueId.isEmpty()) {
                        respondJson(exchange, 400, Map.of("error", "Issue ID is required"));
                        return;
                    }
                    
                    int fine = controller.returnBook(issueId, LocalDate.now());
                    respondJson(exchange, 200, Map.of("fine", fine));
                } catch (Exception e) {
                    respondJson(exchange, 400, Map.of("error", e.getMessage() != null ? e.getMessage() : "Failed to return book"));
                }
            } else {
                respondJson(exchange, 405, Map.of("error", "Method not allowed"));
            }
        });

        server.createContext("/", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) {
                respond(exchange, 405, "Method not allowed");
                return;
            }
            byte[] html = loadResource("/public/index.html");
            exchange.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
            exchange.sendResponseHeaders(200, html.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(html);
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("Library API running at http://localhost:" + port);
    }

    private Map<String, Object> readJson(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody(); Scanner scanner = new Scanner(is, StandardCharsets.UTF_8)) {
            String body = scanner.useDelimiter("\\A").hasNext() ? scanner.next() : "";
            if (body.isEmpty()) {
                return new HashMap<>();
            }
            return JsonUtil.fromJson(body, Map.class);
        }
    }

    private void respondJson(HttpExchange exchange, int status, Object body) throws IOException {
        String json = JsonUtil.toJson(body);
        Headers headers = exchange.getResponseHeaders();
        headers.add("Content-Type", "application/json; charset=utf-8");
        headers.add("Access-Control-Allow-Origin", "*");
        headers.add("Access-Control-Allow-Headers", "Content-Type");
        headers.add("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private int parseInt(Object value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private byte[] loadResource(String path) throws IOException {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                return "<h1>Not found</h1>".getBytes(StandardCharsets.UTF_8);
            }
            return is.readAllBytes();
        }
    }
}

