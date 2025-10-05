package ar.uba.fi.ingsoft1.canteen.products;

record ProductDTO(
        long id,
        String name,
        String description
) {
    public ProductDTO(Product product) {
        this(product.getId(), product.getName(), product.getDescription());
    }
}
