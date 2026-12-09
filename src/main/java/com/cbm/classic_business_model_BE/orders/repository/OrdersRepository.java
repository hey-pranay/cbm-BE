package com.cbm.classic_business_model_BE.orders.repository;

import com.cbm.classic_business_model_BE.orders.entity.Orders;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public interface OrdersRepository extends JpaRepository<Orders, Integer>, JpaSpecificationExecutor<Orders> {

    List<Orders> findByCustomerNumber(int customerNumber);

    List<Orders> findByStatusIgnoreCaseContaining(String status);

    default List<Orders> searchOrders(
            String query,
            Integer orderNumber,
            Integer customerNumber,
            String status
    ) {
        Specification<Orders> spec = (root, cq, cb) -> {
            List<Predicate> orPredicates = new ArrayList<>();

            if (orderNumber != null) {
                orPredicates.add(cb.equal(root.get("orderNumber"), orderNumber));
            }

            if (customerNumber != null) {
                orPredicates.add(cb.equal(root.get("customerNumber"), customerNumber));
            }

            if (status != null && !status.isBlank()) {
                orPredicates.add(
                        cb.like(cb.lower(root.get("status")), "%" + status.toLowerCase() + "%")
                );
            }

            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.toLowerCase() + "%";
                orPredicates.add(
                        cb.or(
                                cb.like(cb.lower(root.get("status")), pattern),
                                cb.like(
                                        cb.lower(cb.coalesce(root.get("comments"), cb.literal(""))),
                                        pattern
                                ),
                                cb.like(root.get("orderNumber").as(String.class), pattern),
                                cb.like(root.get("customerNumber").as(String.class), pattern)
                        )
                );
            }

            if (cq != null) {
                cq.orderBy(cb.asc(root.get("orderNumber")));
            }

            if (orPredicates.isEmpty()) {
                return cb.conjunction();
            }

            return cb.or(orPredicates.toArray(new Predicate[0]));
        };

        return findAll(spec);
    }
}