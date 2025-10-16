import ProductCard from "@/components/molecules/product-card";
import { useGetCombo } from "@/hooks/use-get-combo";

export default function Combos() {
  const { combos } = useGetCombo();

  return (
    <div>
      {combos?.map((combo) => (
        <ProductCard product={combo} />
      ))}
    </div>
  );
}
