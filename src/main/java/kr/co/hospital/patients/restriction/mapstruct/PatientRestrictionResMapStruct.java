package kr.co.hospital.patients.restriction.mapstruct;

import kr.co.hospital.patients.common.mapper.EntityResMapper;
import kr.co.hospital.patients.restriction.dto.PatientRestrictionResDTO;
import kr.co.hospital.patients.restriction.entity.PatientRestrictionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PatientRestrictionResMapStruct extends EntityResMapper<PatientRestrictionEntity, PatientRestrictionResDTO> {
    @Override
    PatientRestrictionResDTO toDTO(PatientRestrictionEntity entity);

    @Override
    List<PatientRestrictionResDTO> toDTOList(List<PatientRestrictionEntity> entities);
}
