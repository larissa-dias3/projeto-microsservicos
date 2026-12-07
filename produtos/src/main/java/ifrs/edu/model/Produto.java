package ifrs.edu.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "produtos")
public class Produto extends PanacheEntity {

    @NotBlank(message = "Nome do produto e obrigatorio")
    @Column(nullable = false)
    public String nome;

    @NotNull(message = "Preco do produto e obrigatorio")
    @Positive(message = "Preco do produto deve ser maior que zero")
    @Column(nullable = false)
    public Double preco;
}
