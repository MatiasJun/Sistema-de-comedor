import * as z from "zod";
import { address, gender, mail, password, role, surname } from "./user";
import { name } from "./common";

const age = z
  .any()
  .refine(v => v !== undefined && v !== null && v !== "", { message: "La edad es obligatoria" })
  .refine(v => {
    const n = Number(v);
    return Number.isFinite(n);
  }, { message: "La edad debe ser un número" })
  .transform(v => Number(v));

export const StudentRegister = z.object({
  mail,
  password,
  name,
  surname,
  address,
  age: age,
  gender,
  role
});
export type StudentRegisterType = z.infer<typeof StudentRegister>;

