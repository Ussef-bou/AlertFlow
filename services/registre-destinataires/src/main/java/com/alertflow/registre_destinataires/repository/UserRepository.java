package com.alertflow.registre_destinataires.repository;

import com.alertflow.registre_destinataires.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    List<User> findByDepartmentId(UUID departmentId);

    List<User> findByRole(String role);

    List<User> findByAvailabilityStatus(String status);

    @Query("SELECT u FROM User u JOIN u.skills s WHERE s.id = :skillId")
    List<User> findUsersBySkillId(@Param("skillId") UUID skillId);

    @Query("SELECT u FROM User u WHERE u.department.id = :departmentId AND u.availabilityStatus = 'AVAILABLE'")
    List<User> findAvailableUsersByDepartment(@Param("departmentId") UUID departmentId);
    @Query("""
    SELECT u
    FROM User u
    JOIN u.skills s
    WHERE u.department.id = :departmentId
      AND s.name = :skillName
      AND u.availabilityStatus = 'AVAILABLE'
""")
    List<User> findAvailableUsersByDepartmentAndSkill(
            @Param("departmentId") UUID departmentId,
            @Param("skillName") String skillName
    );
}