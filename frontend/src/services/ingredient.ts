import { apiRequest } from "@/lib/utils";
import { GetIngredientsResponse } from "@/models/ingredient";

import { api } from "./api";

export const ingredientService = {
  getIngredients: () => apiRequest<GetIngredientsResponse>(api.get("/ingredients")),
  editIngredientStock: (id: number, newStock: number) =>
    apiRequest<null>(api.patch(`/ingredients/${id}`, { stock: newStock })),
  deleteIngredient: (id: number) => apiRequest<null>(api.delete(`/ingredients/${id}`)),
};
