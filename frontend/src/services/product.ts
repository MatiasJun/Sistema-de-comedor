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

    getImage: (id: number) => {
        return `${api.defaults.baseURL}/products/${id}/image`;
    },

    updateImage: (id: number, formData: FormData) =>
        apiRequest<void>(
            api.put(`/products/${id}/image`, formData, {
                headers: { "Content-Type": "multipart/form-data" },
            })
        ),

    deleteImage: (id: number) =>
        apiRequest<void>(api.delete(`/products/${id}/image`)),
};
