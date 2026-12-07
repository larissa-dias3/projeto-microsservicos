package ifrs.edu.dto;

public record ItemPedidoDetalheDTO(
        Long id,
        Long idProduto,
        String nomeProduto,
        Double precoUnitario,
        Integer quantidade,
        Double subtotal,
        boolean produtoDisponivel
) {
}
