package com.alertflow.registre_destinataires.mapper;

import com.alertflow.registre_destinataires.dto.UserDto;
import com.alertflow.registre_destinataires.entity.Skill;
import com.alertflow.registre_destinataires.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    imports = {Collectors.class}
)
public interface UserMapper {

    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.name")
    @Mapping(target = "skillIds", expression = "java(mapSkillsToIds(entity.getSkills()))")
    @Mapping(target = "skillNames", expression = "java(mapSkillsToNames(entity.getSkills()))")
    UserDto toDto(User entity);

    @Mapping(target = "department", ignore = true)
    @Mapping(target = "skills", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    User toEntity(UserDto dto);

    @Mapping(target = "department", ignore = true)
    @Mapping(target = "skills", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntity(@MappingTarget User entity, UserDto dto);

    @Named("mapSkillsToIds")
    default List<UUID> mapSkillsToIds(List<Skill> skills) {
        if (skills == null) {
            return List.of();
        }
        return skills.stream().map(Skill::getId).collect(Collectors.toList());
    }

    @Named("mapSkillsToNames")
    default List<String> mapSkillsToNames(List<Skill> skills) {
        if (skills == null) {
            return List.of();
        }
        return skills.stream().map(Skill::getName).collect(Collectors.toList());
    }
}