package ifrs.edu;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

import org.jboss.logging.Logger;

import ifrs.edu.dto.ErroResponse;
import ifrs.edu.dto.TokenRequest;
import ifrs.edu.dto.TokenResponse;
import io.micrometer.core.instrument.MeterRegistry;
import io.smallrye.jwt.build.Jwt;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    private static final Logger LOG = Logger.getLogger(AuthResource.class);
    private static final long EXPIRACAO_SEGUNDOS = 7200L;

    private record UsuarioDemo(String senha, Set<String> perfis) {
    }

    private static final Map<String, UsuarioDemo> USUARIOS_DEMO = Map.of(
            "admin", new UsuarioDemo("admin123", Set.of("ADMIN", "USER")),
            "cliente", new UsuarioDemo("cliente123", Set.of("USER"))
    );

    @Inject
    MeterRegistry registry;

    @POST
    @Path("/token")
    @PermitAll
    public Response gerarToken(@Valid TokenRequest request) {
        UsuarioDemo usuario = USUARIOS_DEMO.get(request.usuario());
        if (usuario == null || !usuario.senha().equals(request.senha())) {
            LOG.warnf("Tentativa de autenticacao falhou para usuario=%s", request.usuario());
            registry.counter("auth_falhas_total").increment();
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(ErroResponse.of(401, "Unauthorized", "Usuario ou senha invalidos"))
                    .build();
        }

        String token = Jwt.upn(request.usuario())
                .groups(usuario.perfis())
                .expiresIn(Duration.ofSeconds(EXPIRACAO_SEGUNDOS))
                .sign();

        registry.counter("auth_tokens_gerados_total").increment();
        LOG.infof("Token JWT gerado com sucesso para usuario=%s com perfis=%s",
                request.usuario(), usuario.perfis());

        return Response.ok(new TokenResponse(
                token,
                "Bearer",
                request.usuario(),
                usuario.perfis(),
                EXPIRACAO_SEGUNDOS
        )).build();
    }
}
