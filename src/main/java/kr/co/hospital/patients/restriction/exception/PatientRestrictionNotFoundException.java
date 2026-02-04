package kr.co.hospital.patients.restriction.exception;

public class PatientRestrictionNotFoundException extends RuntimeException {
    public PatientRestrictionNotFoundException(Long id) {
        super("Patient restriction not found. id=" + id);
    }
}
