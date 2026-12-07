package ifrs.edu.dto;

import java.time.LocalDateTime;
import java.util.List;

public record PedidoDetalheDTO(
        Long id,
        LocalDateTime data,
        Double valorTotal,
        List<ItemPedidoDetalheDTO> itens
) {
}
