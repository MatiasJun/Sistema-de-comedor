import { OrderStatus } from "@/models/order";
import { create } from "zustand";
import { persist } from "zustand/middleware";

interface Order {
  orderId: number;
  status: OrderStatus;
}

interface State {
  order: Order | null;
  createOrder: (orderID: number) => void;
  getStatus: () => OrderStatus;
  updateStatus: (newStatus: OrderStatus) => void;
}

export const useOrderStore = create<State>()(
  persist(
    (set, get) => ({
      order: null,
      createOrder: (orderId) => {
        set(() => ({
          order: {
            status: "PENDING",
            orderId,
          },
        }));
      },
      getStatus: () => {
        const order = get().order;
        if (!order) return "PENDING";
        return order.status;
      },
      updateStatus: (newStatus) => {
        set((state) => {
          if (!state.order) return state;
          
          return {
            order: {
              ...state.order,
              status: newStatus
            }
          };
        });
      },
    }),
    { name: "order-store" },
  ),
);
