
import { Button } from "@/components/ui/button";
import { useCartStore } from "@/store/cart";
import { useNavigate } from "react-router";
import { ShoppingCart, Check } from "lucide-react";
import { useOrderStore } from "@/store/order";
import { orderService } from "@/services/order";
import {useUiStore} from "@/store/uiStore.ts";

export default function Checkout() {
    const {createOrder} = useOrderStore();
  const navigate = useNavigate();
  const { 
    products, 
    combos, 
    offers, 
    getTotalItems,
    clearCart 
  } = useCartStore();
  const { startLoading, stopLoading } = useUiStore();

  const allItems = [
    ...products.map(item => ({ ...item, type: 'product' as const })),
    ...combos.map(item => ({ ...item, type: 'combo' as const })),
    ...offers.map(item => ({ ...item, type: 'offer' as const }))
  ];

  const totalPrice = allItems.reduce((sum, item) => {
    const price = parseFloat(item.price.replace('$', ''));
    return sum + (price * item.quantity);
  }, 0);

  const handleConfirmOrder = async () => {
    const parsedProducts = products.map((p) => ({quantity: p.quantity, productId: p.id}))
    const parsedCombos = combos.map((p) => ({quantity: p.quantity, comboId: p.id}))
    const parsedOffers = offers.map((p) => ({quantity: p.quantity, offerId: p.id}))
    const response =  await orderService.createOrder({products: parsedProducts, combos: parsedCombos,offers: parsedOffers})
        startLoading();
        if (!response) {
            stopLoading();
            return;
        }
    createOrder(response.id);
    clearCart();
    stopLoading();
    navigate('/status');
  };

  if (allItems.length === 0) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <ShoppingCart className="h-16 w-16 text-gray-400 mx-auto mb-4" />
          <h1 className="text-2xl font-bold text-gray-600 mb-2">Tu carrito está vacío</h1>
          <p className="text-gray-500 mb-4">Agrega algunos productos antes de proceder al checkout</p>
          <Button onClick={() => navigate('/')}>
            Ir a productos
          </Button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900">Checkout</h1>
          <p className="text-gray-600 mt-2">Revisa tu pedido antes de confirmar</p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <div className="lg:col-span-2">
            <div className="bg-white rounded-lg shadow-sm border p-6">
              <h2 className="text-xl font-semibold mb-4">
                Tu pedido ({getTotalItems()} items)
              </h2>
              
              <div className="space-y-4">
                {allItems.map((item) => (
                  <div key={`${item.type}-${item.id}`} className="flex justify-between items-center py-3 border-b border-gray-200 last:border-b-0">
                    <div className="flex-1">
                      <h3 className="font-medium text-gray-900">{item.name}</h3>
                      <p className="text-sm text-gray-600 capitalize">{item.type}</p>
                      <p className="text-sm text-gray-500">Cantidad: {item.quantity}</p>
                    </div>
                    <div className="text-right">
                      <p className="font-semibold text-green-600">${item.price}</p>
                      <p className="text-sm text-gray-500">
                        ${(parseFloat(item.price.replace('$', '')) * item.quantity).toFixed(2)} total
                      </p>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
          <div className="lg:col-span-1">
            <div className="bg-white rounded-lg shadow-sm border p-6 sticky top-8">
              <h2 className="text-xl font-semibold mb-4">Resumen del pedido</h2>
              <div className="space-y-3 mb-6">
                <div className="flex justify-between">
                  <span className="text-gray-600">Subtotal</span>
                  <span className="font-medium">${totalPrice.toFixed(2)}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-600">Envío</span>
                  <span className="font-medium text-green-600">Gratis</span>
                </div>
                <hr className="border-gray-200" />
                <div className="flex justify-between text-lg font-bold">
                  <span>Total</span>
                  <span className="text-green-600">${totalPrice.toFixed(2)}</span>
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
                onClick={() => navigate('/')}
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
