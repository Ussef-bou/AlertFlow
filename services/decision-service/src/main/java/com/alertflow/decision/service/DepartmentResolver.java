package com.alertflow.decision.service;

import com.alertflow.decision.exception.DecisionProcessingException;
import com.alertflow.decision.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DepartmentResolver {

    private final DepartmentRepository departmentRepository;

    public DepartmentResolver(
            DepartmentRepository departmentRepository
    ) {
        this.departmentRepository = departmentRepository;
    }

    public UUID resolve(String departmentName) {

        if (departmentName == null
                || departmentName.isBlank()) {

            throw new DecisionProcessingException(
                    "Department is required"
            );
        }

        return departmentRepository
                .findActiveIdByName(departmentName)
                .orElseThrow(() ->
                        new DecisionProcessingException(
                                "Active department not found: "
                                        + departmentName
                        )
                );
    }
}