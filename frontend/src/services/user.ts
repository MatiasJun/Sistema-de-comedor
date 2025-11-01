import { apiRequest } from "@/lib/utils";
import { api } from "./api";
import { useSessionStore } from "@/store/session";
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
    ),

  logout: () => {
    const session = useSessionStore.getState().session;
    return apiRequest<null>(
      api.post("/users/logout", { refreshToken: session?.refreshToken })
    );
  },

  requestPasswordReset: (email: string) => {
      apiRequest<null>(
          api.post("/users/password-reset/request", {email})
      );
  },

};