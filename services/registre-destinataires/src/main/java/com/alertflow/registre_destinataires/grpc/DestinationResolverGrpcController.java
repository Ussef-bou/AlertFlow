package com.alertflow.registre_destinataires.grpc;

import com.alertflow.registre_destinataires.dto.DestinationResolverRequest;
import com.alertflow.registre_destinataires.dto.DestinationResolverResponse;
import com.alertflow.registre_destinataires.entity.User;
import com.alertflow.registre_destinataires.repository.UserRepository;
import com.alertflow.registre_destinataires.service.DestinationResolverService;
import com.omninetworks.alerting.v1.DestinationResolverGrpc;
import com.omninetworks.alerting.v1.GetUserContactRequest;
import com.omninetworks.alerting.v1.GetUserContactResponse;
import com.omninetworks.alerting.v1.ResolveDestinationRequest;
import com.omninetworks.alerting.v1.ResolveDestinationResponse;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.UUID;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class DestinationResolverGrpcController
        extends DestinationResolverGrpc.DestinationResolverImplBase {

    private final DestinationResolverService destinationResolverService;
    private final UserRepository userRepository;

    @Override
    public void resolveDestination(
            ResolveDestinationRequest request,
            StreamObserver<ResolveDestinationResponse> responseObserver
    ) {

        log.info(
                "gRPC: Demande de résolution de destinataire - département={}, niveau={}, compétence={}",
                request.getDepartment(),
                request.getEscalationLevel(),
                request.getRequiredSkill()
        );

        try {

            DestinationResolverRequest internalRequest =
                    DestinationResolverRequest.builder()
                            .department(request.getDepartment())
                            .escalationLevel(request.getEscalationLevel())
                            .requiredSkill(request.getRequiredSkill())
                            .ignoreUnavailability(
                                    request.getIgnoreUnavailability()
                            )
                            .build();

            DestinationResolverResponse internalResponse =
                    destinationResolverService.resolveDestination(
                            internalRequest
                    );

            ResolveDestinationResponse.Builder responseBuilder =
                    ResolveDestinationResponse.newBuilder();

            if (internalResponse.getUserId() != null) {

                responseBuilder
                        .setUserId(
                                internalResponse
                                        .getUserId()
                                        .toString()
                        )
                        .setUserFullName(
                                internalResponse.getUserFullName() != null
                                        ? internalResponse.getUserFullName()
                                        : ""
                        )
                        .setUserEmail(
                                internalResponse.getUserEmail() != null
                                        ? internalResponse.getUserEmail()
                                        : ""
                        );
            }

            if (internalResponse.getAvailableUserIds() != null) {

                for (UUID userId :
                        internalResponse.getAvailableUserIds()) {

                    responseBuilder.addAvailableUserIds(
                            userId.toString()
                    );
                }
            }

            if (internalResponse.getUserId() == null) {

                responseBuilder.setMessage(
                        "Aucun destinataire disponible pour ce niveau d'escalade"
                );

            } else {

                responseBuilder.setMessage(
                        "Destinataire résolu avec succès"
                );
            }

            responseObserver.onNext(
                    responseBuilder.build()
            );

            responseObserver.onCompleted();

            log.info(
                    "gRPC: Résolution terminée - utilisateur: {}",
                    internalResponse.getUserId() != null
                            ? internalResponse.getUserId()
                            : "aucun"
            );

        } catch (Exception e) {

            log.error(
                    "gRPC: Erreur lors de la résolution du destinataire",
                    e
            );

            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription(
                                    "Erreur lors de la résolution du destinataire"
                            )
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void resolveDestinationStream(
            ResolveDestinationRequest request,
            StreamObserver<ResolveDestinationResponse> responseObserver
    ) {


        resolveDestination(
                request,
                responseObserver
        );
    }

    @Override
    public void getUserContact(
            GetUserContactRequest request,
            StreamObserver<GetUserContactResponse> responseObserver
    ) {

        log.info(
                "gRPC: Demande de coordonnées utilisateur - userId={}",
                request.getUserId()
        );

        try {

            if (request.getUserId() == null
                    || request.getUserId().isBlank()) {

                responseObserver.onError(
                        Status.INVALID_ARGUMENT
                                .withDescription(
                                        "user_id must not be blank"
                                )
                                .asRuntimeException()
                );

                return;
            }

            UUID userId;

            try {

                userId = UUID.fromString(
                        request.getUserId()
                );

            } catch (IllegalArgumentException e) {

                responseObserver.onError(
                        Status.INVALID_ARGUMENT
                                .withDescription(
                                        "Invalid UUID format: "
                                                + request.getUserId()
                                )
                                .asRuntimeException()
                );

                return;
            }

            User user =
                    userRepository.findById(userId)
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "User not found: "
                                                    + userId
                                    )
                            );

            GetUserContactResponse response =
                    GetUserContactResponse.newBuilder()
                            .setUserId(
                                    user.getId().toString()
                            )
                            .setUserFullName(
                                    user.getFullName() != null
                                            ? user.getFullName()
                                            : ""
                            )
                            .setUserEmail(
                                    user.getEmail() != null
                                            ? user.getEmail()
                                            : ""
                            )
                            .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info(
                    "gRPC: Coordonnées utilisateur récupérées - userId={}",
                    userId
            );

        } catch (IllegalArgumentException e) {

            log.warn(
                    "gRPC: Utilisateur introuvable - userId={}",
                    request.getUserId()
            );

            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );

        } catch (Exception e) {

            log.error(
                    "gRPC: Erreur lors de la récupération des coordonnées",
                    e
            );

            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription(
                                    "Erreur lors de la récupération des coordonnées"
                            )
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }
}