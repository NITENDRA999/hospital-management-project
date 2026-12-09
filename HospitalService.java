import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class HospitalService {
    // Predefined data as required in the assessment.
    private final List<Doctor> doctors = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    // Sample patient records: the assessment asks for patient search but supplies no patient list.
    private final Map<Integer, Patient> patients = Map.of(
            201, new Patient(201, "Rahul"),
            202, new Patient(202, "Priya"),
            203, new Patient(203, "Aman"),
            204, new Patient(204, "Sneha"),
            205, new Patient(205, "Rohit")
    );

    private final List<Appointment> appointments = new ArrayList<>();
    private final AtomicInteger nextAppointmentId = new AtomicInteger(5001);

    public void displayDoctors() {
        System.out.println("\\n--- ALL DOCTORS ---");
        Supplier<List<Doctor>> doctorSupplier = () -> doctors;
        Consumer<Doctor> printer = System.out::println;
        doctorSupplier.get().forEach(printer);
    }

    public void searchDoctorBySpecialization(String specialization) {
        String search = specialization.strip();
        if (search.isBlank()) {
            System.out.println("Specialization cannot be blank.");
            return;
        }

        doctors.stream()
                .filter(d -> d.specialization().equalsIgnoreCase(search))
                .forEach(System.out::println);
    }

    public void searchPatient(int id) {
        Optional.ofNullable(patients.get(id))
                .ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("Patient not found.")
                );
    }

    public void displayDoctorsAbove600() {
        Predicate<Doctor> feeCondition = doctor -> doctor.fee() > 600;
        doctors.stream().filter(feeCondition).forEach(System.out::println);
    }

    public void displayDoctorsSortedByFee() {
        doctors.stream()
                .sorted(Comparator.comparingDouble(Doctor::fee))
                .forEach(System.out::println);
    }

    public AppointmentResult bookAppointment(int patientId, int doctorId,
                                              LocalDate date, LocalTime time) {
        Optional<Patient> patient = Optional.ofNullable(patients.get(patientId));
        Optional<Doctor> doctor = doctors.stream()
                .filter(d -> d.id() == doctorId)
                .findFirst();

        if (patient.isEmpty()) {
            return new AppointmentResult.Failure("Invalid patient ID.");
        }
        if (doctor.isEmpty()) {
            return new AppointmentResult.Failure("Invalid doctor ID.");
        }

        boolean duplicate = appointments.stream().anyMatch(a ->
                a.doctor().id() == doctorId
                        && a.date().equals(date)
                        && a.time().equals(time)
                        && a.status() == AppointmentStatus.BOOKED);

        if (duplicate) {
            return new AppointmentResult.Failure(
                    "This doctor already has an appointment at that date and time.");
        }

        Appointment appointment = new Appointment(
                nextAppointmentId.getAndIncrement(),
                patient.get(), doctor.get(), date, time,
                doctor.get().fee(), AppointmentStatus.BOOKED);

        appointments.add(appointment);
        return new AppointmentResult.Success(appointment);
    }

    public List<Appointment> getAppointments() {
        return List.copyOf(appointments);
    }

    public Optional<Appointment> searchAppointment(int id) {
        return appointments.stream()
                .filter(a -> a.id() == id)
                .findFirst();
    }

    public boolean cancelAppointment(int id) {
        Optional<Appointment> found = searchAppointment(id);
        if (found.isEmpty() || found.get().status() == AppointmentStatus.CANCELLED) {
            return false;
        }

        Appointment oldAppointment = found.get();
        int index = appointments.indexOf(oldAppointment);
        appointments.set(index, oldAppointment.withStatus(AppointmentStatus.CANCELLED));
        return true;
    }

    public List<Appointment> getTodayAppointments() {
        return appointments.stream()
                .filter(a -> a.date().equals(LocalDate.now()))
                .toList();
    }

    public void generateReport() {
        long total = appointments.size();
        long booked = appointments.stream()
                .filter(a -> a.status() == AppointmentStatus.BOOKED).count();
        long cancelled = appointments.stream()
                .filter(a -> a.status() == AppointmentStatus.CANCELLED).count();

        double revenue = appointments.stream()
                .filter(a -> a.status() == AppointmentStatus.BOOKED)
                .mapToDouble(Appointment::fee)
                .sum();

        Map<String, Long> doctorWise = appointments.stream()
                .filter(a -> a.status() == AppointmentStatus.BOOKED)
                .collect(Collectors.groupingBy(
                        a -> a.doctor().name(), Collectors.counting()));

        System.out.println("\\n========== HOSPITAL REPORT ==========");
        System.out.println("Total Appointments : " + total);
        System.out.println("Booked Appointments: " + booked);
        System.out.println("Cancelled          : " + cancelled);
        System.out.println("Total Revenue      : Rs." + revenue);
        System.out.println("\\nDoctor Wise Appointments:");
        doctorWise.forEach((name, count) ->
                System.out.println(name + " : " + count));

        doctorWise.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresentOrElse(
                        entry -> System.out.println("Most appointments: "
                                + entry.getKey() + " (" + entry.getValue() + ")"),
                        () -> System.out.println("No booked appointments yet.")
                );
    }

    public void generateAsyncReport() {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Callable<String> statisticsTask = () -> {
                long total = appointments.size();
                long booked = appointments.stream()
                        .filter(a -> a.status() == AppointmentStatus.BOOKED).count();
                long cancelled = appointments.stream()
                        .filter(a -> a.status() == AppointmentStatus.CANCELLED).count();
                return "Total: " + total + ", Booked: " + booked
                        + ", Cancelled: " + cancelled;
            };

            Callable<String> revenueTask = () -> {
                double revenue = appointments.stream()
                        .filter(a -> a.status() == AppointmentStatus.BOOKED)
                        .mapToDouble(Appointment::fee)
                        .sum();
                return "Total Revenue: Rs." + revenue;
            };

            Future<String> statisticsFuture = executor.submit(statisticsTask);
            Future<String> revenueFuture = executor.submit(revenueTask);

            CompletableFuture.supplyAsync(() -> {
                        try {
                            return statisticsFuture.get() + "\\n" + revenueFuture.get();
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }, executor)
                    .thenApply(report -> "\\n========== ASYNC REPORT ==========\\n" + report)
                    .thenAccept(System.out::println)
                    .join();

        } finally {
            executor.shutdown();
        }
    }

    // Example of a switch expression (modern Java).
    public String getStatusMessage(AppointmentStatus status) {
        return switch (status) {
            case BOOKED -> "Appointment is booked";
            case CANCELLED -> "Appointment is cancelled";
        };
    }

    // Example use of Function to format a doctor record.
    public void displayDoctorNames() {
        Function<Doctor, String> nameFunction = Doctor::name;
        doctors.stream().map(nameFunction).forEach(System.out::println);
    }
}
