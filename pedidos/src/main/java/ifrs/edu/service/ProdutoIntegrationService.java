package ifrs.edu.service;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import ifrs.edu.client.ProductClient;
import ifrs.edu.exception.ProdutoNaoEncontradoException;
import ifrs.edu.exception.ServicoProdutosIndisponivelException;
import ifrs.edu.modelo.Produto;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class ProdutoIntegrationService {

    private static final Logger LOG = Logger.getLogger(ProdutoIntegrationService.class);

    @Inject
    @RestClient
    ProductClient productClient;

    @Inject
    MeterRegistry registry;

    @Timeout(2000)
    @Retry(maxRetries = 2, delay = 300, abortOn = ProdutoNaoEncontradoException.class)
    @CircuitBreaker(
            requestVolumeThreshold = 4,
            failureRatio = 0.5,
            delay = 5000,
            skipOn = ProdutoNaoEncontradoException.class
    )
    @Fallback(
            fallbackMethod = "buscarProdutoObrigatorioFallback",
            skipOn = ProdutoNaoEncontradoException.class
    )
    public Produto buscarProdutoObrigatorio(Long idProduto) {
        return consultarProdutoRemoto(idProduto);
    }

    @Timeout(2000)
    @Retry(maxRetries = 2, delay = 300, abortOn = ProdutoNaoEncontradoException.class)
    @CircuitBreaker(
            requestVolumeThreshold = 4,
            failureRatio = 0.5,
            delay = 5000,
            skipOn = ProdutoNaoEncontradoException.class
    )
    @Fallback(
            fallbackMethod = "buscarProdutoParaConsultaFallback",
            skipOn = ProdutoNaoEncontradoException.class
    )
    public Produto buscarProdutoParaConsulta(Long idProduto) {
        return consultarProdutoRemoto(idProduto);
    }

    private Produto consultarProdutoRemoto(Long idProduto) {
        LOG.infof("Consultando produto id=%d no microsservico de produtos via REST Client", idProduto);
        try {
            Produto produto = productClient.get(idProduto);
            if (produto == null) {
                throw new ProdutoNaoEncontradoException(idProduto);
            }
            return produto;
        } catch (WebApplicationException ex) {
            if (ex.getResponse() != null && ex.getResponse().getStatus() == 404) {
                throw new ProdutoNaoEncontradoException(idProduto);
            }
            LOG.errorf("Erro HTTP ao consultar produto id=%d: status=%d",
                    idProduto, ex.getResponse() != null ? ex.getResponse().getStatus() : -1);
            throw ex;
        }
    }

    public Produto buscarProdutoObrigatorioFallback(Long idProduto) {
        LOG.errorf("Fallback acionado ao criar pedido: microsservico de produtos indisponivel para idProduto=%d",
                idProduto);
        registry.counter("pedidos_falha_integracao_total").increment();
        throw new ServicoProdutosIndisponivelException(
                "Nao foi possivel validar o produto id=" + idProduto
                        + " porque o microsservico de produtos esta indisponivel no momento.");
    }

    public Produto buscarProdutoParaConsultaFallback(Long idProduto) {
        LOG.warnf("Fallback acionado na consulta do pedido: retornando dados parciais para idProduto=%d",
                idProduto);
        registry.counter("pedidos_fallback_consulta_total").increment();
        return new Produto(idProduto, "Produto indisponivel no momento (fallback)", null);
    }
}
