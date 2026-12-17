package clinic.repository;

import clinic.model.Doctor;

import java.util.ArrayList;
import java.util.List;

public class InMemoryDoctorRepository implements DoctorRepository {

    private final List<Doctor> doctors = new ArrayList<>();

    public InMemoryDoctorRepository() {

        doctors.add(new Doctor(1, "Sara", "Cardiology", true));
        doctors.add(new Doctor(2, "Omar", "Dentistry", true));
        doctors.add(new Doctor(3, "Mariam", "Dermatology", true));
        doctors.add(new Doctor(4, "Ali", "Neurology", false));
    }

    @Override
    public Doctor findById(int doctorId) {

        for (Doctor doctor : doctors) {

            if (doctor.getId() == doctorId) {
                return doctor;
            }
        }

        return null;
    }

    @Override
    public List<Doctor> findAll() {

        return new ArrayList<>(doctors);
    }
}