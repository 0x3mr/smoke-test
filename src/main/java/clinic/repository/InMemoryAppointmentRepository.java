package clinic.repository;

import clinic.model.Appointment;

import java.util.ArrayList;
import java.util.List;

public class InMemoryAppointmentRepository implements AppointmentRepository {

    private final List<Appointment> appointments = new ArrayList<>();

    private int nextId = 1;

    @Override
    public Appointment findById(int appointmentId) {

        for (Appointment appointment : appointments) {

            if (appointment.getId() == appointmentId) {
                return appointment;
            }
        }

        return null;
    }

    @Override
    public List<Appointment> findAll() {

        return new ArrayList<>(appointments);
    }

    @Override
    public void save(Appointment appointment) {

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null");
        }

        appointments.add(appointment);
    }

    @Override
    public int generateId() {
        return nextId++;
    }
}