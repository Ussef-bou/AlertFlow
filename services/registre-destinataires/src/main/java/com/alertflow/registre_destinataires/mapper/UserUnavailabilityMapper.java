package com.alertflow.registre_destinataires.mapper;

import com.alertflow.registre_destinataires.dto.UserUnavailabilityDto;
import com.alertflow.registre_destinataires.entity.UserUnavailability;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserUnavailabilityMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userFullName", source = "user.fullName")
    UserUnavailabilityDto toDto(UserUnavailability entity);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    UserUnavailability toEntity(UserUnavailabilityDto dto);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntity(@MappingTarget UserUnavailability entity, UserUnavailabilityDto dto);
}