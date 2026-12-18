package clinic;

import clinic.model.Appointment;
import clinic.model.AppointmentStatus;
import clinic.model.Doctor;
import clinic.repository.AppointmentRepository;
import clinic.repository.DoctorRepository;
import clinic.service.AppointmentService;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RepositoryInteractionTest {
    @Mock AppointmentRepository appointments;
    @Mock DoctorRepository doctors;
    AppointmentService service;

    private final LocalDateTime slot = LocalDateTime.of(2026, 12, 17, 14, 0);

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-17T10:00:00Z"), ZoneOffset.UTC);
        service = new AppointmentService(appointments, doctors, clock);
    }

    @Test
    void savesNewAppointmentWithGeneratedIdWhenDoctorIsAvailable() {
        when(doctors.findById(1)).thenReturn(new Doctor(1, "Sara", "Cardiology", true));
        when(appointments.findAll()).thenReturn(List.of());
        when(appointments.generateId()).thenReturn(7);

        Appointment result = service.bookAppointment(10, 1, slot);

        ArgumentCaptor<Appointment> saved = ArgumentCaptor.forClass(Appointment.class);
        InOrder order = inOrder(doctors, appointments);
        order.verify(doctors).findById(1);
        order.verify(appointments).generateId();
        order.verify(appointments).save(saved.capture());

        Appointment stored = saved.getValue();
        assertSame(result, stored);
        assertEquals(7, stored.getId());
        assertEquals(10, stored.getPatientId());
        assertEquals(1, stored.getDoctorId());
        assertEquals(slot, stored.getDateTime());
        assertEquals(AppointmentStatus.BOOKED, stored.getStatus());
        verify(appointments, times(1)).save(any());
    }

    @Test
    void doesNotTouchAppointmentStoreWhenDoctorIsUnavailable() {
        when(doctors.findById(4)).thenReturn(new Doctor(4, "Ali", "Neurology", false));

        var ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, 4, slot));

        assertEquals("Doctor is currently unavailable", ex.getMessage());
        verify(doctors).findById(4);
        verifyNoInteractions(appointments);
    }

    @Test
    void doesNotTouchAppointmentStoreWhenDoctorIsMissing() {
        when(doctors.findById(99)).thenReturn(null);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, 99, slot));

        assertEquals("Doctor does not exist", ex.getMessage());
        verifyNoInteractions(appointments);
    }

    @Test
    void rejectsInvalidInputBeforeAnyRepositoryCall() {
        assertThrows(IllegalArgumentException.class, () -> service.bookAppointment(0, 1, slot));

        verifyNoInteractions(doctors, appointments);
    }

    @Test
    void doesNotSaveWhenDoctorAlreadyBookedAtThatTime() {
        when(doctors.findById(1)).thenReturn(new Doctor(1, "Sara", "Cardiology", true));
        when(appointments.findAll()).thenReturn(List.of(new Appointment(3, 20, 1, slot)));

        var ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, 1, slot));

        assertEquals("Doctor already has an appointment at this time", ex.getMessage());
        verify(appointments, never()).generateId();
        verify(appointments, never()).save(any());
    }

    @Test
    void returnsEmptyHistoryFromEmptySchedule() {
        when(appointments.findAll()).thenReturn(List.of());

        assertTrue(service.getPatientAppointments(10).isEmpty());

        verify(appointments).findAll();
        verifyNoMoreInteractions(appointments);
        verifyNoInteractions(doctors);
    }

    @Test
    void looksUpAppointmentById() {
        Appointment existing = new Appointment(5, 10, 1, slot);
        when(appointments.findById(5)).thenReturn(existing);

        assertSame(existing, service.getAppointment(5));

        verify(appointments).findById(5);
        verifyNoMoreInteractions(appointments);
    }

    @Test
    void reportsMissingIdWithoutWriting() {
        when(appointments.findById(42)).thenReturn(null);

        var ex = assertThrows(IllegalArgumentException.class, () -> service.getAppointment(42));

        assertEquals("Appointment not found", ex.getMessage());
        verify(appointments).findById(42);
        verify(appointments, never()).save(any());
    }

    @Test
    void cancelUpdatesLoadedAppointmentWithoutSavingANewOne() {
        Appointment existing = new Appointment(5, 10, 1, slot);
        when(appointments.findById(5)).thenReturn(existing);

        service.cancelAppointment(5);

        assertEquals(AppointmentStatus.CANCELLED, existing.getStatus());
        verify(appointments).findById(5);
        verify(appointments, never()).save(any());
    }

    @Test
    void rejectedRescheduleLeavesAppointmentAndStoreUntouched() {
        Appointment existing = new Appointment(5, 10, 1, slot);
        Appointment clash = new Appointment(6, 20, 1, slot.plusHours(1));
        when(appointments.findById(5)).thenReturn(existing);
        when(appointments.findAll()).thenReturn(List.of(existing, clash));

        assertThrows(IllegalArgumentException.class,
                () -> service.rescheduleAppointment(5, slot.plusHours(1)));

        assertEquals(slot, existing.getDateTime());
        verify(appointments, never()).save(any());
        verify(appointments, never()).generateId();
        verifyNoInteractions(doctors);
    }
}
