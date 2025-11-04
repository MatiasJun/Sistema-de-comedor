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