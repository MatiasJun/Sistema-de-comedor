import ProductCard from "@/components/molecules/product-card";
import { useGetProducts } from "@/hooks/use-get-product";

export default function Products() {
  const { products } = useGetProducts();

  return (
    <div>
      {products?.map((product) => (
        <ProductCard product={product} />
      ))}
    </div>
  );
}
