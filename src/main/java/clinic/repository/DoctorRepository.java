package clinic.repository;

import clinic.model.Doctor;
import java.util.List;

public interface DoctorRepository {

    Doctor findById(int doctorId);

    List<Doctor> findAll();
}