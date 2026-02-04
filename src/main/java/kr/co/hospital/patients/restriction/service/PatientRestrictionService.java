package kr.co.hospital.patients.restriction.service;

import kr.co.hospital.patients.restriction.dto.PatientRestrictionCreateReqDTO;
import kr.co.hospital.patients.restriction.dto.PatientRestrictionResDTO;
import kr.co.hospital.patients.restriction.dto.PatientRestrictionUpdateReqDTO;

import java.util.List;

public interface PatientRestrictionService {

    List<PatientRestrictionResDTO> findList();

    PatientRestrictionResDTO findDetail(Long id);

    PatientRestrictionResDTO register(PatientRestrictionCreateReqDTO createReqDTO);

    PatientRestrictionResDTO modify(Long id, PatientRestrictionUpdateReqDTO updateReqDTO);

    void remove(Long id);

    List<PatientRestrictionResDTO> search(String type, String keyword);
}
