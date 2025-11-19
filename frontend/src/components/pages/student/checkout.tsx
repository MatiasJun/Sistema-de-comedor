import { Button } from "@/components/ui/button";
import { useCartStore } from "@/store/cart";
import { useNavigate } from "react-router";
import { ShoppingCart, Check } from "lucide-react";
import { useOrderStore } from "@/store/order";
import { orderService } from "@/services/order";
import { useUiStore } from "@/store/uiStore";
import { useOrderPreview } from "@/hooks/use-order-preview";

export default function Checkout() {
    const { createOrder } = useOrderStore();
    const navigate = useNavigate();
    const {
        products,
        combos,
        getTotalItems,
        clearCart
    } = useCartStore();

    const { startLoading, stopLoading } = useUiStore();
    const { preview } = useOrderPreview();

    const allItems = [
        ...products.map(item => ({ ...item, type: "product" as const })),
        ...combos.map(item => ({ ...item, type: "combo" as const }))
    ];

    const handleConfirmOrder = async () => {
        startLoading();

        const parsedProducts = products.map(p => ({ productId: p.id, quantity: p.quantity }));
        const parsedCombos = combos.map(c => ({ comboId: c.id, quantity: c.quantity }));

        const response = await orderService.createOrder({
            products: parsedProducts,
            combos: parsedCombos
        });

        if (!response) {
            stopLoading();
            return;
        }

        createOrder(response.id);
        clearCart();
        stopLoading();
        navigate("/status");
    };

    // -------------------------
    // 3. EMPTY CART
    // -------------------------
    if (allItems.length === 0) {
        return (
            <div className="min-h-screen flex items-center justify-center">
                <div className="text-center">
                    <ShoppingCart className="h-16 w-16 text-gray-400 mx-auto mb-4" />
                    <h1 className="text-2xl font-bold text-gray-600 mb-2">Tu carrito está vacío</h1>
                    <p className="text-gray-500 mb-4">Agrega algunos productos antes de proceder al checkout</p>
                    <Button onClick={() => navigate("/")}>Ir a productos</Button>
                </div>
            </div>
        );
    }

    const subtotal = preview?.subtotal ?? 0;
    const total = preview?.total ?? 0;

    return (
        <div className="min-h-screen bg-gray-50 py-8">
            <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
                <div className="mb-8">
                    <h1 className="text-3xl font-bold text-gray-900">Checkout</h1>
                    <p className="text-gray-600 mt-2">Revisa tu pedido antes de confirmar</p>
                </div>

                <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                    {/* LISTA DE ITEMS */}
                    <div className="lg:col-span-2">
                        <div className="bg-white rounded-lg shadow-sm border p-6">
                            <h2 className="text-xl font-semibold mb-4">
                                Tu pedido ({getTotalItems()} items)
                            </h2>

                            <div className="space-y-4">
                                {allItems.map(item => (
                                    <div
                                        key={`${item.type}-${item.id}`}
                                        className="flex justify-between items-center py-3 border-b border-gray-200 last:border-b-0"
                                    >
                                        <div className="flex-1">
                                            <h3 className="font-medium text-gray-900">{item.name}</h3>
                                            <p className="text-sm text-gray-600 capitalize">{item.type}</p>
                                            <p className="text-sm text-gray-500">Cantidad: {item.quantity}</p>
                                        </div>

                                        <div className="text-right">
                                            <p className="font-semibold text-green-600">${item.price}</p>
                                            <p className="text-sm text-gray-500">
                                                $
                                                {(
                                                    parseFloat(item.price.replace("$", "")) * item.quantity
                                                ).toFixed(2)}{" "}
                                                total
                                            </p>
                                        </div>
                                    </div>
                                ))}
                            </div>
                        </div>
                    </div>

                    {/* RESUMEN DEL PEDIDO */}
                    <div className="lg:col-span-1">
                        <div className="bg-white rounded-lg shadow-sm border p-6 sticky top-8">
                            <h2 className="text-xl font-semibold mb-4">Resumen del pedido</h2>

                            <div className="space-y-3 mb-6">

                                {/* SUBTOTAL */}
                                <div className="flex justify-between">
                                    <span className="text-gray-600">Subtotal</span>
                                    <span className="font-medium">
                    ${subtotal.toFixed(2)}
                  </span>
                                </div>

                                {/* DESCUENTOS POR OFERTAS */}
                                {preview && preview?.offers.length > 0 &&
                                    preview?.offers.map(o => (
                                        <div key={o.offerId} className="flex justify-between text-sm text-green-700">
                                            <span>{o.name}</span>
                                            <span>- ${o.discount.toFixed(2)}</span>
                                        </div>
                                    ))}

                                {/* ENVÍO */}
                                <div className="flex justify-between">
                                    <span className="text-gray-600">Envío</span>
                                    <span className="font-medium text-green-600">Gratis</span>
                                </div>

                                <hr className="border-gray-200" />

                                {/* TOTAL */}
                                <div className="flex justify-between text-lg font-bold">
                                    <span>Total</span>
                                    <span className="text-green-600">
                    ${total.toFixed(2)}
                  </span>
                                </div>
                            </div>

                            <Button
                                onClick={handleConfirmOrder}
                                className="w-full bg-green-600 hover:bg-green-700 text-white font-semibold py-3"
                                size="lg"
                            >
                                <Check className="h-5 w-5 mr-2" />
                                Confirmar Pedido
                            </Button>

                            <Button
                                variant="outline"
                                onClick={() => navigate("/")}
                                className="w-full mt-3 cursor-pointer"
                            >
                                Continuar comprando
                            </Button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}
