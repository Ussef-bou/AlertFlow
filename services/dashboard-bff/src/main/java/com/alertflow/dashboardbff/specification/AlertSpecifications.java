package com.alertflow.dashboardbff.specification;

import com.alertflow.dashboardbff.entity.Alert;
import com.alertflow.dashboardbff.entity.Department;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class AlertSpecifications {

    private AlertSpecifications() {
    }

    public static Specification<Alert> withFilters(String search,
                                                     String severity,
                                                     String departmentName,
                                                     String status,
                                                     Boolean unassigned) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }

            if (severity != null && !severity.isBlank()) {
                predicates.add(cb.equal(root.get("severity"), severity.toUpperCase()));
            }

            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), status.toUpperCase()));
            }

            if (departmentName != null && !departmentName.isBlank()) {
                jakarta.persistence.criteria.Join<Alert, Department> departmentJoin = root.join("department");
                predicates.add(cb.equal(cb.lower(departmentJoin.get("name")), departmentName.toLowerCase()));
            }

            if (unassigned != null) {
                Predicate noAssignee = cb.and(
                        cb.isNull(root.get("assignedUserId")),
                        cb.isNull(root.get("assignedAutomationId"))
                );
                predicates.add(unassigned ? noAssignee : cb.not(noAssignee));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
