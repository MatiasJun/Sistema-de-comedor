interface OrderItem {
    productName: string;
    quantity: number;
}

interface BackofficeOrder {
    id: number;
    time: string;
    userName: string;
    userSurname: string;
    items: OrderItem[];
}
export type { BackofficeOrder, OrderItem };