package com.zest.zest.repository;

import com.zest.zest.entity.Item;
import com.zest.zest.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    Page<Item> findByProduct(Product product, Pageable pageable);
}
