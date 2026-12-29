package com.alertflow.registre_destinataires.mapper;

import com.alertflow.registre_destinataires.dto.SourceDto;
import com.alertflow.registre_destinataires.entity.Source;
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
public interface SourceMapper {

    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.name")
    SourceDto toDto(Source entity);

    @Mapping(target = "department", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Source toEntity(SourceDto dto);

    @Mapping(target = "department", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntity(@MappingTarget Source entity, SourceDto dto);
}