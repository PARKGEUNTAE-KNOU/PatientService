package kr.co.hospital.patients.memo.service;

import kr.co.hospital.patients.memo.dto.PatientMemoCreateReqDTO;
import kr.co.hospital.patients.memo.dto.PatientMemoResDTO;
import kr.co.hospital.patients.memo.dto.PatientMemoUpdateReqDTO;

import java.util.List;

public interface PatientMemoService {

    List<PatientMemoResDTO> findList();

    PatientMemoResDTO findDetail(Long id);

    PatientMemoResDTO register(PatientMemoCreateReqDTO createReqDTO);

    PatientMemoResDTO modify(Long id, PatientMemoUpdateReqDTO updateReqDTO);

    void remove(Long id);

    List<PatientMemoResDTO> search(String type, String keyword);
}
