import { useEffect, useState } from "react";
import { BackofficeOrder } from "@/models/backoffice-order";
import { orderService } from "@/services/order";

const TABS = [
    { label: "Pendientes", status: "PENDING" },
    { label: "En Preparación", status: "IN_PROGRESS" },
    { label: "Listos para Retirar", status: "READY_FOR_PICKUP" },
];

export default function Orders() {
    const [activeTab, setActiveTab] = useState(0);
    const [orders, setOrders] = useState<BackofficeOrder[]>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const handleStatusChange = async (orderId: number) => {
        const currentStatus = TABS[activeTab].status;
        let nextStatus: string | null = null;

        if (currentStatus === "PENDING") nextStatus = "IN_PROGRESS";
        else if (currentStatus === "IN_PROGRESS") nextStatus = "READY_FOR_PICKUP";
        else if (currentStatus === "READY_FOR_PICKUP") nextStatus = "COMPLETED";

        if (!nextStatus) return;

        try {
            setLoading(true);
            await orderService.updateOrderStatus(orderId, nextStatus);
            setOrders((prev) => prev.filter((o) => o.id !== orderId));
        } catch (err: unknown) {
            if (err instanceof Error) {
                setError(err.message);
            } else {
                setError("Error desconocido");
            }
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        setLoading(true);
        setError(null);
        orderService.getOrders(TABS[activeTab].status)
            .then((data) => setOrders(data ?? []))
            .catch((err) => setError(err?.message || "Error desconocido"))
            .finally(() => setLoading(false));
    }, [activeTab]);

    return (
        <main className="flex-1 p-8">
            <header className="mb-8">
                <h2 className="text-4xl font-bold text-slate-900 dark:text-white">
                    Pedidos
                </h2>
            </header>

            {/* Tabs */}
            <div className="border-b border-slate-200 dark:border-slate-800">
                <nav aria-label="Tabs" className="flex gap-8">
                    {TABS.map((tab, idx) => (
                        <button
                            key={tab.status}
                            onClick={() => setActiveTab(idx)}
                            className={`pb-4 px-1 border-b-2 font-semibold ${activeTab === idx
                                ? "border-primary text-primary"
                                : "border-transparent text-slate-500 dark:text-slate-400 hover:text-primary hover:border-primary/50"
                                }`}
                        >
                            {tab.label}
                        </button>
                    ))}
                </nav>
            </div>

            {/* Orders List */}
            <div className="mt-6 space-y-4">
                {loading && <div className="text-center text-slate-500">Cargando...</div>}
                {error && <div className="text-center text-red-500">{error}</div>}
                {!loading && !error && orders.length === 0 && (
                    <div className="text-center text-slate-500">No hay pedidos</div>
                )}
                {orders.map((order) => (
                    <div key={order.id} className="bg-white dark:bg-slate-900/50 rounded-lg shadow-sm">
                        <div className="py-2 px-3 border-b border-slate-200 dark:border-slate-800">
                            <h3 className="text-lg font-semibold text-slate-900 dark:text-white">Pedido #{order.id}</h3>
                        </div>

                        <div className="py-2 px-3 grid grid-cols-1 md:grid-cols-3 gap-2 items-start text-sm">
                            <div>
                                <p className="text-xs text-slate-500 dark:text-slate-400">Hora</p>
                                <p className="font-medium text-slate-800 dark:text-slate-200">{order.time}</p>
                            </div>

                            <div>
                                <p className="text-xs text-slate-500 dark:text-slate-400">Cliente</p>
                                <p className="font-medium text-slate-800 dark:text-slate-200">{order.userName} {order.userSurname}</p>
                            </div>

                            <div>
                                <p className="text-xs text-slate-500 dark:text-slate-400">Items</p>
                                <div className="font-medium text-slate-800 dark:text-slate-200">
                                    <ul className="list-disc pl-5 space-y-1">
                                        {order.items.map((it, idx) => (
                                            <li key={idx} className="text-sm">{it.quantity} x {it.productName}</li>
                                        ))}
                                    </ul>
                                </div>
                            </div>
                        </div>

                        <div className="py-2 px-3 bg-slate-50 dark:bg-slate-900/70 rounded-b-lg flex justify-end">
                            <button onClick={() => handleStatusChange(order.id)}
                                className="bg-primary text-white font-semibold py-1 px-3 rounded-md hover:bg-primary/90 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary/50 dark:focus:ring-offset-background-dark transition text-sm">
                                {activeTab === 1 ? "Listo para retirar" : activeTab === 2 ? "Retirado" : "Confirmar"}
                            </button>
                        </div>
                    </div>
                ))}
            </div>
        </main>
    );
}
