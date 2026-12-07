package ifrs.edu.health;

import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.HealthCheckResponseBuilder;
import org.eclipse.microprofile.health.Readiness;
import org.jboss.logging.Logger;

import ifrs.edu.model.Produto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@Readiness
@ApplicationScoped
public class ProdutosReadinessCheck implements HealthCheck {

    private static final Logger LOG = Logger.getLogger(ProdutosReadinessCheck.class);

    @Override
    @Transactional
    public HealthCheckResponse call() {
        HealthCheckResponseBuilder builder = HealthCheckResponse.named("produtos-readiness");
        try {
            long totalProdutos = Produto.count();
            return builder.up()
                    .withData("database", "reachable")
                    .withData("produtosCadastrados", totalProdutos)
                    .build();
        } catch (Exception e) {
            LOG.error("Falha na verificacao de prontidao do banco de produtos", e);
            return builder.down()
                    .withData("database", "unreachable")
                    .withData("error", e.getMessage())
                    .build();
        }
    }
}
