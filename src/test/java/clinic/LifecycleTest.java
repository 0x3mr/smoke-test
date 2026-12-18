package clinic;

import clinic.model.Appointment;
import clinic.model.AppointmentStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LifecycleTest extends ClinicFixture {

    @Test
    void fullLifecycleMovesFromBookedToCompleted() {
        Appointment appointment = service.bookAppointment(10, 1, slot);
        int id = appointment.getId();
        assertEquals(AppointmentStatus.BOOKED, service.getAppointment(id).getStatus());

        service.confirmAppointment(id);
        assertEquals(AppointmentStatus.CONFIRMED, service.getAppointment(id).getStatus());

        at(slot).checkIn(id);
        assertEquals(AppointmentStatus.CHECKED_IN, service.getAppointment(id).getStatus());

        at(slot.plusMinutes(10)).completeAppointment(id);
        assertEquals(AppointmentStatus.COMPLETED, service.getAppointment(id).getStatus());
    }

    @Test
    void rejectsConfirmingNonBookedOrNonFutureAppointments() {
        Appointment confirmed = service.bookAppointment(10, 1, slot);
        service.confirmAppointment(confirmed.getId());
        assertThrows(IllegalArgumentException.class, () -> service.confirmAppointment(confirmed.getId()));
        assertEquals(AppointmentStatus.CONFIRMED, service.getAppointment(confirmed.getId()).getStatus());

        Appointment cancelled = service.bookAppointment(10, 2, slot.plusHours(1));
        service.cancelAppointment(cancelled.getId());
        assertThrows(IllegalArgumentException.class, () -> service.confirmAppointment(cancelled.getId()));
        assertEquals(AppointmentStatus.CANCELLED, service.getAppointment(cancelled.getId()).getStatus());

        Appointment atStart = service.bookAppointment(20, 1, slot.plusHours(2));
        assertThrows(IllegalArgumentException.class, () -> at(slot.plusHours(2)).confirmAppointment(atStart.getId()));
        assertEquals(AppointmentStatus.BOOKED, service.getAppointment(atStart.getId()).getStatus());
    }

    @Test
    void allowsCheckInOnlyInsideWindowFromMinus30ToPlus15Minutes() {
        Appointment early = service.bookAppointment(10, 1, slot);
        service.confirmAppointment(early.getId());
        assertThrows(IllegalArgumentException.class, () -> at(slot.minusMinutes(31)).checkIn(early.getId()));
        assertEquals(AppointmentStatus.CONFIRMED, service.getAppointment(early.getId()).getStatus());

        at(slot.minusMinutes(30)).checkIn(early.getId());
        assertEquals(AppointmentStatus.CHECKED_IN, service.getAppointment(early.getId()).getStatus());

        Appointment onTime = service.bookAppointment(20, 2, slot);
        service.confirmAppointment(onTime.getId());
        at(slot).checkIn(onTime.getId());
        assertEquals(AppointmentStatus.CHECKED_IN, service.getAppointment(onTime.getId()).getStatus());

        Appointment lastMinute = service.bookAppointment(30, 3, slot);
        service.confirmAppointment(lastMinute.getId());
        at(slot.plusMinutes(15)).checkIn(lastMinute.getId());
        assertEquals(AppointmentStatus.CHECKED_IN, service.getAppointment(lastMinute.getId()).getStatus());

        Appointment late = service.bookAppointment(40, 1, slot.plusHours(1));
        service.confirmAppointment(late.getId());
        assertThrows(IllegalArgumentException.class, () -> at(slot.plusHours(1).plusMinutes(16)).checkIn(late.getId()));
        assertEquals(AppointmentStatus.CONFIRMED, service.getAppointment(late.getId()).getStatus());
    }

    @Test
    void rejectsCheckInForNonConfirmedAppointments() {
        Appointment booked = service.bookAppointment(10, 1, slot);
        assertThrows(IllegalArgumentException.class, () -> at(slot).checkIn(booked.getId()));
        assertEquals(AppointmentStatus.BOOKED, service.getAppointment(booked.getId()).getStatus());

        Appointment checkedIn = service.bookAppointment(20, 2, slot);
        service.confirmAppointment(checkedIn.getId());
        at(slot).checkIn(checkedIn.getId());
        assertThrows(IllegalArgumentException.class, () -> at(slot).checkIn(checkedIn.getId()));
        assertEquals(AppointmentStatus.CHECKED_IN, service.getAppointment(checkedIn.getId()).getStatus());

        Appointment completed = service.bookAppointment(30, 3, slot);
        service.confirmAppointment(completed.getId());
        at(slot).checkIn(completed.getId());
        at(slot).completeAppointment(completed.getId());
        assertThrows(IllegalArgumentException.class, () -> at(slot).checkIn(completed.getId()));
        assertEquals(AppointmentStatus.COMPLETED, service.getAppointment(completed.getId()).getStatus());

        Appointment cancelled = service.bookAppointment(40, 1, slot.plusHours(1));
        service.cancelAppointment(cancelled.getId());
        assertThrows(IllegalArgumentException.class, () -> at(slot.plusHours(1)).checkIn(cancelled.getId()));
        assertEquals(AppointmentStatus.CANCELLED, service.getAppointment(cancelled.getId()).getStatus());
    }

    @Test
    void completesCheckedInAppointmentAtOrAfterScheduledTime() {
        Appointment atStart = service.bookAppointment(10, 1, slot);
        service.confirmAppointment(atStart.getId());
        at(slot.minusMinutes(10)).checkIn(atStart.getId());

        assertThrows(IllegalArgumentException.class,
                () -> at(slot.minusMinutes(1)).completeAppointment(atStart.getId()));
        assertEquals(AppointmentStatus.CHECKED_IN, service.getAppointment(atStart.getId()).getStatus());

        at(slot).completeAppointment(atStart.getId());
        assertEquals(AppointmentStatus.COMPLETED, service.getAppointment(atStart.getId()).getStatus());

        Appointment afterStart = service.bookAppointment(20, 2, slot);
        service.confirmAppointment(afterStart.getId());
        at(slot).checkIn(afterStart.getId());
        at(slot.plusMinutes(5)).completeAppointment(afterStart.getId());
        assertEquals(AppointmentStatus.COMPLETED, service.getAppointment(afterStart.getId()).getStatus());
    }

    @Test
    void rejectsCompletingNonCheckedInAppointments() {
        Appointment booked = service.bookAppointment(10, 1, slot);
        assertThrows(IllegalArgumentException.class, () -> at(slot).completeAppointment(booked.getId()));
        assertEquals(AppointmentStatus.BOOKED, service.getAppointment(booked.getId()).getStatus());

        Appointment confirmed = service.bookAppointment(20, 2, slot);
        service.confirmAppointment(confirmed.getId());
        assertThrows(IllegalArgumentException.class, () -> at(slot).completeAppointment(confirmed.getId()));
        assertEquals(AppointmentStatus.CONFIRMED, service.getAppointment(confirmed.getId()).getStatus());

        Appointment cancelled = service.bookAppointment(30, 3, slot);
        service.cancelAppointment(cancelled.getId());
        assertThrows(IllegalArgumentException.class, () -> at(slot).completeAppointment(cancelled.getId()));
        assertEquals(AppointmentStatus.CANCELLED, service.getAppointment(cancelled.getId()).getStatus());
    }
}
