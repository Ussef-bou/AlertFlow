        package com.alertflow.registre_destinataires.dto;

        import jakarta.validation.constraints.Email;
        import jakarta.validation.constraints.NotBlank;
        import jakarta.validation.constraints.NotNull;
        import lombok.AllArgsConstructor;
        import lombok.Builder;
        import lombok.Data;
        import lombok.NoArgsConstructor;

        import java.time.Instant;
        import java.util.List;
        import java.util.UUID;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public class UserDto {

            private UUID id;

            @NotBlank(message = "Le nom complet est obligatoire")
            private String fullName;

            @NotBlank(message = "L'email est obligatoire")
            @Email(message = "L'email doit être valide")
            private String email;

            @NotBlank(message = "Le rôle est obligatoire")
            private String role;

            @NotBlank(message = "Le statut de disponibilité est obligatoire")
            private String availabilityStatus;

            private Instant createdAt;

            @NotNull(message = "L'ID du département est obligatoire")
            private UUID departmentId;

            private String departmentName;

            private List<UUID> skillIds;

            private List<String> skillNames;
        }