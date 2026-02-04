package kr.co.hospital.patients.flag.repository;

import kr.co.hospital.patients.flag.entity.PatientFlagEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientFlagRepository extends JpaRepository<PatientFlagEntity, Long> {
}