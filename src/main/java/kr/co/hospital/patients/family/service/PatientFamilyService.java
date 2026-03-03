package kr.co.hospital.patients.family.service;

import kr.co.hospital.patients.family.dto.PatientFamilyCreateReqDTO;
import kr.co.hospital.patients.family.dto.PatientFamilyResDTO;

import java.util.List;

public interface PatientFamilyService {
    List<PatientFamilyResDTO> findByPatientId(Long patientId);

    List<PatientFamilyResDTO> createForPatient(Long patientId, List<PatientFamilyCreateReqDTO> families);

    void deleteByPatientId(Long patientId);
}
