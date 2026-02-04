package kr.co.hospital.patients.infohistory.repository;

import kr.co.hospital.patients.infohistory.entity.PatientInfoHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PatientInfoHistoryRepository extends JpaRepository<PatientInfoHistoryEntity, Long> {
    List<PatientInfoHistoryEntity> findByPatientIdOrderByChangedAtDesc(Long patientId);
}