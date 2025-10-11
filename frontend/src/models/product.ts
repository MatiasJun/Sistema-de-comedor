
interface GetProductsResponse {
    id: number,
    name: string,
    description: string,
    category: string,
    price: number,
    stock: number,
    available: boolean
}

export type GetProductsResponseType = GetProductsResponse[]
