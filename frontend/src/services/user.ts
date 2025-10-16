import { apiRequest } from "@/lib/utils";
import { api } from "./api";
import { StudentRegisterType } from "@/models/register";
import { UserLoginResponseType, UserLoginType } from "@/models/login";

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