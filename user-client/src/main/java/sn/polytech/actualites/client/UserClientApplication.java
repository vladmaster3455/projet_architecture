package sn.polytech.actualites.client;

import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

public class UserClientApplication {

    private static final String SOAP_URL = "http://localhost:8080/ws";
    private static final String NS = "http://polytech.sn/actualites/soap";

    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) throws Exception {
        new UserClientApplication().run();
    }

    private void run() throws Exception {
        System.out.println("Client SOAP - Gestion des utilisateurs");
        String login = ask("Login");
        String password = ask("Mot de passe");

        Document auth = call("authenticateRequest",
                tag("username", login) + tag("password", password));

        boolean authenticated = Boolean.parseBoolean(text(auth, "authenticated"));
        boolean admin = Boolean.parseBoolean(text(auth, "admin"));
        if (!authenticated || !admin) {
            System.out.println("Acces refuse. Il faut un compte administrateur.");
            return;
        }

        String token = ask("Jeton SOAP");
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Lister utilisateurs");
            System.out.println("2. Ajouter utilisateur");
            System.out.println("3. Modifier utilisateur");
            System.out.println("4. Supprimer utilisateur");
            System.out.println("5. Quitter");
            String choice = ask("Choix");

            switch (choice) {
                case "1" -> listUsers(token);
                case "2" -> addUser(token);
                case "3" -> updateUser(token);
                case "4" -> deleteUser(token);
                case "5" -> running = false;
                default -> System.out.println("Choix incorrect.");
            }
        }
    }

    private void listUsers(String token) throws Exception {
        Document response = call("listUsersRequest", tag("token", token));
        if (!success(response)) {
            System.out.println(text(response, "message"));
            return;
        }
        NodeList users = response.getElementsByTagNameNS(NS, "user");
        for (int i = 0; i < users.getLength(); i++) {
            var user = users.item(i);
            System.out.println(user.getTextContent().trim().replaceAll("\\s+", " "));
        }
    }

    private void addUser(String token) throws Exception {
        String body = userBody(token, false);
        Document response = call("addUserRequest", body);
        System.out.println(text(response, "message"));
    }

    private void updateUser(String token) throws Exception {
        String id = ask("Id");
        String body = tag("token", token) + tag("id", id) + userBody("", true);
        Document response = call("updateUserRequest", body);
        System.out.println(text(response, "message"));
    }

    private void deleteUser(String token) throws Exception {
        String id = ask("Id");
        Document response = call("deleteUserRequest", tag("token", token) + tag("id", id));
        System.out.println(text(response, "message"));
    }

    private String userBody(String token, boolean tokenAlreadyAdded) {
        StringBuilder body = new StringBuilder();
        if (!tokenAlreadyAdded) {
            body.append(tag("token", token));
        }
        body.append(tag("username", ask("Login utilisateur")));
        body.append(tag("password", ask("Mot de passe")));
        body.append(tag("fullName", ask("Nom complet")));
        body.append(tag("enabled", ask("Actif true/false")));
        body.append(tag("role", ask("Role ADMIN ou EDITOR")));
        return body.toString();
    }

    private Document call(String operation, String body) throws Exception {
        String envelope = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:act="%s">
                  <soapenv:Header/>
                  <soapenv:Body>
                    <act:%s>%s</act:%s>
                  </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(NS, operation, body, operation);

        HttpURLConnection connection = (HttpURLConnection) URI.create(SOAP_URL).toURL().openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
        connection.setDoOutput(true);
        try (OutputStream output = connection.getOutputStream()) {
            output.write(envelope.getBytes(StandardCharsets.UTF_8));
        }
        byte[] response = connection.getInputStream().readAllBytes();
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        return factory.newDocumentBuilder().parse(new ByteArrayInputStream(response));
    }

    private boolean success(Document document) {
        return Boolean.parseBoolean(text(document, "success"));
    }

    private String text(Document document, String tagName) {
        NodeList nodes = document.getElementsByTagNameNS(NS, tagName);
        if (nodes.getLength() == 0) {
            nodes = document.getElementsByTagName(tagName);
        }
        return nodes.getLength() == 0 ? "" : nodes.item(0).getTextContent();
    }

    private String tag(String name, String value) {
        return "<act:" + name + ">" + escape(value) + "</act:" + name + ">";
    }

    private String escape(String value) {
        return value == null ? "" : value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private String ask(String label) {
        System.out.print(label + " : ");
        return scanner.nextLine().trim();
    }
}
