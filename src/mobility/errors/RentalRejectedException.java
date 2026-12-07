package mobility.errors;

public class RentalRejectedException extends IllegalStateException {

    public RentalRejectedException(String message) {
        super(message);
    }
}