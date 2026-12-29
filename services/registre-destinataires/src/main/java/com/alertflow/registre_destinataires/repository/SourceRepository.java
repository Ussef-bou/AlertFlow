    package com.alertflow.registre_destinataires.repository;

    import com.alertflow.registre_destinataires.entity.Source;
    import org.springframework.data.jpa.repository.JpaRepository;
    import org.springframework.stereotype.Repository;

    import java.util.List;
    import java.util.Optional;
    import java.util.UUID;

    @Repository
    public interface SourceRepository extends JpaRepository<Source, UUID> {
        Optional<Source> findByName(String name);
        List<Source> findByDepartmentId(UUID departmentId);
        List<Source> findByActiveTrue();
    }