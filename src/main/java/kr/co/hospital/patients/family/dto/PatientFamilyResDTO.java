package kr.co.hospital.patients.family.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.Serializable;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
@Schema(description = "환자 가족 조회")
public class PatientFamilyResDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "가족 ID")
    private Long familyId;
    @Schema(description = "환자 ID")
    private Long patientId;
    @Schema(description = "관계 (부, 모, 배우자 등)")
    private String relation;
    @Schema(description = "가족 이름")
    private String familyName;
    @Schema(description = "가족 연락처")
    private String familyPhone;
    @Schema(description = "생년월일")
    private LocalDate birthDate;
    @Schema(description = "대표연락처 여부")
    private Boolean isPrimary;
    @Schema(description = "정렬 순서")
    private Integer sortOrder;
}
