package kr.co.hospital.patients.memo.mapstruct;

import kr.co.hospital.patients.common.mapper.EntityResMapper;
import kr.co.hospital.patients.memo.dto.PatientMemoResDTO;
import kr.co.hospital.patients.memo.entity.PatientMemoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PatientMemoResMapStruct extends EntityResMapper<PatientMemoEntity, PatientMemoResDTO> {
    @Override
    PatientMemoResDTO toDTO(PatientMemoEntity entity);

    @Override
    List<PatientMemoResDTO> toDTOList(List<PatientMemoEntity> entities);
}
