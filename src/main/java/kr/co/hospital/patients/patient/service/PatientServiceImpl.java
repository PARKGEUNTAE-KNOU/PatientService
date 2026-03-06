package kr.co.hospital.patients.patient.service;

import kr.co.hospital.patients.code.service.CodeValidationService;
import kr.co.hospital.patients.patient.dto.CreateReqDTO;
import kr.co.hospital.patients.patient.dto.PatientIdentifyReqDTO;
import kr.co.hospital.patients.patient.dto.PatientIdentifyResDTO;
import kr.co.hospital.patients.patient.dto.PatientResDTO;
import kr.co.hospital.patients.patient.dto.StatusChangeReqDTO;
import kr.co.hospital.patients.patient.dto.UpdateReqDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import kr.co.hospital.patients.infohistory.entity.PatientInfoHistoryEntity;
import kr.co.hospital.patients.infohistory.repository.PatientInfoHistoryRepository;
import kr.co.hospital.patients.patient.entity.PatientEntity;
import kr.co.hospital.patients.patient.exception.PatientNotFoundException;
import kr.co.hospital.patients.patient.mapper.PatientMapper;
import kr.co.hospital.patients.patient.mapstruct.PatientReqMapStruct;
import kr.co.hospital.patients.patient.mapstruct.PatientResMapStruct;
import kr.co.hospital.patients.family.dto.PatientFamilyCreateReqDTO;
import kr.co.hospital.patients.family.service.PatientFamilyService;
import kr.co.hospital.patients.patient.repository.PatientRepository;
import kr.co.hospital.patients.statushistory.entity.PatientStatusHistoryEntity;
import kr.co.hospital.patients.statushistory.repository.PatientStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.sql.CallableStatement;
import java.sql.Types;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class PatientServiceImpl implements PatientService {
    private static final String GROUP_PATIENT_STATUS = "PATIENT_STATUS";

    private final PatientRepository patientRepository;
    private final PatientFamilyService patientFamilyService;
    private final PatientStatusHistoryRepository patientStatusHistoryRepository;
    private final PatientInfoHistoryRepository patientInfoHistoryRepository;
    private final ObjectMapper objectMapper;
    private final PatientMapper patientMapper;
    private final PatientReqMapStruct patientReqMapStruct;
    private final PatientResMapStruct patientResMapStruct;
    private final CodeValidationService codeValidationService;
    private final JdbcTemplate jdbcTemplate;
    private static final Pattern NON_DIGIT = Pattern.compile("[^0-9]");
    private static final String PATIENT_NO_CALL_SQL =
            "{call SP_NEXT_NO(?, ?)}";

    @Override
    public List<PatientResDTO> findList() {
        log.info("Patient list");
        List<PatientEntity> entities = patientRepository.findAllByStatusCodeNot("INACTIVE");
        return patientResMapStruct.toDTOList(entities);
    }

    @Override
    @Cacheable(value = "PATIENT", key = "#id")
    public PatientResDTO findDetail(Long id) {
        log.info("Patient detail id={}", id);

        PatientEntity entity = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(id));

        PatientResDTO dto = patientResMapStruct.toDTO(entity);

        List<kr.co.hospital.patients.family.dto.PatientFamilyResDTO> families = patientFamilyService.findByPatientId(id);
        if (!families.isEmpty()) {
            kr.co.hospital.patients.family.dto.PatientFamilyResDTO primary = families.stream()
                    .filter(f -> Boolean.TRUE.equals(f.getIsPrimary()))
                    .findFirst()
                    .orElse(families.get(0));
            dto.setGuardianName(primary.getFamilyName());
            dto.setGuardianPhone(primary.getFamilyPhone());
            dto.setGuardianRelation(primary.getRelation());
        }

        return dto;
    }

    @Override
    @Transactional
    public PatientResDTO register(CreateReqDTO createreqDTO, MultipartFile file) {
        log.info("Register patient: {}", createreqDTO);

        PatientEntity entity = patientReqMapStruct.toEntity(createreqDTO);

        if (entity.getPatientNo() == null || entity.getPatientNo().isBlank()) {
            entity.setPatientNo(genPatientNo());
        }

        entity.setStatusCode("ACTIVE");
        entity.setIsVip(Boolean.TRUE.equals(createreqDTO.getIsVip()));

        if (entity.getIsForeigner() == null) {
            entity.setIsForeigner(Boolean.FALSE);
        }

        PatientEntity saved = patientRepository.save(entity);
        logInfoHistory("CREATE", null, saved, "system");
        logStatusHistory(saved.getPatientId(), "NEW", "ACTIVE", "Created", null);

        if (createreqDTO.getFamilies() != null && !createreqDTO.getFamilies().isEmpty()) {
            patientFamilyService.createForPatient(saved.getPatientId(), createreqDTO.getFamilies());
        }

        return patientResMapStruct.toDTO(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = "PATIENT", key = "#id")
    public PatientResDTO modify(Long id, UpdateReqDTO updatereqDTO) {
        log.info("Modify patient id={}", id);

        PatientEntity saved = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(id));

        PatientEntity before = snapshot(saved);

        saved.setName(updatereqDTO.getName());
        saved.setEmail(updatereqDTO.getEmail());
        saved.setPhone(updatereqDTO.getPhone());
        saved.setGender(updatereqDTO.getGender());
        saved.setBirthDate(updatereqDTO.getBirthDate());
        saved.setRrn(updatereqDTO.getRrn());
        saved.setAddress(updatereqDTO.getAddress());
        saved.setAddressDetail(updatereqDTO.getAddressDetail());

        saved.setIsForeigner(updatereqDTO.getIsForeigner());
        saved.setNote(updatereqDTO.getNote());

        logInfoHistory("UPDATE", before, saved, "system");
        return patientResMapStruct.toDTO(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = "PATIENT", key = "#id")
    public void remove(Long id) {
        log.info("Deactivate patient id={}", id);

        PatientEntity entity = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(id));
        String before = entity.getStatusCode();
        entity.setStatusCode("INACTIVE");
        if (!"INACTIVE".equals(before)) {
            logStatusHistory(entity.getPatientId(), before, "INACTIVE", "Deactivated", null);
        }
    }

    @Override
    @Transactional
    @CacheEvict(value = "PATIENT", key = "#id")
    public PatientResDTO changeStatus(Long id, StatusChangeReqDTO statusChangeReqDTO) {
        log.info("Change status id={}", id);

        PatientEntity entity = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(id));

        String before = entity.getStatusCode();
        String after = statusChangeReqDTO.getStatusCode();
        codeValidationService.validateActiveCode(GROUP_PATIENT_STATUS, after, "statusCode");

        entity.setStatusCode(after);
        if (!after.equals(before)) {
            logStatusHistory(
                    entity.getPatientId(),
                    before,
                    after,
                    statusChangeReqDTO.getReason(),
                    statusChangeReqDTO.getChangedBy()
            );
        }

        return patientResMapStruct.toDTO(entity);
    }

    @Override
    public List<PatientResDTO> search(String type, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("keyword is required");
        }

        List<PatientEntity> entities = patientMapper.search(type, keyword.trim());
        return patientResMapStruct.toDTOList(entities);
    }
    @Override
    public List<PatientResDTO> searchMulti(String name, String birthDate, String phone) {
        if ((name == null || name.isBlank())
                && (birthDate == null || birthDate.isBlank())
                && (phone == null || phone.isBlank())) {
            throw new IllegalArgumentException("At least one search field is required");
        }
        List<PatientEntity> entities = patientMapper.searchMulti(
                name == null ? null : name.trim(),
                birthDate == null ? null : birthDate.trim(),
                phone == null ? null : phone.trim()
        );
        return patientResMapStruct.toDTOList(entities);
    }

    @Override
    public List<PatientIdentifyResDTO> identify(PatientIdentifyReqDTO reqDTO) {
        if (reqDTO == null) {
            throw new IllegalArgumentException("request is required");
        }

        String name = trimToNull(reqDTO.getName());
        String birthDate = trimToNull(reqDTO.getBirthDate());
        String phoneRaw = trimToNull(reqDTO.getPhone());
        String phoneDigits = normalizePhone(phoneRaw);

        if (name == null && birthDate == null && phoneDigits == null) {
            throw new IllegalArgumentException("At least one identify field is required");
        }

        Map<Long, String> matchLevelById = new LinkedHashMap<>();
        Map<Long, PatientResDTO> patientById = new LinkedHashMap<>();

        if (name != null && birthDate != null && phoneDigits != null) {
            addIdentifyResults(
                    matchLevelById,
                    patientById,
                    patientMapper.identifyStrong(name, birthDate, phoneDigits),
                    "STRONG"
            );
        }
        if (name != null && birthDate != null) {
            addIdentifyResults(
                    matchLevelById,
                    patientById,
                    patientMapper.identifyNameBirth(name, birthDate),
                    "MEDIUM"
            );
        }
        if (name != null && phoneDigits != null) {
            addIdentifyResults(
                    matchLevelById,
                    patientById,
                    patientMapper.identifyNamePhone(name, phoneDigits),
                    "MEDIUM"
            );
        }
        if (birthDate != null && phoneDigits != null) {
            addIdentifyResults(
                    matchLevelById,
                    patientById,
                    patientMapper.identifyBirthPhone(birthDate, phoneDigits),
                    "WEAK"
            );
        }
        if (name != null && birthDate == null && phoneDigits == null) {
            addIdentifyResults(
                    matchLevelById,
                    patientById,
                    patientMapper.search("name", name),
                    "WEAK"
            );
        }
        if (phoneRaw != null && name == null && birthDate == null) {
            addIdentifyResults(
                    matchLevelById,
                    patientById,
                    patientMapper.search("phone", phoneRaw),
                    "WEAK"
            );
        }
        if (birthDate != null && name == null && phoneDigits == null) {
            addIdentifyResults(
                    matchLevelById,
                    patientById,
                    patientMapper.search("birthDate", birthDate),
                    "WEAK"
            );
        }

        List<PatientIdentifyResDTO> result = new ArrayList<>();
        for (Map.Entry<Long, PatientResDTO> entry : patientById.entrySet()) {
            String level = matchLevelById.get(entry.getKey());
            result.add(new PatientIdentifyResDTO(level, entry.getValue()));
        }
        return result;
    }

    private PatientEntity snapshot(PatientEntity src) {
        PatientEntity copy = new PatientEntity();
        copy.setPatientId(src.getPatientId());
        copy.setPatientNo(src.getPatientNo());
        copy.setName(src.getName());
        copy.setGender(src.getGender());
        copy.setBirthDate(src.getBirthDate());
        copy.setRrn(src.getRrn());
        copy.setPhone(src.getPhone());
        copy.setEmail(src.getEmail());
        copy.setAddress(src.getAddress());
        copy.setAddressDetail(src.getAddressDetail());
        copy.setStatusCode(src.getStatusCode());
        copy.setIsVip(src.getIsVip());
        copy.setCreatedAt(src.getCreatedAt());
        copy.setUpdatedAt(src.getUpdatedAt());
        copy.setIsForeigner(src.getIsForeigner());
        copy.setNote(src.getNote());
        return copy;
    }

    private void logInfoHistory(String changeType, PatientEntity before, PatientEntity after, String changedBy) {
        PatientEntity base = after != null ? after : before;
        if (base == null) {
            return;
        }
        PatientInfoHistoryEntity history = new PatientInfoHistoryEntity();
        history.setPatientId(base.getPatientId());
        history.setChangeType(changeType);
        history.setBeforeData(toJson(before));
        history.setAfterData(toJson(after));
        history.setChangedBy(changedBy);
        patientInfoHistoryRepository.save(history);
    }

    private String toJson(PatientEntity entity) {
        if (entity == null) return null;
        try {
            return objectMapper.writeValueAsString(entity);
        } catch (JsonProcessingException e) {
            log.warn("Patient info history JSON serialize failed", e);
            return null;
        }
    }
    private void logStatusHistory(
            Long patientId,
            String fromStatus,
            String toStatus,
            String reason,
            String changedBy
    ) {
        PatientStatusHistoryEntity history = new PatientStatusHistoryEntity();
        history.setPatientId(patientId);
        history.setFromStatus(fromStatus);
        history.setToStatus(toStatus);
        history.setReason(reason);
        history.setChangedBy(changedBy);
        patientStatusHistoryRepository.save(history);
    }

    private String genPatientNo() {
        String patientNo = jdbcTemplate.execute(
                PATIENT_NO_CALL_SQL,
                (CallableStatementCallback<String>) cs -> {
                    cs.setString(1, "PATIENT_NO");
                    cs.registerOutParameter(2, Types.VARCHAR);
                    cs.execute();
                    return cs.getString(2);
                }
        );

        if (patientNo == null || patientNo.isBlank()) {
            throw new IllegalStateException("SP_NEXT_NO returned empty value");
        }

        return patientNo;
    }
    @Override
    @Transactional
    @CacheEvict(value = "PATIENT", key = "#id")
    public PatientResDTO changeVip(Long id, Boolean isVip) {
        PatientEntity entity = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(id));
        entity.setIsVip(Boolean.TRUE.equals(isVip));
        return patientResMapStruct.toDTO(entity);
    }

    private void addIdentifyResults(
            Map<Long, String> matchLevelById,
            Map<Long, PatientResDTO> patientById,
            List<PatientEntity> entities,
            String level
    ) {
        for (PatientEntity entity : entities) {
            Long id = entity.getPatientId();
            if (matchLevelById.containsKey(id)) {
                continue;
            }
            matchLevelById.put(id, level);
            patientById.put(id, patientResMapStruct.toDTO(entity));
        }
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizePhone(String value) {
        if (value == null) return null;
        String digits = NON_DIGIT.matcher(value).replaceAll("");
        return digits.isEmpty() ? null : digits;
    }
}
