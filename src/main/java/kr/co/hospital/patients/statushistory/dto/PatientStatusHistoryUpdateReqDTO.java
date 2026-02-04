package kr.co.hospital.patients.statushistory.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PatientStatusHistoryUpdateReqDTO {
    private String fromStatus;
    private String toStatus;
    private String reason;
    private String changedBy;
}