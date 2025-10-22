import { apiRequest } from "@/lib/utils";
import { api } from "./api";
import { BackofficeOrder } from "@/models/backoffice-order";

export const orderService = {
    getOrders: (status: string) =>
        apiRequest<BackofficeOrder[]>(api.get(`/orders?status=${status}`)),

    updateOrderStatus: (id: number, newStatus: string) =>
        apiRequest<BackofficeOrder>(
            api.patch(`/orders/${id}`, { status: newStatus })
        ),
};
