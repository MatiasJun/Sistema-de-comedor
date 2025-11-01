import * as z from "zod";
import { requiredString } from "./common";

export const gender = z.enum(["MALE", "FEMALE", "OTHER"], { error: "El género es obligatorio" });
export type UserGenderType = z.infer<typeof gender>;

export const role = z.enum(["ADMIN", "STUDENT", "STAFF_ACTIVE", "STAFF_INACTIVE"]);
export type UserRoleype = z.infer<typeof role>;

export const mail = z.email("El email debe ser válido").min(1, "El email es obligatorio");

export const password = requiredString("La contraseña es obligatoria")
  .min(8, "La contraseña debe tener al menos 8 caracteres");

export const name = requiredString("El nombre es obligatorio");
export const surname = requiredString("El apellido es obligatorio");
export const address = requiredString("La dirección es obligatoria").max(100, "La dirección no puede exceder los 100 caracteres.");