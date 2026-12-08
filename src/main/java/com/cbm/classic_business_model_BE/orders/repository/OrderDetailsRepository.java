package com.cbm.classic_business_model_BE.orders.repository;

import com.cbm.classic_business_model_BE.orders.entity.OrderDetails;
import com.cbm.classic_business_model_BE.orders.entity.OrderDetailsId;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public interface OrderDetailsRepository
        extends JpaRepository<OrderDetails, OrderDetailsId>, JpaSpecificationExecutor<OrderDetails> {

    List<OrderDetails> findByIdOrderNumber(int orderNumber);

    List<OrderDetails> findByIdProductCode(String productCode);

    List<OrderDetails> findByIdOrderNumberOrderByOrderLineNumberAsc(int orderNumber);

    default List<OrderDetails> searchOrderDetails(
            String query,
            Integer orderNumber,
            String productCode
    ) {
        Specification<OrderDetails> spec = (root, cq, cb) -> {
            List<Predicate> orPredicates = new ArrayList<>();

            if (orderNumber != null) {
                orPredicates.add(cb.equal(root.get("id").get("orderNumber"), orderNumber));
            }

            if (productCode != null && !productCode.isBlank()) {
                orPredicates.add(
                        cb.like(
                                cb.lower(root.get("id").get("productCode")),
                                "%" + productCode.toLowerCase() + "%"
                        )
                );
            }

            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.toLowerCase() + "%";
                orPredicates.add(
                        cb.or(
                                cb.like(cb.lower(root.get("id").get("productCode")), pattern),
                                cb.like(root.get("id").get("orderNumber").as(String.class), pattern),
                                cb.like(root.get("quantityOrdered").as(String.class), pattern),
                                cb.like(root.get("priceEach").as(String.class), pattern),
                                cb.like(root.get("orderLineNumber").as(String.class), pattern)
                        )
                );
            }

            if (cq != null) {
                cq.orderBy(
                        cb.asc(root.get("id").get("orderNumber")),
                        cb.asc(root.get("orderLineNumber"))
                );
            }

            if (orPredicates.isEmpty()) {
                return cb.conjunction();
            }

            return cb.or(orPredicates.toArray(new Predicate[0]));
        };

        return findAll(spec);
    }
}