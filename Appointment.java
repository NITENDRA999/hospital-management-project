import java.time.LocalDate;
import java.time.LocalTime;

public record Appointment(
        int id,
        Patient patient,
        Doctor doctor,
        LocalDate date,
        LocalTime time,
        double fee,
        AppointmentStatus status) {

    public Appointment withStatus(AppointmentStatus newStatus) {
        return new Appointment(id, patient, doctor, date, time, fee, newStatus);
    }

    @Override
    public String toString() {
        return "Appointment ID: " + id
                + " | Patient: " + patient.name()
                + " | Doctor: " + doctor.name()
                + " | Date: " + date
                + " | Time: " + time
                + " | Fee: Rs." + fee
                + " | Status: " + status;
    }
}
