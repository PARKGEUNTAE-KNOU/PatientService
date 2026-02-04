package kr.co.hospital.patients.statushistory.repository;

import kr.co.hospital.patients.statushistory.entity.PatientStatusHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientStatusHistoryRepository extends JpaRepository<PatientStatusHistoryEntity, Long> {
}