package kr.co.hospital.patients.restriction.mapstruct;

import kr.co.hospital.patients.common.mapper.EntityReqMapper;
import kr.co.hospital.patients.restriction.dto.PatientRestrictionCreateReqDTO;
import kr.co.hospital.patients.restriction.entity.PatientRestrictionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PatientRestrictionReqMapStruct extends EntityReqMapper<PatientRestrictionEntity, PatientRestrictionCreateReqDTO> {
    @Override
    PatientRestrictionEntity toEntity(PatientRestrictionCreateReqDTO dto);
}
