import { apiRequest } from "@/lib/utils";
import { api } from "./api";
import {
  UserLoginResponseType,
  UserLoginType,
} from "@/models/login";
import { StudentRegisterType } from "@/models/register";

export const userService = {
  studentRegister: (user: StudentRegisterType) =>
    apiRequest<null>(
      api.post("/users", user),
    ),

  userLogin: (loginData: UserLoginType) => 
    apiRequest<UserLoginResponseType>(
      api.post("/users/login", loginData)
    )
};