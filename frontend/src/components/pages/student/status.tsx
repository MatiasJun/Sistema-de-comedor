import { AlertCircle, ChefHat, CircleCheckBig, Clock } from "lucide-react";
import { useCallback, useEffect, useState, ElementType } from "react";
import { useNavigate } from "react-router";

import { Button } from "@/components/ui/button";
import { OrderStatus } from "@/models/order";
import { orderService } from "@/services/order";
import { useOrderStore } from "@/store/order";
import toast from "react-hot-toast";

type StatusItem = {
    label: string,
    icon: ElementType,
    color: string,
    bgColor: string,
    borderColor: string,
    description: string,
}
type VisibleOrderStatus = Exclude<OrderStatus, "COMPLETED">;

const statusConfig: Record<VisibleOrderStatus, StatusItem> = {
  "PENDING": {
    label: "Pendiente",
    icon: Clock,
    color: "text-yellow-600",
    bgColor: "bg-yellow-50",
    borderColor: "border-yellow-200",
    description: "Tu pedido está siendo procesado",
  },
  "IN_PROGRESS": {
    label: "En Preparación",
    icon: ChefHat,
    color: "text-blue-600",
    bgColor: "bg-blue-50",
    borderColor: "border-blue-200",
    description: "Tu pedido está siendo preparado",
  },
  "READY_FOR_PICKUP": {
    label: "Listo para Retirar",
    icon: CircleCheckBig,
    color: "text-green-600",
    bgColor: "bg-green-50",
    borderColor: "border-green-200",
    description: "Tu pedido está listo para ser retirado",
  }
};

export default function Status() {
  const navigate = useNavigate();
  const { order, updateStatus } = useOrderStore();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [lastUpdated, setLastUpdated] = useState<Date>(new Date());
  const [currentStatus, setCurrentStatus] = useState<StatusItem>(statusConfig["PENDING"]);
  const fetchOrderStatus = useCallback(async () => {
    if (!order?.orderId) return;
    setLoading(true);
    setError(null);
    const response = await orderService.getOrderById(order.orderId);
    if (!response) {
      setError("Error al obtener el estado del pedido");
      return;
    }
    if (response.status === "COMPLETED") {
      navigate("/");
      return;
    }
    updateStatus(response.status);
    
    // Only set current status if it's a visible status (not COMPLETED)
    if (order.status in statusConfig) {
      setCurrentStatus(statusConfig[order.status as VisibleOrderStatus]);
    }
    setLastUpdated(new Date());
    setLoading(false);
  }, [order?.orderId, updateStatus, navigate, order?.status]);

  useEffect(() => {
    if (!order?.orderId) return;
    fetchOrderStatus();
    const interval = setInterval(fetchOrderStatus, 120000);

    return () => clearInterval(interval);
  }, [order?.orderId, fetchOrderStatus]);

  if (!order) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50">
        <div className="text-center">
          <AlertCircle className="h-16 w-16 text-gray-400 mx-auto mb-4" />
          <h1 className="text-2xl font-bold text-gray-600 mb-2">No hay pedido activo</h1>
          <p className="text-gray-500 mb-4">No se encontró ningún pedido en progreso</p>
          <Button onClick={() => navigate("/")}>Hacer un pedido</Button>
        </div>
      </div>
    );
  }

  const IconComponent = currentStatus?.icon || AlertCircle;

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-2xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="text-center mb-8">
          <h1 className="text-3xl font-bold text-gray-900">Estado del Pedido</h1>
          <p className="text-gray-600 mt-2">Pedido #{order.orderId}</p>
        </div>

        <div className={`bg-white rounded-lg shadow-sm border-2 ${currentStatus?.borderColor} p-8 mb-6`}>
          <div className="text-center">
            <div
              className={`inline-flex items-center justify-center w-16 h-16 rounded-full ${currentStatus?.bgColor} mb-4`}
            >
              <IconComponent className={`h-8 w-8 ${currentStatus?.color}`} />
            </div>

            <h2 className={`text-2xl font-bold ${currentStatus?.color} mb-2`}>{currentStatus?.label}</h2>

            <p className="text-gray-600 mb-6">{currentStatus?.description}</p>

            <div className="flex justify-center items-center space-x-4 mb-6">
              {Object.entries(statusConfig).map(([status, config], index) => {
                const isActive = order.status === status;
                const isCurrent = order.status === status;

                return (
                  <div key={status} className="flex items-center">
                    <div
                      className={`flex items-center justify-center w-8 h-8 rounded-full border-2 ${
                        isActive
                          ? `${config.borderColor} ${config.bgColor} ${config.color}`
                          : "border-gray-300 text-gray-400"
                      } ${isCurrent ? "ring-2 ring-offset-2 ring-blue-500" : ""}`}
                    >
                      <config.icon className="h-4 w-4" />
                    </div>
                    {index < Object.keys(statusConfig).length - 1 && (
                      <div
                        className={`w-12 h-0.5 mx-2 ${isActive ? "bg-green-400" : "bg-gray-300"}`}
                      />
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        </div>

        <div className="bg-white rounded-lg shadow-sm border p-6">
          <div className="flex justify-between items-center mb-4">
            <div>
              <p className="text-sm text-gray-600">Última actualización: {lastUpdated.toLocaleTimeString()}</p>
              {loading && <p className="text-sm text-blue-600">Actualizando estado...</p>}
              {error && <p className="text-sm text-red-600">{error}</p>}
            </div>
            <Button variant="outline" onClick={fetchOrderStatus} disabled={loading}>
              {loading ? "Actualizando..." : "Actualizar"}
            </Button>
          </div>

          <div className="space-y-3">
            {order.status === "PENDING" && (
              <div className="bg-yellow-50 border border-yellow-200 rounded-lg p-4">
                <p className="text-sm text-yellow-800">
                  Tu pedido está en cola para ser procesado. Te notificaremos cuando comience la preparación.
                </p>
              </div>
            )}

            {order.status === "IN_PROGRESS" && (
              <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
                <p className="text-sm text-blue-800">
                  Nuestro equipo está preparando tu pedido.
                </p>
              </div>
            )}

            {order.status === "READY_FOR_PICKUP" && (
              <div className="bg-green-50 border border-green-200 rounded-lg p-4">
                <p className="text-sm text-green-800">
                  ¡Tu pedido está listo! Dirígete al mostrador de retiro para recogerlo.
                </p>
              </div>
            )}
          </div>
            <div className="mt-6 space-y-3">
                {order.status === "PENDING" && (
                    <Button
                        variant="destructive"
                        onClick={async () => {
                            try {
                                setLoading(true);
                                await orderService.cancelOrder(order.orderId);
                                toast.success("Se canceló el pedido exitosamente");
                                navigate("/"); // volver al inicio o donde prefieras
                            } catch (err: unknown) {
                                if (err instanceof Error) {
                                    setError(err.message);
                                }else {
                                    setError("Error al cancelar el pedido");
                                }
                            } finally {
                                setLoading(false);
                            }
                        }}
                        className="w-full bg-red-500 hover:bg-red-600 text-white"
                    >
                        Cancelar pedido
                    </Button>
                )}
                {/*<Button onClick={() => navigate("/")} className="w-full">
                    Hacer otro pedido
                </Button>*/}
            </div>
        </div>
      </div>
    </div>
  );
}
