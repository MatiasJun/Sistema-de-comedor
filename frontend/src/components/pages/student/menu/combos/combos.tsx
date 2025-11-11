import ProductCard from "@/components/molecules/product-card";
import { useGetCombo } from "@/hooks/use-get-combo";
import { useCartStore } from "@/store/cart";
import toast from "react-hot-toast";

export default function Combos() {
  const { combos } = useGetCombo();
  const { addCombo , combos: cartCombos} = useCartStore();

  const sortedCombos = combos
      ? [...combos].sort((a, b) => (a.stock === 0 ? 1 : b.stock === 0 ? -1 : 0))
      : [];

    const handleAddToCart = (product: any) => {
        const existingItem = cartCombos.find((p) => p.id === product.id);

        // toast de error si se llego al stock del producto
        if (existingItem && existingItem.quantity >= product.stock) {
            toast.error("Ya alcanzaste el máximo stock disponible para este combo.");
            return;
        }

        addCombo({
            id: product.id,
            name: product.name,
            quantity: 1,
            stock: product.stock,
            price: product.price.toString(),
        });

        toast.success("Combo agregado al carrito.");
    };
  return (
    <>
      {sortedCombos?.map((combo) => (
        <ProductCard
          product={combo}
          onClick={() => handleAddToCart(combo)}
          type="combo"
        />
      ))}
    </>
  );
}
