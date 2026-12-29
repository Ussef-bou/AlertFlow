package com.alertflow.registre_destinataires.mapper;

import com.alertflow.registre_destinataires.dto.SkillDto;
import com.alertflow.registre_destinataires.entity.Skill;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface SkillMapper {

    SkillDto toDto(Skill entity);

    Skill toEntity(SkillDto dto);

    void updateEntity(@MappingTarget Skill entity, SkillDto dto);
}