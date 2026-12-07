package ifrs.edu.modelo;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "itens_pedido")
public class ItemPedido extends PanacheEntity {

    @NotNull(message = "idProduto e obrigatorio")
    @Positive(message = "idProduto deve ser maior que zero")
    @Column(name = "id_produto", nullable = false)
    public Long idProduto;

    @NotNull(message = "quantidade e obrigatoria")
    @Positive(message = "quantidade deve ser maior que zero")
    @Column(nullable = false)
    public Integer quantidade;
}
