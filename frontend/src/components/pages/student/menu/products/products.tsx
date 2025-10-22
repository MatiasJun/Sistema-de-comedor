import ProductCard from "@/components/molecules/product-card";
import { useGetProducts } from "@/hooks/use-get-product";
import { useCartStore } from "@/store/cart";

export default function Products() {
  const { products } = useGetProducts();
  const { addProduct } = useCartStore();

  return (
    <>
      {products?.map((product) => (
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
