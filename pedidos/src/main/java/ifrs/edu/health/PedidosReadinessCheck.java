package ifrs.edu.health;

import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.HealthCheckResponseBuilder;
import org.eclipse.microprofile.health.Readiness;
import org.jboss.logging.Logger;

import ifrs.edu.modelo.Pedido;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@Readiness
@ApplicationScoped
public class PedidosReadinessCheck implements HealthCheck {

    private static final Logger LOG = Logger.getLogger(PedidosReadinessCheck.class);

    @Override
    @Transactional
    public HealthCheckResponse call() {
        HealthCheckResponseBuilder builder = HealthCheckResponse.named("pedidos-readiness");
        try {
            long totalPedidos = Pedido.count();
            return builder.up()
                    .withData("database", "reachable")
                    .withData("pedidosCadastrados", totalPedidos)
                    .build();
        } catch (Exception e) {
            LOG.error("Falha na verificacao de prontidao do banco de pedidos", e);
            return builder.down()
                    .withData("database", "unreachable")
                    .withData("error", e.getMessage())
                    .build();
        }
    }
}
