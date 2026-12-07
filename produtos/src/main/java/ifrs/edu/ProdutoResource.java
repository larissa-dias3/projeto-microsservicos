package ifrs.edu;

import java.net.URI;
import java.util.List;

import org.jboss.logging.Logger;

import ifrs.edu.model.Produto;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/produtos")
@Produces(MediaType.APPLICATION_JSON)
public class ProdutoResource {

    private static final Logger LOG = Logger.getLogger(ProdutoResource.class);

    @Inject
    MeterRegistry registry;

    @GET
    @RolesAllowed({ "USER", "ADMIN" })
    public List<Produto> list() {
        LOG.info("Listando todos os produtos cadastrados");
        registry.counter("produtos_listagens_total").increment();
        return Produto.listAll();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({ "USER", "ADMIN" })
    public Produto get(@PathParam("id") Long id) {
        LOG.infof("Buscando produto por id=%d", id);
        Produto entidadeProduto = Produto.findById(id);
        if (entidadeProduto == null) {
            throw new NotFoundException("Produto nao encontrado com id: " + id);
        }
        registry.counter("produtos_consultados_total").increment();
        return entidadeProduto;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    @RolesAllowed("ADMIN")
    public Response create(@Valid Produto newProduto) {
        if (newProduto == null) {
            throw new WebApplicationException("Corpo da requisicao nao pode ser nulo", 400);
        }
        if (newProduto.id != null) {
            throw new WebApplicationException("Id deve ser nulo ao cadastrar um novo produto", 422);
        }
        Produto.persist(newProduto);
        registry.counter("produtos_criados_total").increment();
        LOG.infof("Produto criado com sucesso: id=%d, nome=%s, preco=%.2f",
                newProduto.id, newProduto.nome, newProduto.preco);
        return Response.created(URI.create("/produtos/" + newProduto.id))
                .entity(newProduto)
                .build();
    }
}
