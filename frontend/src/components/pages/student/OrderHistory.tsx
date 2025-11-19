import React, { useEffect, useState } from "react";
import { orderService } from "@/services/order";
import { StudentOrderHistory } from "@/models/order";
import { Loader2 } from "lucide-react";
import { Card, CardHeader, CardTitle, CardContent } from "@/components/ui/card";

const OrderHistory: React.FC = () => {
    const [orders, setOrders] = useState<StudentOrderHistory[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        orderService
            .getStudentOrderHistory()
            .then((data) => setOrders(data ?? []))
            .catch((err) => console.error("Error al cargar historial:", err))
            .finally(() => setLoading(false));
    }, []);

    if (loading)
        return (
            <div className="flex justify-center items-center h-64">
                <Loader2 className="w-8 h-8 animate-spin text-gray-500" />
            </div>
        );

    if (orders.length === 0)
        return <p className="text-center text-gray-600 mt-10">No tenés pedidos previos.</p>;

    return (
        <div className="p-4 space-y-4">
            <h1 className="text-2xl font-semibold mb-4">Historial de pedidos</h1>

            {orders.map((order) => (
                <Card key={order.id} className="shadow-sm">
                    <CardHeader>
                        <CardTitle>
                            Pedido #{order.id} —{" "}
                            <span className="text-sm text-gray-500">{order.status}</span>
                        </CardTitle>
                    </CardHeader>
                    <CardContent>
                        <p className="text-gray-700 mb-2">Hora: {order.time}</p>
                        <ul className="space-y-1">
                            {order.items.map((item) => (
                                <li key={item.id} className="text-sm">
                                    {item.productName} × {item.quantity} — ${item.price.toFixed(2)}
                                </li>
                            ))}
                        </ul>
                        <p className="mt-3 font-semibold">Total: ${order.total.toFixed(2)}</p>
                    </CardContent>
                </Card>
            ))}
        </div>
    );
};

export default OrderHistory;
