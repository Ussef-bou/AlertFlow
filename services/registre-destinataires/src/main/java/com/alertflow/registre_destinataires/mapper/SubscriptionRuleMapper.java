package com.alertflow.registre_destinataires.mapper;

import com.alertflow.registre_destinataires.dto.SubscriptionRuleDto;
import com.alertflow.registre_destinataires.entity.SubscriptionRule;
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
public interface SubscriptionRuleMapper {

    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.name")
    SubscriptionRuleDto toDto(SubscriptionRule entity);

    @Mapping(target = "department", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    SubscriptionRule toEntity(SubscriptionRuleDto dto);

    @Mapping(target = "department", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntity(@MappingTarget SubscriptionRule entity, SubscriptionRuleDto dto);
}