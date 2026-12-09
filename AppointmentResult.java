// A sealed interface restricts the types of booking results.
public sealed interface AppointmentResult
        permits AppointmentResult.Success, AppointmentResult.Failure {

    record Success(Appointment appointment) implements AppointmentResult {}
    record Failure(String message) implements AppointmentResult {}
}
