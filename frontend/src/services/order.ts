import { apiRequest } from "@/lib/utils";
import { api } from "./api";
import { BackofficeOrder } from "@/models/backoffice-order";
import { OrderDTO } from "@/models/order";
import {
    CreateOrder,
    CreateOrderResponse,
    GetOrderByIdResponse,
    StudentOrderHistory
} from "@/models/order";
import type { OrderPreview } from "@/types/order-preview";

export const orderService = {

    previewOrder: (order: CreateOrder) =>
        apiRequest<OrderPreview>(api.post("/orders/preview", order)),

    createOrder: (order: CreateOrder) =>
        apiRequest<CreateOrderResponse>(api.post("/orders", order)),

    getOrders: (status: string) =>
        apiRequest<BackofficeOrder[]>(api.get(`/orders?status=${status}`)),

    getOrderById: (id: number) =>
        apiRequest<GetOrderByIdResponse>(api.get(`/orders/${id}`)),

    updateOrderStatus: (id: number, newStatus: string) =>
        apiRequest<BackofficeOrder>(
            api.patch(`/orders/${id}`, { status: newStatus })
        ),

    cancelOrder: async (orderId: number) =>
        apiRequest<void>(api.delete(`/orders/${orderId}/cancel`)),

    getStudentOrderHistory: () =>
        apiRequest<StudentOrderHistory[]>(api.get("/orders/history")),

    getActiveUserOrders: (userId: number) =>
        apiRequest<OrderDTO[]>(api.get(`/users/${userId}/orders/active`)),

};
