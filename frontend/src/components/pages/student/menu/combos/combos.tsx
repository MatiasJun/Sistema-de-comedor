import ProductCard from "@/components/molecules/product-card";
import { useGetCombo } from "@/hooks/use-get-combo";
import { useCartStore } from "@/store/cart";

export default function Combos() {
  const { combos } = useGetCombo();
  const { addCombo } = useCartStore();

  const sortedCombos = combos
      ? [...combos].sort((a, b) => (a.stock === 0 ? 1 : b.stock === 0 ? -1 : 0))
      : [];

  return (
    <>
      {sortedCombos?.map((combo) => (
        <ProductCard
          product={combo}
          onClick={() => {
            addCombo({
              id: combo.id,
              name: combo.name,
              quantity: 1,
              price: combo.price.toString(),
            });
          }}
        />
      ))}
    </>
  );
}
