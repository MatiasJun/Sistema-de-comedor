import * as z from "zod";

const requiredString = (msg: string) => z.string().min(1, msg);

const mail = z.email("El email debe ser válido").min(1, "El email es obligatorio");

const password = requiredString("La contraseña es obligatoria")
  .min(8, "La contraseña debe tener al menos 8 caracteres");

const gender = z.enum(["MALE", "FEMALE", "OTHER"], { error: "El género es obligatorio" });
export type UserGenderType = z.infer<typeof gender>;

const age = z
  .any()
  .refine(v => v !== undefined && v !== null && v !== "", { message: "La edad es obligatoria" })
  .refine(v => {
    const n = Number(v);
    return Number.isFinite(n);
  }, { message: "La edad debe ser un número" })
  .transform(v => Number(v));

const role = z.enum(["ADMIN", "STUDENT", "STAFF", "CASHER"]);

export const StudentRegister = z.object({
  mail,
  password,
  name: requiredString("El nombre es obligatorio"),
  surname: requiredString("El apellido es obligatorio"),
  address: requiredString("La dirección es obligatoria").max(100, "La dirección no puede exceder los 100 caracteres."),
  age: age,
  gender,
  role
});
export type StudentRegisterType = z.infer<typeof StudentRegister>;

export const UserLogin = z.object({
  mail: mail,
  password: password,
});
export type UserLoginType = z.infer<typeof UserLogin>;

export const UserLoginResponse = z.object({
  accessToken: z.string(),
  refreshToken: z.string()

});

export type UserLoginResponseType = z.infer<typeof UserLoginResponse>;

