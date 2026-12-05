
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;

public class SignupServer {

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8081), 0
        );

        server.createContext("/signup", exchange -> {

            String response;
            int statusCode = 200;

            try {
                if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                    statusCode = 405;
                    response = "Method Not Allowed";
                } else {

                    String body = new String(
                        exchange.getRequestBody().readAllBytes(),
                        StandardCharsets.UTF_8
                    );

                    String fullName = "";
                    String email = "";
                    String password = "";
                    String confirmPassword = "";

                    for (String pair : body.split("&")) {

                        String[] parts = pair.split("=", 2);

                        if (parts.length == 2) {

                            String key = URLDecoder.decode(
                                parts[0], StandardCharsets.UTF_8
                            );

                            String value = URLDecoder.decode(
                                parts[1], StandardCharsets.UTF_8
                            );

                            switch (key) {
                                case "fullName":
                                    fullName = value;
                                    break;

                                case "email":
                                    email = value;
                                    break;

                                case "password":
                                    password = value;
                                    break;

                                case "confirmPassword":
                                    confirmPassword = value;
                                    break;
                            }
                        }
                    }

                    if (fullName.isBlank() || email.isBlank()
                            || password.isBlank() || confirmPassword.isBlank()) {

                        response = "Please fill all required fields!";

                    } else if (!password.equals(confirmPassword)) {

                        response = "Passwords do not match!";

                    } else {

                        try (Connection con = DBConnection.getConnection()) {

                            if (con == null) {
                                response = "Database connection failed!";
                            } else {

                                String sql = "INSERT INTO students "
                                    + "(full_name, email, password) "
                                    + "VALUES (?, ?, ?)";

                                try (PreparedStatement ps =
                                    con.prepareStatement(sql)) {

                                    ps.setString(1, fullName);
                                    ps.setString(2, email);
                                    ps.setString(3, password);

                                    ps.executeUpdate();

                                    response =
                                        "Registration successful! You can now login.";
                                }
                            }
                        }
                    }
                }

            } catch (SQLException e) {

                e.printStackTrace();
                response = "Registration failed. Email may already exist.";

            } catch (Exception e) {

                e.printStackTrace();
                statusCode = 500;
                response = "Something went wrong. Please try again.";
            }

            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                "Content-Type", "text/plain; charset=UTF-8"
            );

            exchange.sendResponseHeaders(statusCode, bytes.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        

server.createContext("/login", exchange -> {

    if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
        exchange.sendResponseHeaders(405, -1);
        return;
    }

    String body = new String(
        exchange.getRequestBody().readAllBytes(),
        StandardCharsets.UTF_8
    );

    String email = "";
    String password = "";

    for (String pair : body.split("&")) {
        String[] parts = pair.split("=", 2);

        if (parts.length == 2) {
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);

            if (key.equals("email")) email = value;
            if (key.equals("password")) password = value;
        }
    }

    String sql = "SELECT student_id FROM students WHERE email = ? AND password = ?";

    try (Connection con = DBConnection.getConnection()) {

        if (con == null) {
            exchange.sendResponseHeaders(500, -1);
            return;
        }

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    exchange.getResponseHeaders().set(
                        "Location", "http://127.0.0.1:5500/frontend/student-dashboard.html"
                    );
                    exchange.sendResponseHeaders(303, -1);
                } else {
                    byte[] response = "Invalid email or password!".getBytes(StandardCharsets.UTF_8);
                    exchange.getResponseHeaders().set(
                        "Content-Type", "text/plain; charset=UTF-8"
                    );
                    exchange.sendResponseHeaders(401, response.length);

                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(response);
                    }
                }
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
        exchange.sendResponseHeaders(500, -1);
    }
});

server.start();
        System.out.println(
            "HireSphere Signup Server running on port 8081"
        );
    }
}