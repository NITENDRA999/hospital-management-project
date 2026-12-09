import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        HospitalService service = new HospitalService();
        boolean running = true;

        while (running) {
            System.out.println("""

                    =====================================
                    HOSPITAL APPOINTMENT MANAGEMENT
                    =====================================
                    1. Display All Doctors
                    2. Search Doctor By Specialization
                    3. Search Patient By ID
                    4. Filter Doctors With Fee Above Rs.600
                    5. Sort Doctors By Consultation Fee
                    6. Book Appointment
                    7. Display All Appointments
                    8. Search Appointment By ID
                    9. Cancel Appointment
                    10. Display Today's Appointments
                    11. Generate Hospital Report
                    12. Generate Async Report
                    13. Exit
                    =====================================
                    """);

            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> service.displayDoctors();
                case 2 -> service.searchDoctorBySpecialization(
                        readText("Enter specialization: "));
                case 3 -> service.searchPatient(readInt("Enter Patient ID: "));
                case 4 -> service.displayDoctorsAbove600();
                case 5 -> service.displayDoctorsSortedByFee();
                case 6 -> bookAppointment(service);
                case 7 -> {
                    var list = service.getAppointments();
                    if (list.isEmpty()) System.out.println("No appointments found.");
                    else list.forEach(System.out::println);
                }
                case 8 -> service.searchAppointment(readInt("Enter Appointment ID: "))
                        .ifPresentOrElse(System.out::println,
                                () -> System.out.println("Appointment not found."));
                case 9 -> {
                    boolean cancelled = service.cancelAppointment(
                            readInt("Enter Appointment ID to cancel: "));
                    System.out.println(cancelled ? "Appointment cancelled."
                            : "Appointment not found or already cancelled.");
                }
                case 10 -> {
                    var today = service.getTodayAppointments();
                    if (today.isEmpty()) System.out.println("No appointments for today.");
                    else today.forEach(System.out::println);
                }
                case 11 -> service.generateReport();
                case 12 -> service.generateAsyncReport();
                case 13 -> {
                    running = false;
                    System.out.println("Thank you for using the application!");
                }
                default -> System.out.println("Invalid choice.");
            }
        }
        sc.close();
    }

    private static void bookAppointment(HospitalService service) {
        System.out.println("\\n========== BOOK APPOINTMENT ==========");
        int patientId = readInt("Enter Patient ID: ");
        int doctorId = readInt("Enter Doctor ID: ");

        try {
            LocalDate date = LocalDate.parse(readText("Enter Date (yyyy-MM-dd): "));
            LocalTime time = LocalTime.parse(readText("Enter Time (HH:mm): "));

            AppointmentResult result = service.bookAppointment(
                    patientId, doctorId, date, time);

            // Pattern matching with the sealed result interface.
            if (result instanceof AppointmentResult.Success success) {
                System.out.println("\\nAppointment booked successfully!");
                System.out.println(success.appointment());
            } else if (result instanceof AppointmentResult.Failure failure) {
                System.out.println(failure.message());
            }
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date/time. Use yyyy-MM-dd and HH:mm.");
        }
    }

    private static int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(sc.nextLine().strip());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readText(String message) {
        System.out.print(message);
        String value = sc.nextLine().strip();
        if (value.isBlank()) {
            System.out.println("Input cannot be blank.");
        }
        return value;
    }
}
