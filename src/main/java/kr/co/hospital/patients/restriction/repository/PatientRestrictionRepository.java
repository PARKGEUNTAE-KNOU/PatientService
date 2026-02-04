package kr.co.hospital.patients.restriction.repository;

import kr.co.hospital.patients.restriction.entity.PatientRestrictionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRestrictionRepository extends JpaRepository<PatientRestrictionEntity, Long> {
}
