package ar.uba.fi.ingsoft1.canteen.orders;

public class CancelInvalidStatusException extends RuntimeException {
    public CancelInvalidStatusException(String message) {
        super(message);
    }
}
