package ifrs.edu.client;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.rest.client.ext.ClientHeadersFactory;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;

@ApplicationScoped
public class JwtPropagationHeadersFactory implements ClientHeadersFactory {

    @Inject
    JsonWebToken jwt;

    @Override
    public MultivaluedMap<String, String> update(
            MultivaluedMap<String, String> incomingHeaders,
            MultivaluedMap<String, String> clientOutgoingHeaders) {
        MultivaluedMap<String, String> result = new MultivaluedHashMap<>();
        String authHeader = incomingHeaders != null ? incomingHeaders.getFirst("Authorization") : null;
        if (authHeader != null && !authHeader.isBlank()) {
            result.putSingle("Authorization", authHeader);
        } else if (jwt != null && jwt.getRawToken() != null && !jwt.getRawToken().isBlank()) {
            result.putSingle("Authorization", "Bearer " + jwt.getRawToken());
        }
        return result;
    }
}
