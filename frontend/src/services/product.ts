import { apiRequest } from "@/lib/utils";
import { GetProductsResponseType, EditProduct, CreateProductType, ProductStatus } from "@/models/product";
import { api } from "./api";

export const menuService = {
    getMenuProducts: () =>
        apiRequest<GetProductsResponseType>(api.get("/products")),

    createProduct: (newProduct: CreateProductType) =>
        apiRequest<null>(api.post("/products", newProduct)),

    editProduct: (id: number, newProduct: EditProduct) =>
        apiRequest<null>(api.patch(`/products/${id}`, newProduct)),

    toggleProduct: (id: number, status: ProductStatus) =>
        apiRequest<null>(api.patch(`/products/${id}/status?status=${status}`,)),
};
