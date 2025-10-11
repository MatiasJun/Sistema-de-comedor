import { apiRequest } from "@/lib/utils";
import { GetProductsResponseType } from "@/models/product";

import { api } from "./api";

export const menuService = {
  getMenuProducts: () => apiRequest<GetProductsResponseType>(api.post("/products")),
};
