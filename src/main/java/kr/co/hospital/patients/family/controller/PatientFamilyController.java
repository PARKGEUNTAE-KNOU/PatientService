package kr.co.hospital.patients.family.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.co.hospital.patients.common.response.ApiResponse;
import kr.co.hospital.patients.family.dto.PatientFamilyCreateReqDTO;
import kr.co.hospital.patients.family.dto.PatientFamilyResDTO;
import kr.co.hospital.patients.family.service.PatientFamilyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients/{patientId}/families")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "PatientFamily", description = "Patient family management")
public class PatientFamilyController {

    private final PatientFamilyService service;

    @Operation(summary = "List families", description = "Get patient's family list.")
    @GetMapping
    public ResponseEntity<ApiResponse<List<PatientFamilyResDTO>>> findByPatientId(@PathVariable Long patientId) {
        List<PatientFamilyResDTO> list = service.findByPatientId(patientId);
        return ResponseEntity.ok(new ApiResponse<>(true, "OK", list));
    }

    @Operation(summary = "Add families", description = "Add family members for a patient.")
    @PostMapping
    public ResponseEntity<ApiResponse<List<PatientFamilyResDTO>>> create(
            @PathVariable Long patientId,
            @RequestBody List<PatientFamilyCreateReqDTO> families
    ) {
        List<PatientFamilyResDTO> created = service.createForPatient(patientId, families);
        return ResponseEntity.ok(new ApiResponse<>(true, "Created", created));
    }
}
