package clinic.ui;

import clinic.model.Appointment;
import clinic.model.Doctor;
import clinic.repository.*;
import clinic.service.AppointmentService;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class ConsoleApplication {

    private final Scanner scanner = new Scanner(System.in);

    private final DoctorRepository doctorRepository =
            new InMemoryDoctorRepository();

    private final AppointmentRepository appointmentRepository =
            new InMemoryAppointmentRepository();

    private final AppointmentService service =
            new AppointmentService(
                    appointmentRepository,
                    doctorRepository,
                    Clock.systemDefaultZone()
            );

    public void start() {

        boolean running = true;

        while (running) {

            printMenu();

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1" -> showDoctors();
                case "2" -> bookAppointment();
                case "3" -> viewAppointments();
                case "4" -> confirmAppointment();
                case "5" -> cancelAppointment();
                case "6" -> rescheduleAppointment();
                case "7" -> checkIn();
                case "8" -> completeAppointment();

                case "0" -> {
                    running = false;
                    System.out.println("Goodbye!");
                }

                default -> System.out.println("Invalid menu choice.");
            }
        }
    }

    private void printMenu() {

        System.out.println("\n===== CLINIC APPOINTMENT SYSTEM =====");
        System.out.println("1. Show Doctors");
        System.out.println("2. Book Appointment");
        System.out.println("3. View Patient Appointments");
        System.out.println("4. Confirm Appointment");
        System.out.println("5. Cancel Appointment");
        System.out.println("6. Reschedule Appointment");
        System.out.println("7. Check In");
        System.out.println("8. Complete Appointment");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }

    private void showDoctors() {

        for (Doctor doctor : doctorRepository.findAll()) {
            System.out.println(doctor);
        }
    }

    private void bookAppointment() {

        try {

            System.out.print("Patient ID: ");
            int patientId = Integer.parseInt(scanner.nextLine());

            showDoctors();

            System.out.print("Doctor ID: ");
            int doctorId = Integer.parseInt(scanner.nextLine());

            System.out.print("Date (yyyy-MM-ddTHH:mm): ");
            LocalDateTime dateTime =
                    LocalDateTime.parse(scanner.nextLine());

            Appointment appointment =
                    service.bookAppointment(patientId, doctorId, dateTime);

            System.out.println("Booking successful!");
            System.out.println(appointment);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewAppointments() {

        try {

            System.out.print("Patient ID: ");
            int patientId = Integer.parseInt(scanner.nextLine());

            List<Appointment> appointments =
                    service.getPatientAppointments(patientId);

            if (appointments.isEmpty()) {
                System.out.println("No appointments found.");
                return;
            }

            appointments.forEach(System.out::println);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void confirmAppointment() {

        executeAppointmentAction(
                "Appointment ID: ",
                service::confirmAppointment,
                "Appointment confirmed."
        );
    }

    private void cancelAppointment() {

        executeAppointmentAction(
                "Appointment ID: ",
                service::cancelAppointment,
                "Appointment cancelled."
        );
    }

    private void checkIn() {

        executeAppointmentAction(
                "Appointment ID: ",
                service::checkIn,
                "Check-in successful."
        );
    }

    private void completeAppointment() {

        executeAppointmentAction(
                "Appointment ID: ",
                service::completeAppointment,
                "Appointment completed."
        );
    }

    private void rescheduleAppointment() {

        try {

            System.out.print("Appointment ID: ");
            int id = Integer.parseInt(scanner.nextLine());

            System.out.print("New date (yyyy-MM-ddTHH:mm): ");
            LocalDateTime dateTime =
                    LocalDateTime.parse(scanner.nextLine());

            service.rescheduleAppointment(id, dateTime);

            System.out.println("Appointment rescheduled.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void executeAppointmentAction(
            String prompt,
            java.util.function.IntConsumer action,
            String successMessage) {

        try {

            System.out.print(prompt);
            int id = Integer.parseInt(scanner.nextLine());

            action.accept(id);

            System.out.println(successMessage);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}