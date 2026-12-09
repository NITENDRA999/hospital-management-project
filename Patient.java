public record Patient(int id, String name) {
    @Override
    public String toString() {
        return id + " | " + name;
    }
}
