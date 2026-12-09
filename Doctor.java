public record Doctor(int id, String name, String specialization, double fee) {
    @Override
    public String toString() {
        return id + " | " + name + " | " + specialization + " | Rs." + fee;
    }
}
