package clinic.model;

public class Doctor {

    private final int id;
    private final String name;
    private final String specialty;
    private final boolean available;

    public Doctor(int id, String name, String specialty, boolean available) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid doctor ID");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Doctor name is required");
        }

        if (specialty == null || specialty.isBlank()) {
            throw new IllegalArgumentException("Specialty is required");
        }

        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSpecialty() {
        return specialty;
    }

    public boolean isAvailable() {
        return available;
    }

    @Override
    public String toString() {
        return "Dr. " + name +
                " | Specialty: " + specialty +
                " | Available: " + available;
    }
}