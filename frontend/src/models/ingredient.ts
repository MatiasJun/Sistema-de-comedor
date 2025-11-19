import { z } from "zod";

export type Ingredient = {
    id: number;
    name: string;
    stock: number;
};

export type GetIngredientsResponse = Ingredient[];

export type EditIngredientStock = {
    stock: number;
};

export const CreateIngredientSchema = z.object({
    name: z.string().min(1, "El nombre es obligatorio"),
    stock: z.number().nonnegative("El stock debe ser >= 0"),
});

export type CreateIngredientType = z.infer<typeof CreateIngredientSchema>;
