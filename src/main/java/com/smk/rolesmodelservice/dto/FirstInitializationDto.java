package com.smk.rolesmodelservice.dto;

import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.CreateNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.CreatePrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.User.CreateUserDto;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.CreateFlagToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.LibraryData.CreateLibraryDataToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.SituationDataToEntity.CreateSituationDataToEntityDto;

import java.util.List;

public record FirstInitializationDto(
        List<CreateNamespaceDto> namespaces,
        List<CreateNodeDto> nodes,
        List<CreatePrivilegeDto> privileges,
        List<CreateUserDto> users,
        List<CreateFlagToEntityDto> flags,
        List<CreateLibraryDataToEntityDto> libraryData,
        List<CreateSituationDataToEntityDto> situationData
) {
}
