package com.alertflow.registre_destinataires.mapper;

import com.alertflow.registre_destinataires.dto.DepartmentDto;
import com.alertflow.registre_destinataires.entity.Department;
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
public interface DepartmentMapper {

    DepartmentDto toDto(Department entity);

    Department toEntity(DepartmentDto dto);

    void updateEntity(@MappingTarget Department entity, DepartmentDto dto);
}