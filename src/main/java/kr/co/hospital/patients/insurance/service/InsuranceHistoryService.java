package kr.co.hospital.patients.insurancehistory.service;

import kr.co.hospital.patients.insurancehistory.dto.InsuranceHistoryResDTO;

import java.util.List;

public interface InsuranceHistoryService {
    List<InsuranceHistoryResDTO> findByPatientId(Long patientId);
}
