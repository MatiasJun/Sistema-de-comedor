package ar.uba.fi.ingsoft1.canteen.user;

public class UnverifiedUserException extends RuntimeException {
    public UnverifiedUserException(String message) {
        super(message);
    }
}
