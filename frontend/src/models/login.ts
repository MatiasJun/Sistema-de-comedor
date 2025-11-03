import * as z from "zod";
import { mail, name, password, role, surname } from "./user";

export const UserLogin = z.object({
  mail,
  password,
});
export type UserLoginType = z.infer<typeof UserLogin>;

export const UserLoginResponse = z.object({
  id: z.number(),
  accessToken: z.string(),
  refreshToken: z.string(),
  name,
  surname,
  role
});

export type UserLoginResponseType = z.infer<typeof UserLoginResponse>;
