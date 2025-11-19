export interface OrderPreview {
    id: number;
    userId: number;
    time: string;
    userName: string;
    userSurname: string;
    status: "PENDING" | "CONFIRMED" | "CANCELLED";
    items: OrderPreviewItem[];
    combos: OrderPreviewCombo[];
    offers: OrderPreviewAppliedOffer[];
    subtotal: number;
    total: number;
}

export interface OrderPreviewItem {
    id: number | null;
    productName: string;
    quantity: number;
    price: number;
}

export interface OrderPreviewCombo {
    id: number;
    name: string;
    description: string;
    price: number;
    stock: number;
    available: boolean;
}

export interface OrderPreviewAppliedOffer {
    offerId: number;
    name: string;
    description: string;
    discount: number;
}
