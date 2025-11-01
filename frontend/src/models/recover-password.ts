import { z } from "zod";

export const RecoverPasswordSchema = z.object({
    email: z.string().email("Debe ser un email válido"),
});

export type RecoverPasswordType = z.infer<typeof RecoverPasswordSchema>;
