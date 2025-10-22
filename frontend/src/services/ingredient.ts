import { apiRequest } from "@/lib/utils";
import { api } from "./api";
import { GetIngredientsResponse } from "@/models/ingredient";

export const ingredientService = {
  getIngredients: () => apiRequest<GetIngredientsResponse>(api.get("/ingredients")),
  deleteIngredient: (id: number) => apiRequest<null>(api.delete(`/ingredients/${id}`))
};
