package kr.co.hospital.patients.code.repository;

import kr.co.hospital.patients.code.entity.CodeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CodeRepository extends JpaRepository<CodeEntity, Long> {

    List<CodeEntity> findAllByGroupCodeAndIsActiveTrueOrderBySortOrderAscIdAsc(String groupCode);

    List<CodeEntity> findAllByGroupCodeOrderBySortOrderAscIdAsc(String groupCode);

    Optional<CodeEntity> findByGroupCodeAndCode(String groupCode, String code);

    Optional<CodeEntity> findTopByOrderByIdDesc();
}
