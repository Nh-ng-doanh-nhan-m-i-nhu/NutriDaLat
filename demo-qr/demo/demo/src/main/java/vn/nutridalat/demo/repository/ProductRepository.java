package vn.nutridalat.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.nutridalat.demo.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("select coalesce(max(p.id), 0) from Product p")
    Long findMaxId();

    long countByCategory(String category);

    @Modifying
    @Query("update Product p set p.category = :to where p.category = :from")
    int renameCategory(@Param("from") String from, @Param("to") String to);
}
