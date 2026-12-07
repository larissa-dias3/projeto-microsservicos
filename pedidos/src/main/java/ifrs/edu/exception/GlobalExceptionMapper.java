package ifrs.edu.exception;

import java.util.stream.Collectors;

import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import ifrs.edu.dto.ErroResponse;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

public class GlobalExceptionMapper {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionMapper.class);

    @ServerExceptionMapper
    public Response mapNotFound(NotFoundException ex) {
        String mensagem = ex.getMessage() != null ? ex.getMessage() : "Recurso nao encontrado";
        LOG.warnf("Recurso nao encontrado: %s", mensagem);
        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(ErroResponse.of(404, "Not Found", mensagem))
                .build();
    }

    @ServerExceptionMapper
    public Response mapProdutoNaoEncontrado(ProdutoNaoEncontradoException ex) {
        LOG.warnf("Produto inexistente na integracao: %s", ex.getMessage());
        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(ErroResponse.of(404, "Product Not Found", ex.getMessage()))
                .build();
    }

    @ServerExceptionMapper
    public Response mapServicoProdutosIndisponivel(ServicoProdutosIndisponivelException ex) {
        LOG.errorf("Servico de produtos indisponivel: %s", ex.getMessage());
        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                .type(MediaType.APPLICATION_JSON)
                .entity(ErroResponse.of(503, "Service Unavailable", ex.getMessage()))
                .build();
    }

    @ServerExceptionMapper
    public Response mapConstraintViolation(ConstraintViolationException ex) {
        String detalhes = ex.getConstraintViolations().stream()
                .map(v -> v.getMessage())
                .collect(Collectors.joining("; "));
        LOG.warnf("Erro de validacao: %s", detalhes);
        return Response.status(422)
                .type(MediaType.APPLICATION_JSON)
                .entity(ErroResponse.of(422, "Unprocessable Entity", detalhes))
                .build();
    }

    @ServerExceptionMapper
    public Response mapIllegalArgument(IllegalArgumentException ex) {
        LOG.warnf("Requisicao invalida: %s", ex.getMessage());
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(ErroResponse.of(400, "Bad Request", ex.getMessage()))
                .build();
    }

    @ServerExceptionMapper
    public Response mapWebApplication(WebApplicationException ex) {
        int status = ex.getResponse() != null ? ex.getResponse().getStatus() : 500;
        String mensagem = ex.getMessage() != null ? ex.getMessage() : "Erro ao processar requisicao";
        LOG.warnf("Erro HTTP %d: %s", status, mensagem);
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(ErroResponse.of(status, "Request Error", mensagem))
                .build();
    }
}
