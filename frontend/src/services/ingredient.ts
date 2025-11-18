import { apiRequest } from "@/lib/utils";
import { GetIngredientsResponse } from "@/models/ingredient";

import { api } from "./api";

export const ingredientService = {
  createIngredient: async (data: { name: string; stock: number }) =>
    apiRequest<null>(api.post("/ingredients", data)),
  getIngredients: () => apiRequest<GetIngredientsResponse>(api.get("/ingredients")),
  editIngredientStock: (id: number, newStock: number) =>
    apiRequest<null>(api.patch(`/ingredients/${id}`, { stock: newStock })),
  deleteIngredient: (id: number) => apiRequest<null>(api.delete(`/ingredients/${id}`)),
};
