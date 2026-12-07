package ifrs.edu;

import java.net.URI;
import java.util.List;

import ifrs.edu.dto.PedidoDetalheDTO;
import ifrs.edu.modelo.Pedido;
import ifrs.edu.service.PedidoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/pedidos")
@Produces(MediaType.APPLICATION_JSON)
public class PedidoResource {

    @Inject
    PedidoService pedidoService;

    @GET
    @RolesAllowed({ "USER", "ADMIN" })
    public List<Pedido> list() {
        return pedidoService.listarTodos();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({ "USER", "ADMIN" })
    public PedidoDetalheDTO get(@PathParam("id") Long id) {
        return pedidoService.buscarPorIdDetalhado(id);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({ "USER", "ADMIN" })
    public Response create(@Valid Pedido novoPedido) {
        PedidoDetalheDTO criado = pedidoService.criarPedido(novoPedido);
        return Response.created(URI.create("/pedidos/" + criado.id()))
                .entity(criado)
                .build();
    }
}
