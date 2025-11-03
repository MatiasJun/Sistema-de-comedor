import { apiRequest } from "@/lib/utils";
import { api, authApi } from "./api";
import { useSessionStore } from "@/store/session";
import {
  UserLoginResponseType,
  UserLoginType,
} from "@/models/login";
import { StudentRegisterType } from "@/models/register";
import { ResetPasswordRequestType } from "@/models/reset-password-request.ts";

export const userService = {
  studentRegister: (user: StudentRegisterType) =>
    apiRequest<null>(
      api.post("/users", user),
    ),

  // Accept `email` in the frontend, but send `mail` in the payload because the backend expects `mail`
  staffRegister: (data: { name: string; surname: string; email: string }) =>
    apiRequest<null>(
      api.post("/users", {
        name: data.name,
        surname: data.surname,
        mail: data.email,
        password: "default1234",
        address: "default",
        age: 18,
        gender: "OTHER",
        role: "STAFF_INACTIVE"
      }),
    ),

  userLogin: (loginData: UserLoginType) =>
    apiRequest<UserLoginResponseType>(
      authApi.post("/users/login", loginData)
    ),

  // Backend returns `email` for GET; registration expects `mail` in payload.
  getStaff: () =>
    apiRequest<{
      id: number;
      name: string;
      surname: string;
      email: string;
      hasAccess: boolean;
    }[]>(
      api.get("/users/staff")
    ),

  updateStaffAccess: (userId: number, hasAccess: boolean) =>
    apiRequest<void>(
      api.patch(`/users/${userId}/system-access`, { hasAccess })
    ),

  logout: () => {
    const session = useSessionStore.getState().session;
    return apiRequest<null>(
      api.post("/users/logout", { refreshToken: session?.refreshToken })
    );
  },

  requestPasswordReset: (resetRequestData: ResetPasswordRequestType) => {
    return apiRequest<null>(
      api.post("/users/password-reset/request", resetRequestData)
    );
  },

  resetPassword: async (token: string, newPassword: string) => {
    try {
      const response = await api.patch("/users/password-reset", {
        token,
        newPassword,
      });
      return response.data;
    } catch (err: any) {
      throw err.response?.data?.message || "Error al cambiar la contraseña";
    }
  },

    getAvatar: (userId: number) => {
        // Retorna la URL completa para el <img>
        return `${api.defaults.baseURL}/users/${userId}/avatar`;
    },

    updateAvatar: (userId: number, formData: FormData) =>
        apiRequest<void>(
            api.put(`/users/${userId}/avatar`, formData, {
                headers: { "Content-Type": "multipart/form-data" },
            })
        ),

    deleteAvatar: (userId: number) =>
        apiRequest<void>(api.delete(`/users/${userId}/avatar`)),


};