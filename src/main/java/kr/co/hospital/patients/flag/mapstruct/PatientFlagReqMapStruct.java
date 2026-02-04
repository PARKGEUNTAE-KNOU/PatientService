package kr.co.hospital.patients.flag.mapstruct;

import kr.co.hospital.patients.common.mapper.EntityReqMapper;
import kr.co.hospital.patients.flag.dto.PatientFlagCreateReqDTO;
import kr.co.hospital.patients.flag.entity.PatientFlagEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PatientFlagReqMapStruct extends EntityReqMapper<PatientFlagEntity, PatientFlagCreateReqDTO> {
    @Override
    PatientFlagEntity toEntity(PatientFlagCreateReqDTO dto);
}