import { useEffect, useState } from "react";
import { orderService } from "@/services/order";
import { Button } from "@/components/ui/button";
import { useNavigate } from "react-router";
import {useSessionStore} from "@/store/session.ts";

type Order = {
    id: number;
    status: "PENDING" | "IN_PROGRESS" | "READY_FOR_PICKUP" | "COMPLETED";
    totalAmount?: number;
    createdAt?: string;
};

export default function MyOrders() {
    const [orders, setOrders] = useState<Order[]>([]);
    const { session } = useSessionStore();
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const navigate = useNavigate();

    const userId = session?.id;
    useEffect(() => {
        if (!userId) return;
        const fetchOrders = async () => {
            setLoading(true);
            try {
                const response = await orderService.getActiveUserOrders(Number(userId));
                if (response) setOrders(response);
            } catch (err) {
                console.error("Error al obtener pedidos:", err);
                setError("No se pudieron cargar tus pedidos");
            } finally {
                setLoading(false);
            }
        };
        fetchOrders();
    }, [userId]);

    if (loading) return <p className="text-center mt-10">Cargando pedidos...</p>;
    if (error) return <p className="text-center text-red-600 mt-10">{error}</p>;

    return (
        <div className="min-h-screen bg-gray-50 py-8">
            <div className="max-w-3xl mx-auto px-4">
                <h1 className="text-3xl font-bold mb-6 text-center">Mis pedidos</h1>
                {orders.length === 0 ? (
                    <div className="text-center text-gray-500">
                        No hay pedidos activos para mostrar
                    </div>
                ) : (
                    <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
                        {orders.map((order) => (
                            <div
                                key={order.id}
                                className="p-6 bg-white border border-gray-200 rounded-2xl shadow-sm hover:shadow-md transition-shadow duration-300 flex flex-col justify-between"
                            >
                                <div>
                                    <p className="font-semibold text-gray-900 mb-1">
                                        Pedido #{order.id}
                                    </p>
                                    <p
                                        className={`text-sm font-medium ${
                                            order.status === "READY_FOR_PICKUP"
                                                ? "text-green-600"
                                                : order.status === "IN_PROGRESS"
                                                    ? "text-blue-600"
                                                    : order.status === "PENDING"
                                                        ? "text-yellow-600"
                                                        : "text-gray-500"
                                        }`}
                                    >
                                        Estado: {order.status.replace("_", " ")}
                                    </p>
                                    {order.createdAt && (
                                        <p className="text-xs text-gray-500 mt-2">
                                            Fecha: {new Date(order.createdAt).toLocaleString()}
                                        </p>
                                    )}
                                    {order.totalAmount && (
                                        <p className="text-sm text-gray-700 mt-1">
                                            Total: ${order.totalAmount.toFixed(2)}
                                        </p>
                                    )}
                                </div>

                                <Button
                                    variant="outline"
                                    className="mt-4 w-full cursor-pointer hover:bg-gray-100 hover:scale-[1.02] transition-transform"
                                    onClick={() => navigate(`/status/${order.id}`)}
                                >
                                    Ver detalle
                                </Button>
                            </div>
                        ))}
                    </div>
                )}
            </div>
        </div>
    );
}
