import productImg from "@/assets/images/generic_food.webp";
import { Button } from "@/components/ui/button";
import { menuService } from "@/services/product";
import {comboService} from "@/services/combo.ts";

interface ProductUI {
    id: number;
    name: string;
    description: string;
    price: number;
    stock: number;
}

interface Props {
    product: ProductUI;
    onClick: () => void;
    type?: "product" | "combo";
}

export default function ProductCard({ product, onClick, type = "product" }: Props) {
    const imageUrl =
        type === "combo"
            ? comboService.getImage(product.id)
            : menuService.getImage(product.id);
    const isAvailable = product.stock > 0;

    return (
        <div className="flex w-48 flex-none flex-col gap-2" key={product.id}>
            <div className="relative aspect-square w-full overflow-hidden rounded-lg">
                <img
                    alt={product.description}
                    className={`h-full w-full object-cover ${!isAvailable ? "opacity-50" : ""}`}
                    src={imageUrl || productImg}
                    onError={(e) => {
                        (e.target as HTMLImageElement).src = productImg;
                    }}
                />

                {!isAvailable && (
                    <div className="absolute top-2 right-2 rounded-md bg-red-500 px-2 py-1 text-xs font-semibold text-white shadow-md">
                        No disponible
                    </div>
                )}
            </div>

            <div>
                <p className="font-semibold text-background-dark dark:text-background-light">{product.name}</p>
                <p className="font-semibold text-background-dark dark:text-background-light">
                    ${product.price}
                </p>
                <p className="text-sm text-background-dark/70 dark:text-background-light/70">
                    {product.description}
                </p>

                <Button
                    onClick={isAvailable ? onClick : undefined}
                    disabled={!isAvailable}
                    variant={isAvailable ? "default" : "secondary"}
                    className="mt-2 w-full"
                >
                    {isAvailable ? "Añadir al carrito" : "Sin stock"}
                </Button>
            </div>
        </div>
    );
}
