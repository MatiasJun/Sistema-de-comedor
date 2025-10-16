import * as z from "zod";

export const requiredString = (msg: string) => z.string().min(1, msg);
export const name = requiredString("El nombre es obligatorio");