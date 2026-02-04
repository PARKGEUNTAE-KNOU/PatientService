package kr.co.hospital.patients.flag.mapstruct;

import kr.co.hospital.patients.common.mapper.EntityResMapper;
import kr.co.hospital.patients.flag.dto.PatientFlagResDTO;
import kr.co.hospital.patients.flag.entity.PatientFlagEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PatientFlagResMapStruct extends EntityResMapper<PatientFlagEntity, PatientFlagResDTO> {
    @Override
    PatientFlagResDTO toDTO(PatientFlagEntity entity);

    @Override
    List<PatientFlagResDTO> toDTOList(List<PatientFlagEntity> entities);
}