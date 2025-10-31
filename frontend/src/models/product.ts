
export interface Product {
    id: number,
    name: string,
    description: string,
    category: string,
    price: number,
    stock: number,
    available: boolean
}


export type GetProductsResponseType = Product[]

export type EditProduct = {
    price: number;
    stock: number;
}