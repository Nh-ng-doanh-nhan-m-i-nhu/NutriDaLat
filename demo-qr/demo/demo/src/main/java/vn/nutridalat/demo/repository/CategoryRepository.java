package vn.nutridalat.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.nutridalat.demo.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByNameIgnoreCase(String name);
}
