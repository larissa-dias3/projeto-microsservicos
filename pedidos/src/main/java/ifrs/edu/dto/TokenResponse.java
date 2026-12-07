package ifrs.edu.dto;

import java.util.Set;

public record TokenResponse(
        String token,
        String tipo,
        String usuario,
        Set<String> perfis,
        long expiraEmSegundos
) {
}
