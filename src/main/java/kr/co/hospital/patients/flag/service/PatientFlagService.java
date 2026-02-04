package kr.co.hospital.patients.flag.service;

import kr.co.hospital.patients.flag.dto.PatientFlagCreateReqDTO;
import kr.co.hospital.patients.flag.dto.PatientFlagResDTO;
import kr.co.hospital.patients.flag.dto.PatientFlagUpdateReqDTO;

import java.util.List;

public interface PatientFlagService {

    List<PatientFlagResDTO> findList();

    PatientFlagResDTO findDetail(Long id);

    PatientFlagResDTO register(PatientFlagCreateReqDTO createReqDTO);

    PatientFlagResDTO modify(Long id, PatientFlagUpdateReqDTO updateReqDTO);

    void remove(Long id);

    List<PatientFlagResDTO> search(String type, String keyword);
}