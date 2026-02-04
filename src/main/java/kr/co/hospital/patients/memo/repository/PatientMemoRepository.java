package kr.co.hospital.patients.memo.repository;

import kr.co.hospital.patients.memo.entity.PatientMemoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientMemoRepository extends JpaRepository<PatientMemoEntity, Long> {
}
