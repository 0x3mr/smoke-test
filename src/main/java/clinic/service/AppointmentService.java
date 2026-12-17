package clinic.service;

import clinic.model.Appointment;
import clinic.model.AppointmentStatus;
import clinic.model.Doctor;
import clinic.repository.AppointmentRepository;
import clinic.repository.DoctorRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

public class AppointmentService {

    private static final int MAX_ACTIVE_APPOINTMENTS = 3;
    private static final int MIN_CANCELLATION_HOURS = 2;

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final Clock clock;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository,
            Clock clock) {

        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.clock = clock;
    }

    public Appointment bookAppointment(
            int patientId,
            int doctorId,
            LocalDateTime dateTime) {

        if (patientId <= 0 || doctorId <= 0 || dateTime == null) {
            throw new IllegalArgumentException("Invalid booking information");
        }

        Doctor doctor = doctorRepository.findById(doctorId);

        if (doctor == null) {
            throw new IllegalArgumentException("Doctor does not exist");
        }

        if (!doctor.isAvailable()) {
            throw new IllegalArgumentException("Doctor is currently unavailable");
        }

        if (!dateTime.isAfter(now())) {
            throw new IllegalArgumentException("Appointment must be in the future");
        }

        List<Appointment> appointments = appointmentRepository.findAll();

        long activeCount = appointments.stream()
                .filter(a -> a.getPatientId() == patientId)
                .filter(Appointment::isActive)
                .count();

        if (activeCount >= MAX_ACTIVE_APPOINTMENTS) {
            throw new IllegalArgumentException(
                    "Maximum active appointments limit reached");
        }

        if (hasDoctorConflict(doctorId, dateTime, -1)) {
            throw new IllegalArgumentException(
                    "Doctor already has an appointment at this time");
        }

        if (hasPatientConflict(patientId, dateTime, -1)) {
            throw new IllegalArgumentException(
                    "Patient already has another appointment at this time");
        }

        Appointment appointment = new Appointment(
                appointmentRepository.generateId(),
                patientId,
                doctorId,
                dateTime
        );

        appointmentRepository.save(appointment);

        return appointment;
    }

    public Appointment getAppointment(int appointmentId) {

        if (appointmentId <= 0) {
            throw new IllegalArgumentException("Invalid appointment ID");
        }

        Appointment appointment =
                appointmentRepository.findById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found");
        }

        return appointment;
    }

    public List<Appointment> getPatientAppointments(int patientId) {

        if (patientId <= 0) {
            throw new IllegalArgumentException("Invalid patient ID");
        }

        return appointmentRepository.findAll()
                .stream()
                .filter(a -> a.getPatientId() == patientId)
                .toList();
    }


    public void confirmAppointment(int appointmentId) {

        Appointment appointment = getAppointment(appointmentId);

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalArgumentException(
                    "Only booked appointments can be confirmed");
        }

        if (!appointment.getDateTime().isAfter(now())) {
            throw new IllegalArgumentException(
                    "Past appointments cannot be confirmed");
        }

        appointment.setStatus(AppointmentStatus.CONFIRMED);
    }


    public void cancelAppointment(int appointmentId) {

        Appointment appointment = getAppointment(appointmentId);

        if (appointment.getStatus() == AppointmentStatus.CANCELLED
                || appointment.getStatus() == AppointmentStatus.COMPLETED) {

            throw new IllegalArgumentException(
                    "This appointment cannot be cancelled");
        }

        if (appointment.getStatus() == AppointmentStatus.CHECKED_IN) {
            throw new IllegalArgumentException(
                    "Checked-in appointment cannot be cancelled");
        }

        LocalDateTime deadline =
                appointment.getDateTime().minusHours(MIN_CANCELLATION_HOURS);

        if (now().isAfter(deadline)) {
            throw new IllegalArgumentException(
                    "Cancellation must be at least 2 hours before appointment");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
    }


    public void rescheduleAppointment(
            int appointmentId,
            LocalDateTime newDateTime) {

        Appointment appointment = getAppointment(appointmentId);

        if (newDateTime == null) {
            throw new IllegalArgumentException("New date is required");
        }

        if (!appointment.isActive()
                || appointment.getStatus() == AppointmentStatus.CHECKED_IN) {

            throw new IllegalArgumentException(
                    "This appointment cannot be rescheduled");
        }

        LocalDateTime deadline =
                appointment.getDateTime().minusHours(MIN_CANCELLATION_HOURS);

        if (now().isAfter(deadline)) {
            throw new IllegalArgumentException(
                    "Rescheduling is not allowed within 2 hours of appointment");
        }

        if (!newDateTime.isAfter(now())) {
            throw new IllegalArgumentException(
                    "New appointment must be in the future");
        }

        if (newDateTime.equals(appointment.getDateTime())) {
            throw new IllegalArgumentException(
                    "New appointment time must be different");
        }

        if (hasDoctorConflict(
                appointment.getDoctorId(),
                newDateTime,
                appointmentId)) {

            throw new IllegalArgumentException(
                    "Doctor is not available at the new time");
        }

        if (hasPatientConflict(
                appointment.getPatientId(),
                newDateTime,
                appointmentId)) {

            throw new IllegalArgumentException(
                    "Patient already has another appointment at the new time");
        }

        appointment.setDateTime(newDateTime);
    }


    public void checkIn(int appointmentId) {

        Appointment appointment = getAppointment(appointmentId);

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Only confirmed appointments can be checked in");
        }

        if (now().isBefore(appointment.getDateTime().minusMinutes(30))) {
            throw new IllegalArgumentException(
                    "Check-in is allowed only 30 minutes before appointment");
        }

        if (now().isAfter(appointment.getDateTime().plusMinutes(15))) {
            throw new IllegalArgumentException(
                    "Check-in time has expired");
        }

        appointment.setStatus(AppointmentStatus.CHECKED_IN);
    }

    public void completeAppointment(int appointmentId) {

        Appointment appointment = getAppointment(appointmentId);

        if (appointment.getStatus() != AppointmentStatus.CHECKED_IN) {
            throw new IllegalArgumentException(
                    "Only checked-in appointments can be completed");
        }

        if (now().isBefore(appointment.getDateTime())) {
            throw new IllegalArgumentException(
                    "Appointment cannot be completed before its scheduled time");
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
    }


    private boolean hasDoctorConflict(
            int doctorId,
            LocalDateTime dateTime,
            int excludedAppointmentId) {

        for (Appointment appointment : appointmentRepository.findAll()) {

            if (appointment.getId() != excludedAppointmentId
                    && appointment.getDoctorId() == doctorId
                    && appointment.getDateTime().equals(dateTime)
                    && appointment.isActive()) {

                return true;
            }
        }

        return false;
    }

    private boolean hasPatientConflict(
            int patientId,
            LocalDateTime dateTime,
            int excludedAppointmentId) {

        for (Appointment appointment : appointmentRepository.findAll()) {

            if (appointment.getId() != excludedAppointmentId
                    && appointment.getPatientId() == patientId
                    && appointment.getDateTime().equals(dateTime)
                    && appointment.isActive()) {

                return true;
            }
        }

        return false;
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}