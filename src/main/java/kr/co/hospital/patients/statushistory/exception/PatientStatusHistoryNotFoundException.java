package kr.co.hospital.patients.statushistory.exception;

public class PatientStatusHistoryNotFoundException extends RuntimeException {
    public PatientStatusHistoryNotFoundException(Long id) {
        super("Status history not found. id=" + id);
    }
}