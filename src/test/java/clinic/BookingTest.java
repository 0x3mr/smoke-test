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
}
