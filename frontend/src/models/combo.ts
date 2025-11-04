import * as z from "zod";
import { requiredString } from "./common";
export interface Combo {
    id: number,
    available: boolean,
    description: string,
    name: string,
    price: number
    stock: number;
}

export type GetComboResponseType = Combo[]

export type EditCombo = {
    price: number;
}

const price = z
  .any()
  .refine(v => v !== undefined && v !== null && v !== "", { message: "El precio es obligatorio" })
  .refine(v => {
    const n = Number(v);
    return Number.isFinite(n);
  }, { message: "El precio debe ser un número" })
  .transform(v => Number(v));

const ProductItem = z.object({
  productId: z.number(),
  quantity: z.number().min(1, "La cantidad debe ser al menos 1"),
});

export const CreateCombo = z.object({
    name: requiredString("El nombre es obligatorio"),
    price,
    description: requiredString("La descripción es obligatoria"),
    category: requiredString("La categoría es obligatoria"),
    products: z.array(ProductItem).min(1, "Debe agregar al menos un producto"),
});

export type CreateComboType = z.infer<typeof CreateCombo>;