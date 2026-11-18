package vn.nutridalat.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.nutridalat.demo.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
    boolean existsByCode(String code);

    Optional<Order> findByCode(String code);

    boolean existsByPaymentRef(String paymentRef);

    Optional<Order> findByCodeAndPhone(String code, String phone);

    List<Order> findAllByOrderByCreatedAtDesc();
}
