import * as z from "zod";
import { mail, password, UserRoleype } from "./user";

export const UserLogin = z.object({
  mail,
  password,
});
export type UserLoginType = z.infer<typeof UserLogin>;

export interface UserLoginResponseType {
  accessToken: string;
  refreshToken: string;
  name: string;
  surname: string;
  role: UserRoleype
}
