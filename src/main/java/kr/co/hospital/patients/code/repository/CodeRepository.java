package kr.co.hospital.patients.code.repository;

import kr.co.hospital.patients.code.entity.CodeEntity;
import kr.co.hospital.patients.code.entity.CodeId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CodeRepository extends JpaRepository<CodeEntity, CodeId> {

    List<CodeEntity> findAllByGroupCodeAndIsActiveTrueOrderBySortOrderAscCodeAsc(String groupCode);

    List<CodeEntity> findAllByGroupCodeOrderBySortOrderAscCodeAsc(String groupCode);

    Optional<CodeEntity> findByGroupCodeAndCode(String groupCode, String code);

    boolean existsByGroupCodeAndCodeAndIsActiveTrue(String groupCode, String code);

}
