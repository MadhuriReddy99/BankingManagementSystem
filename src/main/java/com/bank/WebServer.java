package com.bank;

import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.service.BankService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tiny web layer on top of BankService, using only the JDK's built-in HTTP server.
 * Serves the page at / and a JSON API under /api/.
 */
public class WebServer {

    interface Action { String run(Map<String, String> p) throws Exception; }

    private static final BankService service = new BankService();

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Serves the web page files (html, css, js, images)
        server.createContext("/", ex -> {
            String path = ex.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";
            byte[] data = path.contains("..") ? null : load(path);
            if (data == null) {
                String msg = "Not found: " + path + "\nWorking directory: " + Path.of("").toAbsolutePath()
                        + "\nLooked in: classpath /web, src/main/resources/web, web";
                send(ex, 404, "text/plain; charset=utf-8", msg.getBytes(StandardCharsets.UTF_8));
                return;
            }
            send(ex, 200, contentType(path), data);
        });

        api(server, "/api/register", p -> "{\"customerId\":" + service.registerCustomer(
                new Customer(p.get("name"), p.get("email"), p.get("phone"), p.get("address"))) + "}");

        api(server, "/api/open", p -> "{\"accountNumber\":" + service.openAccount(
                Integer.parseInt(p.get("customerId")), p.get("type"), amt(p, "amount")) + "}");

        api(server, "/api/deposit", p -> {
            long acc = Long.parseLong(p.get("account"));
            service.deposit(acc, amt(p, "amount"));
            return view(acc);
        });

        api(server, "/api/withdraw", p -> {
            long acc = Long.parseLong(p.get("account"));
            service.withdraw(acc, amt(p, "amount"));
            return view(acc);
        });

        api(server, "/api/transfer", p -> {
            long from = Long.parseLong(p.get("from"));
            service.transfer(from, Long.parseLong(p.get("to")), amt(p, "amount"));
            return view(from);
        });

        api(server, "/api/account", p -> view(Long.parseLong(p.get("number"))));

        server.start();
        System.out.println("Banking app running. Open http://localhost:8080 in your browser.");
        System.out.println("Working directory: " + Path.of("").toAbsolutePath());
        System.out.println("Web files check:");
        for (String f : new String[]{"/index.html", "/css/style.css", "/js/app.js", "/img/logo.svg"}) {
            System.out.println((load(f) != null ? "  found    " : "  MISSING  ") + f);
        }
    }

    // Registers a JSON endpoint; any exception becomes {"error": "..."} with status 400
    private static void api(HttpServer server, String path, Action action) {
        server.createContext(path, ex -> {
            int code = 200;
            String out;
            try {
                out = action.run(params(ex));
            } catch (Exception e) {
                code = 400;
                String msg = e.getMessage();
                if (e instanceof NumberFormatException || e instanceof NullPointerException) {
                    msg = "Please fill in every field with valid values.";
                } else if (e instanceof ArithmeticException) {
                    msg = "Use at most 2 decimal places.";
                }
                out = "{\"error\":" + q(msg) + "}";
            }
            send(ex, code, "application/json; charset=utf-8", out.getBytes(StandardCharsets.UTF_8));
        });
    }

    // Balance plus statement for one account, as JSON
    private static String view(long acc) throws Exception {
        StringBuilder sb = new StringBuilder("{\"account\":" + acc
                + ",\"balance\":" + service.getBalance(acc) + ",\"statement\":[");
        List<Transaction> list = service.getStatement(acc);
        for (int i = 0; i < list.size(); i++) {
            Transaction t = list.get(i);
            if (i > 0) sb.append(',');
            sb.append("{\"type\":\"").append(t.getTxnType()).append("\",\"amount\":").append(t.getAmount())
                    .append(",\"after\":").append(t.getBalanceAfter())
                    .append(",\"note\":").append(q(t.getDescription()))
                    .append(",\"time\":").append(q(String.valueOf(t.getTxnTime()))).append('}');
        }
        return sb.append("]}").toString();
    }

    private static BigDecimal amt(Map<String, String> p, String key) {
        return new BigDecimal(p.get(key)).setScale(2, RoundingMode.UNNECESSARY);
    }

    // Reads GET query or POST form body (key=value&key=value)
    private static Map<String, String> params(HttpExchange ex) throws IOException {
        String raw = ex.getRequestMethod().equals("GET") ? ex.getRequestURI().getRawQuery()
                : new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        if (raw != null) {
            for (String pair : raw.split("&")) {
                String[] kv = pair.split("=", 2);
                if (kv.length == 2) map.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }

    // Finds a web file: first on the classpath, then in folders on disk,
    // so it works wherever the "web" folder was placed in the project.
    private static byte[] load(String path) throws IOException {
        try (InputStream in = WebServer.class.getResourceAsStream("/web" + path)) {
            if (in != null) return in.readAllBytes();
        }
        for (String base : new String[]{"src/main/resources/web", "web"}) {
            try {
                Path file = Path.of(base + path).normalize();
                if (Files.isRegularFile(file)) return Files.readAllBytes(file);
            } catch (InvalidPathException ignored) {
                // bad path from the browser, treat as not found
            }
        }
        return null;
    }

    private static String contentType(String path) {
        if (path.endsWith(".html")) return "text/html; charset=utf-8";
        if (path.endsWith(".css")) return "text/css; charset=utf-8";
        if (path.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (path.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    private static String q(String s) {
        if (s == null) return "\"\"";
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ") + "\"";
    }

    private static void send(HttpExchange ex, int code, String type, byte[] body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(code, body.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(body); }
    }
}