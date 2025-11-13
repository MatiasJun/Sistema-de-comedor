export type OrderStatus = 
  "PENDING" |
  "IN_PROGRESS" |
  "READY_FOR_PICKUP" |
  "COMPLETED" 
;
type Product = {
    productId: number,
    quantity: number,
    stock?: number
}

type Combo = {
    comboId: number,
    quantity: number,
    stock?: number
}


export type OrderItemDTO = {
    id: number,
    productName: string,
    quantity: number,
    price: number;
};


export type OrderDTO = {
    id: number;
    status: OrderStatus;
    items: OrderItemDTO[];
    total: number;
};



type Offer = {
    offerId: number,
    quantity: number
}

export type CreateOrder = {
    products: Product[],
    combos: Combo[],
    offers: Offer[]
}

export type CreateOrderResponse = {
    id: number
    //actually it returns other fields but for now we'll only use the id.
}

export type GetOrderByIdResponse = {
    status: OrderStatus
}

export type StudentOrderItem = {
    id: number;
    productName: string;
    quantity: number;
    price: number;
};

export type StudentOrderHistory = {
    id: number;
    time: string;
    status: OrderStatus;
    total: number;
    items: StudentOrderItem[];
};