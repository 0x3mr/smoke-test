package clinic.repository;

import clinic.model.Appointment;
import java.util.List;

public interface AppointmentRepository {

    Appointment findById(int appointmentId);

    List<Appointment> findAll();

    void save(Appointment appointment);

    int generateId();
}