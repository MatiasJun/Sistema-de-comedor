import * as z from "zod";
import { requiredString } from "./common";

export interface Product {
  id: number;
  name: string;
  description: string;
  category: string;
  price: number;
  stock: number;
  available: boolean;
}

export type GetProductsResponseType = Product[];

export type EditProduct = {
  price: number;
  stock: number;
};

const price = z
  .any()
  .refine(v => v !== undefined && v !== null && v !== "", { message: "El precio es obligatorio" })
  .refine(v => {
    const n = Number(v);
    return Number.isFinite(n);
  }, { message: "El precio debe ser un número" })
  .transform(v => Number(v));

const IngredientItem = z.object({
  ingredientId: z.number(),
  quantity: z.number().min(1, "La cantidad debe ser al menos 1"),
});

export const CreateProduct = z.object({
    name: requiredString("El nombre es obligatorio"),
    price,
    description: requiredString("La descripción es obligatoria"),
    category: requiredString("La categoría es obligatoria"),
    ingredients: z.array(IngredientItem).min(1, "Debe agregar al menos un ingrediente"),
});

export type CreateProductType = z.infer<typeof CreateProduct>;

export type ProductStatus = "HABILITADO" | "DESHABILITADO";