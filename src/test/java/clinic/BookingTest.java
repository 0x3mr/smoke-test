package clinic;

import clinic.model.Appointment;
import clinic.model.AppointmentStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookingTest extends ClinicFixture {
    @Test
    void booksAndStoresFutureAppointment() {
        Appointment booking = service.bookAppointment(10, 1, slot);

        assertEquals(10, booking.getPatientId());
        assertEquals(1, booking.getDoctorId());
        assertEquals(slot, booking.getDateTime());
        assertEquals(AppointmentStatus.BOOKED, booking.getStatus());
        assertEquals(booking, service.getAppointment(booking.getId()));
    }

    @Test
    void rejectsInvalidBookingInformation() {
        assertThrows(IllegalArgumentException.class, () -> service.bookAppointment(0, 1, slot));
        var invalidDoctor = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, 0, slot));
        assertEquals("Invalid booking information", invalidDoctor.getMessage());
        assertThrows(IllegalArgumentException.class, () -> service.bookAppointment(10, 1, null));
        assertTrue(appointments.findAll().isEmpty());
    }

    @Test
    void rejectsMissingAndUnavailableDoctors() {
        var missing = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, 99, slot));
        assertEquals("Doctor does not exist", missing.getMessage());

        var unavailable = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, 4, slot));
        assertEquals("Doctor is currently unavailable", unavailable.getMessage());
        assertTrue(appointments.findAll().isEmpty());
    }

    @Test
    void requiresTimeStrictlyAfterNow() {
        assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, 1, now.minusSeconds(1)));
        assertThrows(IllegalArgumentException.class, () -> service.bookAppointment(10, 1, now));

        Appointment booking = service.bookAppointment(10, 1, now.plusSeconds(1));
        assertEquals(now.plusSeconds(1), booking.getDateTime());
    }

    @Test
    void limitsPatientToThreeActiveBookingsAndFreesSlotAfterCancellation() {
        Appointment first = service.bookAppointment(10, 1, slot);
        service.bookAppointment(10, 1, slot.plusHours(1));
        service.bookAppointment(10, 1, slot.plusHours(2));

        assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, 1, slot.plusHours(3)));
        assertEquals(3, service.getPatientAppointments(10).size());

        service.cancelAppointment(first.getId());
        Appointment replacement = service.bookAppointment(10, 1, slot);
        assertTrue(replacement.isActive());
        assertNotEquals(first.getId(), replacement.getId());
    }

    @Test
    void rejectsSameDoctorAndTimeForDifferentPatients() {
        service.bookAppointment(10, 1, slot);

        assertThrows(IllegalArgumentException.class, () -> service.bookAppointment(20, 1, slot));
        assertTrue(service.getPatientAppointments(20).isEmpty());
    }

    @Test
    void rejectsSamePatientAndTimeForDifferentDoctors() {
        service.bookAppointment(10, 1, slot);

        assertThrows(IllegalArgumentException.class, () -> service.bookAppointment(10, 2, slot));
        assertEquals(1, service.getPatientAppointments(10).size());
    }

    @Test
    void listsDoctorDetailsAndAvailability() {
        var list = doctors.findAll();

        assertEquals(4, list.size());
        var sara = doctors.findById(1);
        assertTrue(list.contains(sara));
        assertEquals(1, sara.getId());
        assertEquals("Sara", sara.getName());
        assertEquals("Cardiology", sara.getSpecialty());
        assertTrue(sara.isAvailable());
        assertFalse(doctors.findById(4).isAvailable());
    }

    @Test
    void returnsOnlyTheRequestedPatientsAppointments() {
        Appointment first = service.bookAppointment(10, 1, slot);
        service.bookAppointment(20, 2, slot);
        Appointment second = service.bookAppointment(10, 2, slot.plusHours(1));

        var history = service.getPatientAppointments(10);
        assertEquals(2, history.size());
        assertTrue(history.contains(first));
        assertTrue(history.contains(second));
        assertTrue(service.getPatientAppointments(30).isEmpty());
    }

    @Test
    void rejectsInvalidAndMissingLookups() {
        assertThrows(IllegalArgumentException.class, () -> service.getPatientAppointments(0));
        var invalid = assertThrows(IllegalArgumentException.class, () -> service.getAppointment(0));
        assertEquals("Invalid appointment ID", invalid.getMessage());
        var missing = assertThrows(IllegalArgumentException.class, () -> service.getAppointment(99));
        assertEquals("Appointment not found", missing.getMessage());
    }
}
