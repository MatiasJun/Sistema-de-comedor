import ProductCard from "@/components/molecules/product-card";
import { useGetCombo } from "@/hooks/use-get-combo";
import { useCartStore } from "@/store/cart";

export default function Combos() {
  const { combos } = useGetCombo();
  const { addCombo } = useCartStore();
  return (
    <>
      {combos?.map((combo) => (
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
