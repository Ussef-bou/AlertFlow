    package com.alertflow.registre_destinataires.repository;

    import com.alertflow.registre_destinataires.entity.UserSkill;
    import com.alertflow.registre_destinataires.entity.UserSkillId;
    import org.springframework.data.jpa.repository.JpaRepository;
    import org.springframework.data.jpa.repository.Modifying;
    import org.springframework.data.jpa.repository.Query;
    import org.springframework.data.repository.query.Param;
    import org.springframework.stereotype.Repository;

    import java.util.List;
    import java.util.UUID;

    @Repository
    public interface UserSkillRepository extends JpaRepository<UserSkill, UserSkillId> {

        List<UserSkill> findByUserId(UUID userId);

        List<UserSkill> findBySkillId(UUID skillId);

        @Modifying
        @Query("DELETE FROM UserSkill us WHERE us.userId = :userId")
        void deleteAllByUserId(@Param("userId") UUID userId);

        @Query("SELECT us.skillId FROM UserSkill us WHERE us.userId = :userId")
        List<UUID> findSkillIdsByUserId(@Param("userId") UUID userId);
    }