package kr.co.hospital.patients.patient.service;

import kr.co.hospital.patients.common.storage.FileStorageService;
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
import kr.co.hospital.patients.patient.repository.PatientRepository;
import kr.co.hospital.patients.statushistory.entity.PatientStatusHistoryEntity;
import kr.co.hospital.patients.statushistory.repository.PatientStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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
    private final PatientStatusHistoryRepository patientStatusHistoryRepository;
    private final PatientInfoHistoryRepository patientInfoHistoryRepository;
    private final ObjectMapper objectMapper;
    private final PatientMapper patientMapper;
    private final PatientReqMapStruct patientReqMapStruct;
    private final PatientResMapStruct patientResMapStruct;
    private final FileStorageService fileStorageService;
    private final CodeValidationService codeValidationService;
    private final JdbcTemplate jdbcTemplate;
    private static final Pattern NON_DIGIT = Pattern.compile("[^0-9]");
    private static final DateTimeFormatter PATIENT_NO_DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;
    private static final String PATIENT_NO_SEQ_TYPE = "PATIENT_NO";
    private static final String PATIENT_NO_MERGE_SQL =
            "MERGE INTO NO_SEQUENCE t " +
            "USING (SELECT ? AS seq_date, ? AS seq_type FROM dual) s " +
            "ON (t.seq_date = s.seq_date AND t.seq_type = s.seq_type) " +
            "WHEN MATCHED THEN UPDATE SET t.last_no = t.last_no + 1 " +
            "WHEN NOT MATCHED THEN INSERT (seq_date, seq_type, last_no) " +
            "VALUES (s.seq_date, s.seq_type, 1)";
    private static final String PATIENT_NO_SELECT_SQL =
            "SELECT last_no FROM NO_SEQUENCE WHERE seq_date = ? AND seq_type = ?";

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

        return patientResMapStruct.toDTO(entity);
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
        entity.setIsVip(Boolean.FALSE);

        if (entity.getIsForeigner() == null) {
            entity.setIsForeigner(Boolean.FALSE);
        }
        if (entity.getContactPriority() == null || entity.getContactPriority().isBlank()) {
            entity.setContactPriority("PATIENT");
        }

        if (file != null && !file.isEmpty()) {
            String photoUrl = fileStorageService.save(file, "patients");
            entity.setPhotoUrl(photoUrl);
        }

        PatientEntity saved = patientRepository.save(entity);
        logInfoHistory("CREATE", null, saved, "system");
        logStatusHistory(saved.getPatientId(), "NEW", "ACTIVE", "Created", null);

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
        saved.setAddress(updatereqDTO.getAddress());
        saved.setAddressDetail(updatereqDTO.getAddressDetail());

        saved.setGuardianName(updatereqDTO.getGuardianName());
        saved.setGuardianPhone(updatereqDTO.getGuardianPhone());
        saved.setGuardianRelation(updatereqDTO.getGuardianRelation());
        saved.setIsForeigner(updatereqDTO.getIsForeigner());
        saved.setContactPriority(updatereqDTO.getContactPriority());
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
        copy.setPhone(src.getPhone());
        copy.setEmail(src.getEmail());
        copy.setAddress(src.getAddress());
        copy.setAddressDetail(src.getAddressDetail());
        copy.setStatusCode(src.getStatusCode());
        copy.setIsVip(src.getIsVip());
        copy.setPhotoUrl(src.getPhotoUrl());
        copy.setCreatedAt(src.getCreatedAt());
        copy.setUpdatedAt(src.getUpdatedAt());
        copy.setGuardianName(src.getGuardianName());
        copy.setGuardianPhone(src.getGuardianPhone());
        copy.setGuardianRelation(src.getGuardianRelation());
        copy.setIsForeigner(src.getIsForeigner());
        copy.setContactPriority(src.getContactPriority());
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
        LocalDate today = LocalDate.now();
        Date seqDate = Date.valueOf(today);
        jdbcTemplate.update(PATIENT_NO_MERGE_SQL, seqDate, PATIENT_NO_SEQ_TYPE);
        Integer lastNo = jdbcTemplate.queryForObject(
                PATIENT_NO_SELECT_SQL,
                Integer.class,
                seqDate,
                PATIENT_NO_SEQ_TYPE
        );
        if (lastNo == null) {
            throw new IllegalStateException("NO_SEQUENCE returned null last_no for patient number");
        }
        return "P" + today.format(PATIENT_NO_DATE_FORMAT) + "-" + String.format("%06d", lastNo);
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
