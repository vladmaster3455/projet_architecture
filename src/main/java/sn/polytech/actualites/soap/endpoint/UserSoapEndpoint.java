package sn.polytech.actualites.soap.endpoint;

import java.util.LinkedHashSet;
import javax.xml.transform.Source;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import sn.polytech.actualites.domain.entity.Role;
import sn.polytech.actualites.domain.entity.User;
import sn.polytech.actualites.dto.UserDto;
import sn.polytech.actualites.service.AuthTokenService;
import sn.polytech.actualites.service.UserService;

@Endpoint
public class UserSoapEndpoint {

    private final UserService userService;
    private final AuthTokenService authTokenService;

    public UserSoapEndpoint(UserService userService, AuthTokenService authTokenService) {
        this.userService = userService;
        this.authTokenService = authTokenService;
    }

    @PayloadRoot(namespace = SoapXml.NAMESPACE, localPart = "listUsersRequest")
    @ResponsePayload
    public Source listUsers(@RequestPayload Element request) {
        if (!validToken(request)) {
            return simpleResponse("listUsersResponse", false, "Jeton invalide");
        }
        Document document = SoapXml.newDocument("listUsersResponse");
        Element root = document.getDocumentElement();
        SoapXml.add(root, "success", true);
        Element users = document.createElementNS(SoapXml.NAMESPACE, "ns2:users");
        root.appendChild(users);
        for (User user : userService.findAll()) {
            appendUser(users, user);
        }
        return SoapXml.source(document);
    }

    @PayloadRoot(namespace = SoapXml.NAMESPACE, localPart = "addUserRequest")
    @ResponsePayload
    public Source addUser(@RequestPayload Element request) {
        if (!validToken(request)) {
            return simpleResponse("addUserResponse", false, "Jeton invalide");
        }
        UserDto dto = readUser(request);
        userService.create(dto);
        return simpleResponse("addUserResponse", true, "Utilisateur ajoute");
    }

    @PayloadRoot(namespace = SoapXml.NAMESPACE, localPart = "updateUserRequest")
    @ResponsePayload
    public Source updateUser(@RequestPayload Element request) {
        if (!validToken(request)) {
            return simpleResponse("updateUserResponse", false, "Jeton invalide");
        }
        Long id = Long.parseLong(SoapXml.text(request, "id"));
        userService.update(id, readUser(request));
        return simpleResponse("updateUserResponse", true, "Utilisateur modifie");
    }

    @PayloadRoot(namespace = SoapXml.NAMESPACE, localPart = "deleteUserRequest")
    @ResponsePayload
    public Source deleteUser(@RequestPayload Element request) {
        if (!validToken(request)) {
            return simpleResponse("deleteUserResponse", false, "Jeton invalide");
        }
        Long id = Long.parseLong(SoapXml.text(request, "id"));
        userService.delete(id);
        return simpleResponse("deleteUserResponse", true, "Utilisateur supprime");
    }

    private boolean validToken(Element request) {
        return authTokenService.isValid(SoapXml.text(request, "token"));
    }

    private UserDto readUser(Element request) {
        UserDto dto = new UserDto();
        dto.setUsername(SoapXml.text(request, "username"));
        dto.setPassword(SoapXml.text(request, "password"));
        dto.setFullName(SoapXml.text(request, "fullName"));
        dto.setEnabled(!"false".equalsIgnoreCase(SoapXml.text(request, "enabled")));
        LinkedHashSet<Role> roles = new LinkedHashSet<>();
        String roleText = SoapXml.text(request, "role");
        if ("ADMIN".equalsIgnoreCase(roleText)) {
            roles.add(Role.ADMIN);
        }
        roles.add(Role.EDITOR);
        dto.setRoles(roles);
        return dto;
    }

    private void appendUser(Element users, User user) {
        Document document = users.getOwnerDocument();
        Element item = document.createElementNS(SoapXml.NAMESPACE, "ns2:user");
        users.appendChild(item);
        SoapXml.add(item, "id", user.getId());
        SoapXml.add(item, "username", user.getUsername());
        SoapXml.add(item, "fullName", user.getFullName());
        SoapXml.add(item, "enabled", user.isEnabled());
        SoapXml.add(item, "roles", user.getRoles());
    }

    private Source simpleResponse(String rootName, boolean success, String message) {
        Document document = SoapXml.newDocument(rootName);
        Element root = document.getDocumentElement();
        SoapXml.add(root, "success", success);
        SoapXml.add(root, "message", message);
        return SoapXml.source(document);
    }
}
