package kr.co.hospital.patients.statushistory.mapstruct;

import kr.co.hospital.patients.common.mapper.EntityReqMapper;
import kr.co.hospital.patients.statushistory.dto.PatientStatusHistoryCreateReqDTO;
import kr.co.hospital.patients.statushistory.entity.PatientStatusHistoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PatientStatusHistoryReqMapStruct
        extends EntityReqMapper<PatientStatusHistoryEntity, PatientStatusHistoryCreateReqDTO> {
    @Override
    PatientStatusHistoryEntity toEntity(PatientStatusHistoryCreateReqDTO dto);
}