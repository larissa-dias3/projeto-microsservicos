package ifrs.edu.client;

import org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import ifrs.edu.modelo.Produto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/produtos")
@RegisterRestClient(configKey = "produto-chave")
@RegisterClientHeaders(JwtPropagationHeadersFactory.class)
@ApplicationScoped
public interface ProductClient {

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    Produto get(@PathParam("id") Long id);
}
