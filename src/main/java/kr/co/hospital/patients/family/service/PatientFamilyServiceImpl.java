package kr.co.hospital.patients.family.service;

import kr.co.hospital.patients.family.dto.PatientFamilyCreateReqDTO;
import kr.co.hospital.patients.family.dto.PatientFamilyResDTO;
import kr.co.hospital.patients.family.entity.PatientFamilyEntity;
import kr.co.hospital.patients.family.repository.PatientFamilyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientFamilyServiceImpl implements PatientFamilyService {

    private final PatientFamilyRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<PatientFamilyResDTO> findByPatientId(Long patientId) {
        return repository.findAllByPatientIdOrderBySortOrderAsc(patientId).stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public List<PatientFamilyResDTO> createForPatient(Long patientId, List<PatientFamilyCreateReqDTO> families) {
        if (families == null || families.isEmpty()) {
            return List.of();
        }
        List<PatientFamilyResDTO> result = new ArrayList<>();
        int order = 0;
        for (PatientFamilyCreateReqDTO dto : families) {
            PatientFamilyEntity entity = new PatientFamilyEntity();
            entity.setPatientId(patientId);
            entity.setRelation(dto.getRelation() != null ? dto.getRelation().trim() : "");
            entity.setFamilyName(dto.getFamilyName() != null ? dto.getFamilyName().trim() : "");
            entity.setFamilyPhone(dto.getFamilyPhone() != null && !dto.getFamilyPhone().isBlank() ? dto.getFamilyPhone().trim() : null);
            entity.setBirthDate(dto.getBirthDate());
            entity.setIsPrimary(Boolean.TRUE.equals(dto.getIsPrimary()));
            entity.setSortOrder(++order);
            PatientFamilyEntity saved = repository.save(entity);
            result.add(toDTO(saved));
        }
        return result;
    }

    @Override
    @Transactional
    public void deleteByPatientId(Long patientId) {
        repository.findAllByPatientIdOrderBySortOrderAsc(patientId).forEach(repository::delete);
    }

    private PatientFamilyResDTO toDTO(PatientFamilyEntity e) {
        return new PatientFamilyResDTO(
                e.getFamilyId(),
                e.getPatientId(),
                e.getRelation(),
                e.getFamilyName(),
                e.getFamilyPhone(),
                e.getBirthDate(),
                e.getIsPrimary(),
                e.getSortOrder()
        );
    }
}
