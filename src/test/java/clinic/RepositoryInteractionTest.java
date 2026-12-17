package clinic;

import clinic.repository.AppointmentRepository;
import clinic.repository.DoctorRepository;
import clinic.service.AppointmentService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RepositoryInteractionTest {
    @Mock AppointmentRepository appointments;
    @Mock DoctorRepository doctors;
    AppointmentService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-17T10:00:00Z"), ZoneOffset.UTC);
        service = new AppointmentService(appointments, doctors, clock);
    }

    // TODO: Stub lookups, assert service behavior and verify repository calls.
}
