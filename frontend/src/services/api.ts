// src/services/api.ts
import axios, { AxiosError, AxiosInstance } from "axios";
import { toast } from "react-hot-toast";
import { BASE_API_URL } from "@/config/app-query-client";
import { UserLoginResponseType } from "@/models/login";
/**
 * A standardized API error type for internal tracking/logging.
 * Not exposed to components by default.
 */
class ApiError<T = unknown> extends Error {
  readonly status: number;
  readonly details?: T;
  constructor(status: number, message: string, details?: T) {
    super(message);
    this.status = status;
    this.details = details;
  }
}

const api: AxiosInstance = axios.create({
  baseURL: BASE_API_URL,
  headers: { "Content-Type": "application/json" },
  timeout: 10_000,
});

api.interceptors.request.use((config) => {
  const session = localStorage.getItem("session-store") as UserLoginResponseType | null;
  if (session) config.headers.Authorization = `Bearer ${session.accessToken}`;
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (error: AxiosError<{ message?: string }>) => {
    console.log(error);
    
    const status = error.response?.status ?? 500;
    const message =
      error.response?.data?.message ||
      "Error del servidor. Intentá más tarde.";

    if (status >= 500) toast.error("Error del servidor. Intentá más tarde.");
    else if (status === 401) toast.error("Sesión expirada, iniciá sesión nuevamente.");
    else toast.error(message);

    return Promise.reject(new ApiError(status, message, error.response?.data));
  }
);


export { api, ApiError };
