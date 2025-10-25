package ar.uba.fi.ingsoft1.canteen.products;

public class InsufficientIngredientStockException extends RuntimeException {
    public InsufficientIngredientStockException(String message) {
        super(message);
    }
}
