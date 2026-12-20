package library;

/** Custom exception for invalid input and rule violations. */
public class LibraryException extends Exception {

    public LibraryException(String message) {
        super(message);
    }
}
