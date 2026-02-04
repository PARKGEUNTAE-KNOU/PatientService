package kr.co.hospital.patients.statushistory.mapstruct;

import kr.co.hospital.patients.common.mapper.EntityResMapper;
import kr.co.hospital.patients.statushistory.dto.PatientStatusHistoryResDTO;
import kr.co.hospital.patients.statushistory.entity.PatientStatusHistoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PatientStatusHistoryResMapStruct
        extends EntityResMapper<PatientStatusHistoryEntity, PatientStatusHistoryResDTO> {
    @Override
    PatientStatusHistoryResDTO toDTO(PatientStatusHistoryEntity entity);
}