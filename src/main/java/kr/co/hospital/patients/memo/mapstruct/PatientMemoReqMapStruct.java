package kr.co.hospital.patients.memo.mapstruct;

import kr.co.hospital.patients.common.mapper.EntityReqMapper;
import kr.co.hospital.patients.memo.dto.PatientMemoCreateReqDTO;
import kr.co.hospital.patients.memo.entity.PatientMemoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PatientMemoReqMapStruct extends EntityReqMapper<PatientMemoEntity, PatientMemoCreateReqDTO> {
    @Override
    PatientMemoEntity toEntity(PatientMemoCreateReqDTO dto);
}
