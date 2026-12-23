package svrs;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * GENERICITY: {@code RecordManager<T>} works with ANY type T.
 * The same class is used for Customer, Vehicle and Rental records.
 * The compiler checks the type, so no casting is needed and a
 * Customer cannot be added to the Vehicle list by mistake.
 */
public final class RecordManager<T> {
    // The records are stored in a generic ArrayList<T>
    private final ArrayList<T> records = new ArrayList<>();

    /** Adds one record (null records are not allowed). */
    public void add(T record) {
        records.add(Objects.requireNonNull(record, "Record is required."));
    }

    /** Returns all records. */
    public List<T> list() {
        // We return a COPY, so code outside cannot delete or change
        // the manager's internal list (encapsulation).
        return new ArrayList<>(records);
    }
}
