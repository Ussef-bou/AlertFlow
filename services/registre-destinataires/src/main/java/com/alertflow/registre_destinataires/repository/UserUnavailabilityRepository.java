    package com.alertflow.registre_destinataires.repository;

    import com.alertflow.registre_destinataires.entity.UserUnavailability;
    import org.springframework.data.jpa.repository.JpaRepository;
    import org.springframework.data.jpa.repository.Query;
    import org.springframework.data.repository.query.Param;
    import org.springframework.stereotype.Repository;

    import java.time.Instant;
    import java.util.List;
    import java.util.UUID;

    @Repository
    public interface UserUnavailabilityRepository extends JpaRepository<UserUnavailability, UUID> {

        List<UserUnavailability> findByUserId(UUID userId);

        @Query("SELECT u FROM UserUnavailability u WHERE u.user.id = :userId AND :now BETWEEN u.startsAt AND u.endsAt")
        List<UserUnavailability> findActiveByUserId(@Param("userId") UUID userId, @Param("now") Instant now);

        @Query("SELECT u.user.id FROM UserUnavailability u WHERE :now BETWEEN u.startsAt AND u.endsAt")
        List<UUID> findUnavailableUserIds(@Param("now") Instant now);
    }