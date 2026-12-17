package clinic;

import clinic.repository.InMemoryAppointmentRepository;
import clinic.repository.InMemoryDoctorRepository;
import clinic.service.AppointmentService;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

// Each JUnit test instance gets fresh storage. Reuse it when advancing time.
abstract class ClinicFixture {
    protected final LocalDateTime now = LocalDateTime.of(2026, 12, 17, 10, 0);
    protected final LocalDateTime slot = now.plusHours(4);
    protected final InMemoryAppointmentRepository appointments = new InMemoryAppointmentRepository();
    protected final InMemoryDoctorRepository doctors = new InMemoryDoctorRepository();
    protected final AppointmentService service = at(now);

    protected AppointmentService at(LocalDateTime time) {
        Clock clock = Clock.fixed(time.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        return new AppointmentService(appointments, doctors, clock);
    }
}
