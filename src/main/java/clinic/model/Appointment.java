package clinic.model;

import java.time.LocalDateTime;

public class Appointment {

    private final int id;
    private final int patientId;
    private final int doctorId;

    private LocalDateTime dateTime;
    private AppointmentStatus status;

    public Appointment(
            int id,
            int patientId,
            int doctorId,
            LocalDateTime dateTime) {

        if (id <= 0 || patientId <= 0 || doctorId <= 0) {
            throw new IllegalArgumentException("Invalid appointment information");
        }

        if (dateTime == null) {
            throw new IllegalArgumentException("Appointment date is required");
        }

        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.dateTime = dateTime;
        this.status = AppointmentStatus.BOOKED;
    }

    public int getId() {
        return id;
    }

    public int getPatientId() {
        return patientId;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public boolean isActive() {

        return status == AppointmentStatus.BOOKED
                || status == AppointmentStatus.CONFIRMED
                || status == AppointmentStatus.CHECKED_IN;
    }

    @Override
    public String toString() {

        return "Appointment ID: " + id +
                " | Patient ID: " + patientId +
                " | Doctor ID: " + doctorId +
                " | Date: " + dateTime +
                " | Status: " + status;
    }
}