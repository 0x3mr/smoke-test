package clinic;

import clinic.model.Appointment;
import clinic.model.AppointmentStatus;
import clinic.service.AppointmentService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ChangesTest extends ClinicFixture {

    // ---------- helpers ----------

    private Appointment booked() {
        return service.bookAppointment(10, 1, slot);
    }

    private Appointment confirmed() {
        Appointment a = booked();
        service.confirmAppointment(a.getId());
        return a;
    }

    private Appointment checkedIn() {
        Appointment a = confirmed();
        at(slot.minusMinutes(10)).checkIn(a.getId());
        return a;
    }

    private Appointment completed() {
        Appointment a = checkedIn();
        at(slot).completeAppointment(a.getId());
        return a;
    }

    private Appointment cancelled() {
        Appointment a = booked();
        service.cancelAppointment(a.getId());
        return a;
    }

    private AppointmentService minutesBefore(long minutes) {
        return at(slot.minusMinutes(minutes));
    }

    // ---------- R7–R8: cancellation deadline (booked and confirmed) ----------

    @ParameterizedTest(name = "booked visit cancelled {0} minutes before slot")
    @ValueSource(longs = {121, 120})
    void cancelsBookedVisitAtOrBeforeTwoHourDeadline(long minutes) {
        Appointment a = booked();

        minutesBefore(minutes).cancelAppointment(a.getId());

        assertEquals(AppointmentStatus.CANCELLED, service.getAppointment(a.getId()).getStatus());
        assertFalse(service.getAppointment(a.getId()).isActive());
    }

    @ParameterizedTest(name = "confirmed visit cancelled {0} minutes before slot")
    @ValueSource(longs = {121, 120})
    void cancelsConfirmedVisitAtOrBeforeTwoHourDeadline(long minutes) {
        Appointment a = confirmed();

        minutesBefore(minutes).cancelAppointment(a.getId());

        assertEquals(AppointmentStatus.CANCELLED, service.getAppointment(a.getId()).getStatus());
    }

    @Test
    void rejectsCancellingBookedVisit119MinutesBeforeSlot() {
        Appointment a = booked();

        var ex = assertThrows(IllegalArgumentException.class,
                () -> minutesBefore(119).cancelAppointment(a.getId()));

        assertEquals("Cancellation must be at least 2 hours before appointment", ex.getMessage());
        assertEquals(AppointmentStatus.BOOKED, service.getAppointment(a.getId()).getStatus());
        assertEquals(slot, service.getAppointment(a.getId()).getDateTime());
    }

    @Test
    void rejectsCancellingConfirmedVisit119MinutesBeforeSlot() {
        Appointment a = confirmed();

        assertThrows(IllegalArgumentException.class,
                () -> minutesBefore(119).cancelAppointment(a.getId()));

        assertEquals(AppointmentStatus.CONFIRMED, service.getAppointment(a.getId()).getStatus());
    }

    @Test
    void cancellationReleasesSlotForAnotherPatient() {
        Appointment a = booked();
        service.cancelAppointment(a.getId());

        Appointment other = service.bookAppointment(20, 1, slot);

        assertTrue(other.isActive());
        assertEquals(slot, other.getDateTime());
    }

    // ---------- R9: cancellation of non-cancellable states ----------

    @Test
    void rejectsCancellingCheckedInVisit() {
        Appointment a = checkedIn();

        var ex = assertThrows(IllegalArgumentException.class,
                () -> minutesBefore(5).cancelAppointment(a.getId()));

        assertEquals("Checked-in appointment cannot be cancelled", ex.getMessage());
        assertEquals(AppointmentStatus.CHECKED_IN, service.getAppointment(a.getId()).getStatus());
    }

    @Test
    void rejectsCancellingCompletedVisit() {
        Appointment a = completed();

        var ex = assertThrows(IllegalArgumentException.class,
                () -> at(slot).cancelAppointment(a.getId()));

        assertEquals("This appointment cannot be cancelled", ex.getMessage());
        assertEquals(AppointmentStatus.COMPLETED, service.getAppointment(a.getId()).getStatus());
    }

    @Test
    void rejectsCancellingAlreadyCancelledVisit() {
        Appointment a = cancelled();

        var ex = assertThrows(IllegalArgumentException.class,
                () -> service.cancelAppointment(a.getId()));

        assertEquals("This appointment cannot be cancelled", ex.getMessage());
        assertEquals(AppointmentStatus.CANCELLED, service.getAppointment(a.getId()).getStatus());
    }

    @Test
    void rejectsCancellingInvalidOrMissingAppointment() {
        var invalid = assertThrows(IllegalArgumentException.class, () -> service.cancelAppointment(0));
        assertEquals("Invalid appointment ID", invalid.getMessage());
        var missing = assertThrows(IllegalArgumentException.class, () -> service.cancelAppointment(99));
        assertEquals("Appointment not found", missing.getMessage());
    }

    // ---------- R10: rescheduling deadline on the ORIGINAL slot ----------

    @ParameterizedTest(name = "booked visit moved {0} minutes before original slot")
    @ValueSource(longs = {121, 120})
    void reschedulesBookedVisitAtOrBeforeTwoHourDeadline(long minutes) {
        Appointment a = booked();
        LocalDateTime target = slot.plusHours(1);

        minutesBefore(minutes).rescheduleAppointment(a.getId(), target);

        Appointment stored = service.getAppointment(a.getId());
        assertEquals(target, stored.getDateTime());
        assertEquals(AppointmentStatus.BOOKED, stored.getStatus());
        assertEquals(10, stored.getPatientId());
        assertEquals(1, stored.getDoctorId());
    }

    @ParameterizedTest(name = "confirmed visit moved {0} minutes before original slot")
    @ValueSource(longs = {121, 120})
    void reschedulesConfirmedVisitAndKeepsConfirmedStatus(long minutes) {
        Appointment a = confirmed();
        LocalDateTime target = slot.plusHours(1);

        minutesBefore(minutes).rescheduleAppointment(a.getId(), target);

        Appointment stored = service.getAppointment(a.getId());
        assertEquals(target, stored.getDateTime());
        assertEquals(AppointmentStatus.CONFIRMED, stored.getStatus());
    }

    @Test
    void rejectsReschedulingBookedVisit119MinutesBeforeOriginalSlot() {
        Appointment a = booked();

        var ex = assertThrows(IllegalArgumentException.class,
                () -> minutesBefore(119).rescheduleAppointment(a.getId(), slot.plusDays(1)));

        assertEquals("Rescheduling is not allowed within 2 hours of appointment", ex.getMessage());
        assertEquals(slot, service.getAppointment(a.getId()).getDateTime());
    }

    @Test
    void rejectsReschedulingConfirmedVisit119MinutesBeforeOriginalSlot() {
        Appointment a = confirmed();

        assertThrows(IllegalArgumentException.class,
                () -> minutesBefore(119).rescheduleAppointment(a.getId(), slot.plusDays(1)));

        Appointment stored = service.getAppointment(a.getId());
        assertEquals(slot, stored.getDateTime());
        assertEquals(AppointmentStatus.CONFIRMED, stored.getStatus());
    }

    @Test
    void reschedulingFreesOldSlotAndHoldsNewOne() {
        Appointment a = booked();
        LocalDateTime target = slot.plusHours(1);
        service.rescheduleAppointment(a.getId(), target);

        Appointment other = service.bookAppointment(20, 1, slot);
        assertEquals(slot, other.getDateTime());

        assertThrows(IllegalArgumentException.class, () -> service.bookAppointment(30, 1, target));
    }

    // ---------- R11: invalid targets and rejected states ----------

    @Test
    void movesToAFreeSlot() {
        Appointment a = booked();
        service.bookAppointment(20, 1, slot.plusHours(2));
        LocalDateTime free = slot.plusHours(1);

        service.rescheduleAppointment(a.getId(), free);

        assertEquals(free, service.getAppointment(a.getId()).getDateTime());
    }

    @Test
    void canMoveIntoSlotHeldOnlyByCancelledVisit() {
        Appointment old = service.bookAppointment(20, 1, slot.plusHours(1));
        service.cancelAppointment(old.getId());
        Appointment a = booked();

        service.rescheduleAppointment(a.getId(), slot.plusHours(1));

        assertEquals(slot.plusHours(1), service.getAppointment(a.getId()).getDateTime());
    }

    @Test
    void rejectsNullNewTime() {
        Appointment a = booked();

        var ex = assertThrows(IllegalArgumentException.class,
                () -> service.rescheduleAppointment(a.getId(), null));

        assertEquals("New date is required", ex.getMessage());
        assertEquals(slot, service.getAppointment(a.getId()).getDateTime());
    }

    @Test
    void rejectsUnchangedTime() {
        Appointment a = booked();

        var ex = assertThrows(IllegalArgumentException.class,
                () -> service.rescheduleAppointment(a.getId(), slot));

        assertEquals("New appointment time must be different", ex.getMessage());
        assertEquals(slot, service.getAppointment(a.getId()).getDateTime());
    }

    @Test
    void rejectsPastNewTime() {
        Appointment a = booked();

        var ex = assertThrows(IllegalArgumentException.class,
                () -> service.rescheduleAppointment(a.getId(), now.minusMinutes(1)));

        assertEquals("New appointment must be in the future", ex.getMessage());
        assertEquals(slot, service.getAppointment(a.getId()).getDateTime());
    }

    @Test
    void rejectsNewTimeEqualToNow() {
        Appointment a = booked();

        var ex = assertThrows(IllegalArgumentException.class,
                () -> service.rescheduleAppointment(a.getId(), now));

        assertEquals("New appointment must be in the future", ex.getMessage());
        assertEquals(slot, service.getAppointment(a.getId()).getDateTime());
    }

    @Test
    void acceptsNewTimeJustAfterNow() {
        Appointment a = booked();

        service.rescheduleAppointment(a.getId(), now.plusMinutes(1));

        assertEquals(now.plusMinutes(1), service.getAppointment(a.getId()).getDateTime());
    }

    @Test
    void rejectsDoctorClashAndKeepsOldSlot() {
        Appointment a = booked();
        LocalDateTime taken = slot.plusHours(1);
        service.bookAppointment(20, 1, taken);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> service.rescheduleAppointment(a.getId(), taken));

        assertEquals("Doctor is not available at the new time", ex.getMessage());
        Appointment stored = service.getAppointment(a.getId());
        assertEquals(slot, stored.getDateTime());
        assertTrue(stored.isActive());
        // the old slot is still held: another patient cannot book doctor 1 there
        assertThrows(IllegalArgumentException.class, () -> service.bookAppointment(30, 1, slot));
    }

    @Test
    void rejectsPatientClashAndKeepsOldSlot() {
        Appointment a = booked();
        LocalDateTime taken = slot.plusHours(1);
        service.bookAppointment(10, 2, taken);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> service.rescheduleAppointment(a.getId(), taken));

        assertEquals("Patient already has another appointment at the new time", ex.getMessage());
        Appointment stored = service.getAppointment(a.getId());
        assertEquals(slot, stored.getDateTime());
        assertTrue(stored.isActive());
        assertThrows(IllegalArgumentException.class, () -> service.bookAppointment(30, 1, slot));
    }

    @Test
    void rejectsReschedulingCheckedInVisit() {
        Appointment a = checkedIn();

        var ex = assertThrows(IllegalArgumentException.class,
                () -> minutesBefore(5).rescheduleAppointment(a.getId(), slot.plusDays(1)));

        assertEquals("This appointment cannot be rescheduled", ex.getMessage());
        Appointment stored = service.getAppointment(a.getId());
        assertEquals(slot, stored.getDateTime());
        assertEquals(AppointmentStatus.CHECKED_IN, stored.getStatus());
    }

    @Test
    void rejectsReschedulingCompletedVisit() {
        Appointment a = completed();

        var ex = assertThrows(IllegalArgumentException.class,
                () -> at(slot).rescheduleAppointment(a.getId(), slot.plusDays(1)));

        assertEquals("This appointment cannot be rescheduled", ex.getMessage());
        assertEquals(slot, service.getAppointment(a.getId()).getDateTime());
        assertEquals(AppointmentStatus.COMPLETED, service.getAppointment(a.getId()).getStatus());
    }

    @Test
    void rejectsReschedulingCancelledVisit() {
        Appointment a = cancelled();

        var ex = assertThrows(IllegalArgumentException.class,
                () -> service.rescheduleAppointment(a.getId(), slot.plusDays(1)));

        assertEquals("This appointment cannot be rescheduled", ex.getMessage());
        assertEquals(slot, service.getAppointment(a.getId()).getDateTime());
        assertEquals(AppointmentStatus.CANCELLED, service.getAppointment(a.getId()).getStatus());
    }

    @Test
    void rejectsReschedulingInvalidOrMissingAppointment() {
        var invalid = assertThrows(IllegalArgumentException.class,
                () -> service.rescheduleAppointment(0, slot.plusDays(1)));
        assertEquals("Invalid appointment ID", invalid.getMessage());
        var missing = assertThrows(IllegalArgumentException.class,
                () -> service.rescheduleAppointment(99, slot.plusDays(1)));
        assertEquals("Appointment not found", missing.getMessage());
    }
}
