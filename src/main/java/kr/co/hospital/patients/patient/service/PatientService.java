package kr.co.hospital.patients.patient.service;

import kr.co.hospital.patients.patient.dto.CreateReqDTO;
import kr.co.hospital.patients.patient.dto.PatientResDTO;
import kr.co.hospital.patients.patient.dto.StatusChangeReqDTO;
import kr.co.hospital.patients.patient.dto.UpdateReqDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import kr.co.hospital.patients.patient.dto.PatientIdentifyReqDTO;
import kr.co.hospital.patients.patient.dto.PatientIdentifyResDTO;

public interface PatientService {

    List<PatientResDTO> findList();

    PatientResDTO findDetail(Long id);

    PatientResDTO register(CreateReqDTO createreqDTO, MultipartFile file);

    PatientResDTO modify(Long id, UpdateReqDTO updatereqDTO);

    void remove(Long id);

    PatientResDTO changeStatus(Long id, StatusChangeReqDTO statusChangeReqDTO);

    PatientResDTO changeVip(Long id, Boolean isVip);

    List<PatientResDTO> search(String type, String keyword);

    List<PatientResDTO> searchMulti(String name, String birthDate, String phone);

    List<PatientIdentifyResDTO> identify(PatientIdentifyReqDTO reqDTO);
}
