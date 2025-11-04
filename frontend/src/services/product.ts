import { apiRequest } from "@/lib/utils";
import { GetProductsResponseType, EditProduct, CreateProductType } from "@/models/product";
import { api } from "./api";

export const menuService = {
    getMenuProducts: () =>
        apiRequest<GetProductsResponseType>(api.get("/products")),

    createProduct: (newProduct: CreateProductType) =>
        apiRequest<null>(api.post("/products", newProduct)),

    editProduct: (id: number, newProduct: EditProduct) =>
        apiRequest<null>(api.patch(`/products/${id}`, newProduct)),

    toggleProduct: (id: number, enabled: boolean) =>
        apiRequest<null>(api.patch(`/products/${id}/enabled?enabled=${enabled}`)),
};
