import ProductCard from "@/components/molecules/product-card";
import { useGetProducts } from "@/hooks/use-get-product";
import { useCartStore } from "@/store/cart";

export default function Products() {
  const { products } = useGetProducts();
  const { addProduct } = useCartStore();

    const sortedProducts = products
        ? [...products].sort((a, b) => (a.stock === 0 ? 1 : b.stock === 0 ? -1 : 0))
        : [];

  return (
    <>
      {sortedProducts?.map((product) => (
        <ProductCard
          product={product}
          onClick={() => {
            addProduct({
              id: product.id,
              name: product.name,
              quantity: 1,
              price: product.price.toString(),
            });
          }}
        />
      ))}
    </>
  );
}
