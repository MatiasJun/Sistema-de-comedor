import { useCallback, useEffect, useState } from "react";
import { GetIngredientsResponse } from "@/models/ingredient";
import { ingredientService } from "@/services/ingredient";

export function useGetIngredients() {
    const [ingredients, setIngredients] = useState<GetIngredientsResponse>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const fetchIngredients = useCallback(async () => {
        setLoading(true);
        setError(null);

        try {
            const data = await ingredientService.getIngredients();
            setIngredients(data ?? []);
        } catch (err: unknown) {
            if (err instanceof Error) setError(err.message);
            else setError("Error desconocido");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        fetchIngredients();
    }, [fetchIngredients]);

    return {
        ingredients,
        setIngredients,
        loading,
        error,
        refetch: fetchIngredients,
    };
}
