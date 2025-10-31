package ar.uba.fi.ingsoft1.canteen.combos;

public class InsuficientProductStockException extends RuntimeException {
    public InsuficientProductStockException(String message) {
        super(message);
    }
}
