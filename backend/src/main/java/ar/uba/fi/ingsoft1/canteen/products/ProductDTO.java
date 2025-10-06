package ar.uba.fi.ingsoft1.canteen.products;

record ProductDTO(
        long id,
        String name,
        String description,
        String category,
        float price,
        int stock
) {
    public ProductDTO(Product product) {
        this(product.getId(), product.getName(), product.getDescription(), product.getCategory(), product.getPrice(), product.getStock());
    }
}
