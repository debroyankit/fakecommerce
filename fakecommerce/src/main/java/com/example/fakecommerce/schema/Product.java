package com.example.fakecommerce.schema;

import java.math.BigDecimal;
import jakarta.persistence.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "products")

public class Product extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.LAZY)      // ← was: private String category
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    private String image;
    private String rating;

}
