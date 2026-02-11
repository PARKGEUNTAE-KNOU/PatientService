package kr.co.hospital.patients.code.service;

import kr.co.hospital.patients.code.repository.CodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CodeValidationService {

    private final CodeRepository codeRepository;

    public void validateActiveCode(String groupCode, String code, String fieldName) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        boolean exists = codeRepository.existsByGroupCodeAndCodeAndIsActiveTrue(groupCode, code);
        if (!exists) {
            throw new IllegalArgumentException("Invalid " + fieldName + ": " + code);
        }
    }
}
