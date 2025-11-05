import { useEffect, useState, useTransition } from "react";
import { GetIngredientsResponse } from "@/models/ingredient";
import { ingredientService } from "@/services/ingredient";

export const useGetIngredients = () => {
  const [ingredients, setIngredients] = useState<GetIngredientsResponse>([]);
  const [isLoading, startTransition] = useTransition();
  useEffect(() => {
    startTransition(async () => {
      const response = await ingredientService.getIngredients();
      if (!response) return;
      setIngredients(response);
      if (response.length == 0) {
        return;
      }
    });
  }, []);

  return { ingredients, setIngredients, isLoading, startTransition };
};
