package ar.uba.fi.ingsoft1.canteen.orders;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) {
        super(message);
    }
}
