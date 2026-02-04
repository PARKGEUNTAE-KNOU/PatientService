package kr.co.hospital.patients.infohistory.service;

import kr.co.hospital.patients.infohistory.dto.PatientInfoHistoryResDTO;

import java.util.List;

public interface PatientInfoHistoryService {
    List<PatientInfoHistoryResDTO> findByPatientId(Long patientId);
}