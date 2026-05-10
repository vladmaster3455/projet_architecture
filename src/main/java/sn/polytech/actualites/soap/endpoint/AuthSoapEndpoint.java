package sn.polytech.actualites.soap.endpoint;

import javax.xml.transform.Source;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import sn.polytech.actualites.dto.LoginResponse;
import sn.polytech.actualites.service.AuthService;

@Endpoint
public class AuthSoapEndpoint {

    private final AuthService authService;

    public AuthSoapEndpoint(AuthService authService) {
        this.authService = authService;
    }

    @PayloadRoot(namespace = SoapXml.NAMESPACE, localPart = "authenticateRequest")
    @ResponsePayload
    public Source authenticate(@RequestPayload Element request) {
        LoginResponse result = authService.authenticate(
                SoapXml.text(request, "username"),
                SoapXml.text(request, "password"));

        Document document = SoapXml.newDocument("authenticateResponse");
        Element root = document.getDocumentElement();
        SoapXml.add(root, "authenticated", result.isAuthenticated());
        SoapXml.add(root, "admin", result.isAdmin());
        SoapXml.add(root, "message", result.getMessage());
        return SoapXml.source(document);
    }
}
