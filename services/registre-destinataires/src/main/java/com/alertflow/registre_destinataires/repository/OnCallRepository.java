    package com.alertflow.registre_destinataires.repository;

    import com.alertflow.registre_destinataires.entity.OnCall;
    import org.springframework.data.jpa.repository.JpaRepository;
    import org.springframework.data.jpa.repository.Query;
    import org.springframework.data.repository.query.Param;
    import org.springframework.stereotype.Repository;

    import java.time.Instant;
    import java.util.List;
    import java.util.Optional;
    import java.util.UUID;
    @Repository
    public interface OnCallRepository extends JpaRepository<OnCall, UUID> {

        List<OnCall> findByUserId(UUID userId);

        List<OnCall> findByDepartmentId(UUID departmentId);


        @Query(value = """
        SELECT o.* FROM astreintes o 
        WHERE o.department_id = :departmentId 
          AND o.escalation_level = :level 
          AND :now BETWEEN o.starts_at AND o.ends_at 
        LIMIT 1
        """, nativeQuery = true)
        Optional<OnCall> findActiveOnCallByDepartmentAndLevel(
                @Param("departmentId") UUID departmentId,
                @Param("level") Integer level,
                @Param("now") Instant now
        );

        @Query("SELECT o FROM OnCall o WHERE o.department.id = :departmentId AND :now BETWEEN o.startsAt AND o.endsAt ORDER BY o.escalationLevel ASC")
        List<OnCall> findActiveOnCallsByDepartment(@Param("departmentId") UUID departmentId, @Param("now") Instant now);

        @Query("SELECT o FROM OnCall o WHERE o.department.id = :departmentId AND o.escalationLevel = :level AND :now < o.endsAt ORDER BY o.startsAt ASC")
        List<OnCall> findNextOnCallsByDepartmentAndLevel(
                @Param("departmentId") UUID departmentId,
                @Param("level") Integer level,
                @Param("now") Instant now
        );
    }