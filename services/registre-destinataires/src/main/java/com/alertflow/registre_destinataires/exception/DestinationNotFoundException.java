package com.alertflow.registre_destinataires.exception;

import java.util.UUID;


public class DestinationNotFoundException extends RuntimeException {

    public DestinationNotFoundException(String message) {
        super(message);
    }

    public DestinationNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public static DestinationNotFoundException forDepartment(String departmentName) {
        return new DestinationNotFoundException(
                String.format("Département non trouvé : %s", departmentName)
        );
    }

    public static DestinationNotFoundException forUser(UUID userId) {
        return new DestinationNotFoundException(
                String.format("Utilisateur non trouvé : %s", userId)
        );
    }

    public static DestinationNotFoundException forOnCall(UUID departmentId, int level) {
        return new DestinationNotFoundException(
                String.format("Aucun membre d'astreinte trouvé pour le département %s au niveau %d",
                        departmentId, level)
        );
    }
}