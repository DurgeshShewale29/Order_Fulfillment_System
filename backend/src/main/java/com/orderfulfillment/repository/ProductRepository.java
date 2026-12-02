package com.orderfulfillment.repository;

import com.orderfulfillment.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, Long id);

    /**
     * Optional filters: a null categoryId/active means "don't filter on it".
     * {@code namePattern} is a lower-cased LIKE pattern ("%" matches everything).
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE :namePattern "
            + "AND (:categoryId IS NULL OR p.category.id = :categoryId) "
            + "AND (:active IS NULL OR p.active = :active)")
    Page<Product> search(@Param("namePattern") String namePattern,
                         @Param("categoryId") Long categoryId,
                         @Param("active") Boolean active,
                         Pageable pageable);
}
