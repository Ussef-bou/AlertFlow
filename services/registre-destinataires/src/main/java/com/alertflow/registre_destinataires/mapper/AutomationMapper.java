package com.alertflow.registre_destinataires.mapper;

import com.alertflow.registre_destinataires.dto.AutomationDto;
import com.alertflow.registre_destinataires.entity.Automation;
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
public interface AutomationMapper {

    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.name")
    AutomationDto toDto(Automation entity);

    @Mapping(target = "department", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Automation toEntity(AutomationDto dto);

    @Mapping(target = "department", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntity(@MappingTarget Automation entity, AutomationDto dto);
}