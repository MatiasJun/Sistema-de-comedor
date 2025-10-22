import productImg from "@/assets/images/generic_food.webp";
import { Button } from "@/components/ui/button";

interface ProductUI {
  id: number
  name: string,
  description: string,
  price: number,
}

interface Props {
  product: ProductUI
  onClick: () => void
}

export default function ProductCard({product, onClick}: Props) {
  return (
     <div className="flex w-48 flex-none flex-col gap-2" key={product.id}>
          <div className="aspect-square w-full overflow-hidden rounded-lg">
            <img alt={product.description} className="h-full w-full object-cover" src={productImg} />
          </div>
          <div>
            <p className="font-semibold text-background-dark dark:text-background-light">{product.name}</p>
            <p className="font-semibold text-background-dark dark:text-background-light">${product.price}</p>
            <p className="text-sm text-background-dark/70 dark:text-background-light/70">{product.description}</p>
            <Button onClick={() => onClick()}>Añadir al carrito</Button>
          </div>
        </div>
  )
}
