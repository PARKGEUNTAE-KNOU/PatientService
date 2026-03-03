package kr.co.hospital.patients.family.repository;

import kr.co.hospital.patients.family.entity.PatientFamilyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PatientFamilyRepository extends JpaRepository<PatientFamilyEntity, Long> {
    List<PatientFamilyEntity> findAllByPatientIdOrderBySortOrderAsc(Long patientId);
}
