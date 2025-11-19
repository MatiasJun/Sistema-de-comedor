import { useState, useEffect } from "react";
import { orderService } from "@/services/order";
import { useCartStore } from "@/store/cart";
import {OrderPreview} from "@/types/order-preview.ts";

export function useOrderPreview() {
    const { products, combos } = useCartStore();
    const [preview, setPreview] = useState<OrderPreview | null>(null);

    useEffect(() => {
        const loadPreview = async () => {
            if (products.length === 0 && combos.length === 0) {
                setPreview(null);
                return;
            }

            const data = {
                products: products.map(p => ({
                    productId: p.id,
                    quantity: p.quantity
                })),
                combos: combos.map(c => ({
                    comboId: c.id,
                    quantity: c.quantity
                }))
            };

            const result = await orderService.previewOrder(data);
            setPreview(result ?? null);
        };

        loadPreview().then();
    }, [products, combos]);

    return { preview };
}
