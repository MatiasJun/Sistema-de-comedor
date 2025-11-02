import ProductCard from "@/components/molecules/product-card";
import { useGetProducts } from "@/hooks/use-get-product";
import { useCartStore } from "@/store/cart";
import toast from "react-hot-toast";



export default function Products() {
  const { products } = useGetProducts();
  const { addProduct , products: cartProducts } = useCartStore();

  const sortedProducts = products
    ? [...products].sort((a, b) => (a.stock === 0 ? 1 : b.stock === 0 ? -1 : 0))
    : [];

    const handleAddToCart = (product: any) => {
      const existingItem = cartProducts.find((p) => p.id === product.id);

      // toast de error si se llego al stock del producto
      if (existingItem && existingItem.quantity >= product.stock) {
          toast.error("Ya alcanzaste el máximo stock disponible para este producto.");
          return;
      }

      addProduct({
          id: product.id,
          name: product.name,
          quantity: 1,
          stock: product.stock,
          price: product.price.toString(),
      });

      toast.success("Producto agregado al carrito.");
    };

  return (
    <>
      {sortedProducts?.map((product) => (
        <ProductCard
          product={product}
          onClick={() => handleAddToCart(product)}
        />
      ))}
    </>
  );
}
