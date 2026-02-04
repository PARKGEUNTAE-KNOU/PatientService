package kr.co.hospital.patients.statushistory.service;

import kr.co.hospital.patients.statushistory.dto.PatientStatusHistoryCreateReqDTO;
import kr.co.hospital.patients.statushistory.dto.PatientStatusHistoryResDTO;
import kr.co.hospital.patients.statushistory.dto.PatientStatusHistoryUpdateReqDTO;

import java.util.List;

public interface PatientStatusHistoryService {
    List<PatientStatusHistoryResDTO> findList();

    PatientStatusHistoryResDTO findDetail(Long id);

    PatientStatusHistoryResDTO register(PatientStatusHistoryCreateReqDTO createReqDTO);

    PatientStatusHistoryResDTO modify(Long id, PatientStatusHistoryUpdateReqDTO updateReqDTO);

    void remove(Long id);

    List<PatientStatusHistoryResDTO> search(String type, String keyword);
}