package ifrs.edu.exception;

public class ProdutoNaoEncontradoException extends RuntimeException {
    public ProdutoNaoEncontradoException(Long idProduto) {
        super("Produto nao encontrado no catalogo com id: " + idProduto);
    }
}
