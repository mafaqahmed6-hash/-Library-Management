package library;

import java.time.LocalDate;

/** INTERFACE: anything that can calculate an overdue fine. */
public interface Fineable {

    double calculateFine(LocalDate returnDate);
}
