package ifrs.edu.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.jboss.logging.Logger;

import ifrs.edu.dto.ItemPedidoDetalheDTO;
import ifrs.edu.dto.PedidoDetalheDTO;
import ifrs.edu.exception.ProdutoNaoEncontradoException;
import ifrs.edu.modelo.ItemPedido;
import ifrs.edu.modelo.Pedido;
import ifrs.edu.modelo.Produto;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class PedidoService {

    private static final Logger LOG = Logger.getLogger(PedidoService.class);

    @Inject
    ProdutoIntegrationService produtoIntegrationService;

    @Inject
    MeterRegistry registry;

    public List<Pedido> listarTodos() {
        LOG.info("Listando todos os pedidos cadastrados");
        registry.counter("pedidos_listagens_total").increment();
        return Pedido.listAll();
    }

    public PedidoDetalheDTO buscarPorIdDetalhado(Long id) {
        LOG.infof("Buscando detalhes do pedido id=%d", id);
        Pedido pedido = Pedido.findById(id);
        if (pedido == null) {
            throw new NotFoundException("Pedido nao encontrado com id: " + id);
        }

        List<ItemPedidoDetalheDTO> itensDetalhados = new ArrayList<>();
        BigDecimal totalCalculado = BigDecimal.ZERO;
        boolean todosDisponiveis = true;

        for (ItemPedido item : pedido.itens) {
            Produto produto;
            boolean disponivel = true;
            try {
                produto = produtoIntegrationService.buscarProdutoParaConsulta(item.idProduto);
                if (produto.preco() == null) {
                    disponivel = false;
                }
            } catch (ProdutoNaoEncontradoException ex) {
                LOG.warnf("Produto id=%d do pedido id=%d nao existe mais no catalogo", item.idProduto, id);
                produto = new Produto(item.idProduto, "Produto removido do catalogo", null);
                disponivel = false;
            }

            Double subtotal = null;
            if (produto.preco() != null) {
                BigDecimal sub = BigDecimal.valueOf(produto.preco())
                        .multiply(BigDecimal.valueOf(item.quantidade));
                totalCalculado = totalCalculado.add(sub);
                subtotal = sub.setScale(2, RoundingMode.HALF_UP).doubleValue();
            } else {
                todosDisponiveis = false;
            }

            itensDetalhados.add(new ItemPedidoDetalheDTO(
                    item.id,
                    item.idProduto,
                    produto.nome(),
                    produto.preco(),
                    item.quantidade,
                    subtotal,
                    disponivel
            ));
        }

        Double valorTotal = todosDisponiveis
                ? totalCalculado.setScale(2, RoundingMode.HALF_UP).doubleValue()
                : null;

        registry.counter("pedidos_consultados_total").increment();
        return new PedidoDetalheDTO(
                pedido.id,
                pedido.data,
                valorTotal,
                itensDetalhados
        );
    }

    @Transactional
    public PedidoDetalheDTO criarPedido(Pedido novoPedido) {
        if (novoPedido == null) {
            throw new WebApplicationException("Corpo da requisicao nao pode ser nulo", 400);
        }
        if (novoPedido.id != null) {
            throw new WebApplicationException("Id deve ser nulo ao criar um novo pedido", 422);
        }

        LOG.infof("Iniciando criacao de pedido com %d item(ns)", novoPedido.itens.size());

        BigDecimal totalCalculado = BigDecimal.ZERO;
        List<Produto> produtosValidados = new ArrayList<>();

        for (ItemPedido item : novoPedido.itens) {
            if (item.id != null) {
                throw new WebApplicationException("Id do item deve ser nulo ao criar um pedido", 422);
            }
            Produto produto = produtoIntegrationService.buscarProdutoObrigatorio(item.idProduto);
            produtosValidados.add(produto);

            BigDecimal subtotal = BigDecimal.valueOf(produto.preco())
                    .multiply(BigDecimal.valueOf(item.quantidade));
            totalCalculado = totalCalculado.add(subtotal);
        }

        novoPedido.data = LocalDateTime.now();
        Pedido.persist(novoPedido);

        Double valorTotal = totalCalculado.setScale(2, RoundingMode.HALF_UP).doubleValue();
        registry.counter("pedidos_criados_total").increment();
        LOG.infof("Pedido id=%d criado com sucesso. Total=R$ %.2f", novoPedido.id, valorTotal);

        List<ItemPedidoDetalheDTO> itensDetalhados = new ArrayList<>();
        for (int i = 0; i < novoPedido.itens.size(); i++) {
            ItemPedido item = novoPedido.itens.get(i);
            Produto produto = produtosValidados.get(i);
            Double subtotal = BigDecimal.valueOf(produto.preco())
                    .multiply(BigDecimal.valueOf(item.quantidade))
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
            itensDetalhados.add(new ItemPedidoDetalheDTO(
                    item.id,
                    item.idProduto,
                    produto.nome(),
                    produto.preco(),
                    item.quantidade,
                    subtotal,
                    true
            ));
        }

        return new PedidoDetalheDTO(
                novoPedido.id,
                novoPedido.data,
                valorTotal,
                itensDetalhados
        );
    }
}
