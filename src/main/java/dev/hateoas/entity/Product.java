package dev.hateoas.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private String name;

    @NotNull
    private String description;

    @NotNull
    private Long price;

    @NotNull
    private Long stock;

    @Enumerated(EnumType.STRING)
    private Category category;

    @ManyToOne
    @NotNull
    private User seller;

    public void setSeller(User seller) {
        this.seller = seller;
        if (!seller.getProducts().contains(this)) {
            seller.getProducts().add(this);
        }
    }
}
