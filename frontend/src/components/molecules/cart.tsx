import { Sheet, SheetContent, SheetDescription, SheetHeader, SheetTitle, SheetTrigger } from "@/components/ui/sheet";
import { Button } from "@/components/ui/button";
import Separator from "@/components/ui/separator";
import { useCartStore } from "@/store/cart";
import { Minus, Plus, Trash2, ShoppingCart  } from "lucide-react";
import { useNavigate } from "react-router";
import { useOrderPreview } from "@/hooks/use-order-preview";

interface CartProps {
  children?: React.ReactNode;
}

export default function Cart({ children }: CartProps) {
  const navigate = useNavigate();
  const { 
    products, 
    combos,
    isCartOpen,
    closeCart,
    increaseProductQuantity, 
    decreaseProductQuantity,
    increaseComboQuantity,
    decreaseComboQuantity,
    removeProduct, 
    removeCombo,
    clearCart, 
    getTotalItems,
  } = useCartStore();
  const { preview } = useOrderPreview();

  const allItems = [
    ...products.map(item => ({ ...item, type: 'product' as const })),
    ...combos.map(item => ({ ...item, type: 'combo' as const }))
  ];

  const handleIncrease = (item: typeof allItems[0]) => {
    switch (item.type) {
      case 'product':
        increaseProductQuantity(item.id);
        break;
      case 'combo':
        increaseComboQuantity(item.id);
        break;
    }
  };

  const handleDecrease = (item: typeof allItems[0]) => {
    switch (item.type) {
      case 'product':
        decreaseProductQuantity(item.id);
        break;
      case 'combo':
        decreaseComboQuantity(item.id);
        break;
    }
  };

  const handleRemove = (item: typeof allItems[0]) => {
    switch (item.type) {
      case 'product':
        removeProduct(item.id);
        break;
      case 'combo':
        removeCombo(item.id);
        break;
    }
  };

  const createOrder = async () => {
    navigate("/checkout");
    closeCart();
  }

  return (
    <Sheet open={isCartOpen} onOpenChange={(open) => !open && closeCart()}>
      {children && <SheetTrigger asChild>{children}</SheetTrigger>}
      <SheetContent className="p-4 w-[400px] sm:w-[600px] flex flex-col bg-dark">
        <SheetHeader>
          <div className="flex items-center justify-between">
            <SheetTitle className="flex items-center gap-2">
              <ShoppingCart className="h-5 w-5" />
              Carrito ({getTotalItems()} items)
            </SheetTitle>
          </div>
          <SheetDescription>
            Revisa los productos en tu carrito antes de proceder al pago.
          </SheetDescription>
        </SheetHeader>

        <div className="flex-1 overflow-y-auto py-4">
          {allItems.length === 0 ? (
            <div className="flex flex-col items-center justify-center h-full text-center">
              <ShoppingCart className="h-12 w-12 text-gray-400 mb-4" />
              <p className="text-lg font-medium text-gray-600">Tu carrito está vacío</p>
              <p className="text-sm text-gray-500">Agrega algunos productos para comenzar</p>
            </div>
          ) : (
            <div className="space-y-4">
              {allItems.map((item) => (
                <div key={`${item.type}-${item.id}`} className="flex items-center gap-3 p-3 border rounded-lg">
                  <div className="flex-1">
                    <h4 className="font-medium">{item.name}</h4>
                    <p className="text-sm text-gray-600 capitalize">{item.type}</p>
                    <p className="text-sm font-semibold text-green-600">{item.price}</p>
                    {/*Leyenda de poco stock*/}
                      {item.stock <=5 && item.stock > 1 && (
                    <p className="text-xs text-yellow-600 font-semibold">
                      Últimos {item.stock} en stock
                    </p>
                    )}
                    {/*Leyenda de útlimo en stock*/}
                    {item.stock == 1 && (
                    <p className="text-xs text-yellow-600 font-semibold">
                      Último en stock
                    </p>
                    )}

                  </div>
                  
                  <div className="flex items-center gap-2">
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => handleDecrease(item)}
                      className="h-8 w-8 p-0"
                    >
                      <Minus className="h-3 w-3" />
                    </Button>
                    
                    <span className="w-8 text-center font-medium">{item.quantity}</span>
                    
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => handleIncrease(item)}
                      disabled={item.quantity >= item.stock}
                      className="h-8 w-8 p-0 disabled:opacity-50 disabled:cursor-not-allowed"
                    >
                      <Plus className="h-3 w-3" />
                    </Button>
                    
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => handleRemove(item)}
                      className="h-8 w-8 p-0 text-red-500 hover:text-red-700"
                    >
                      <Trash2 className="h-3 w-3" />
                    </Button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

          {allItems.length > 0 && preview && (
              <div className="border-t pt-4 space-y-4">

                  {/* SUBTOTAL */}
                  <div className="flex justify-between text-sm">
                      <span>Subtotal:</span>
                      <span>${preview.subtotal.toFixed(2)}</span>
                  </div>

                  {/* OFERTAS APLICADAS */}
                  {preview.offers.length > 0 && (
                      <div className="space-y-1 text-sm text-green-700">
                          {preview.offers.map(o => (
                              <div key={o.offerId} className="flex justify-between">
                                  <span>{o.name}</span>
                                  <span>- ${o.discount.toFixed(2)}</span>
                              </div>
                          ))}
                      </div>
                  )}

                  <Separator />

                  {/* TOTAL */}
                  <div className="flex justify-between items-center">
                      <span className="text-lg font-semibold">Total:</span>
                      <span className="text-lg font-bold text-green-600">
        ${preview.total.toFixed(2)}
      </span>
                  </div>

                  <Separator />

                  {/* BOTONES */}
                  <div className="space-y-2">
                      <Button className="w-full" size="lg" onClick={createOrder}>
                          Crear orden
                      </Button>

                      <Button
                          variant="outline"
                          className="w-full"
                          onClick={clearCart}
                      >
                          Limpiar Carrito
                      </Button>
                  </div>
              </div>
          )}

      </SheetContent>
    </Sheet>
  );
}
