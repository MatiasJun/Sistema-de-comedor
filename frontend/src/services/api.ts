// src/services/api.ts
import axios, { AxiosError, AxiosInstance } from "axios";
import { toast } from "react-hot-toast";
import { BASE_API_URL } from "@/config/app-query-client";
import { useSessionStore } from "@/store/session";
import { useNavigate } from "react-router";
const SESSION_EXPIRED = "Sesión expirada, iniciá sesión nuevamente.";
const SERVER_ERROR = "Error del servidor. Intentá más tarde.";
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

// Base axios config for all instances
const baseConfig = {
  baseURL: BASE_API_URL,
  headers: { "Content-Type": "application/json" },
  timeout: 10_000,
};

// API instance for authentication endpoints (no token refresh)
const authApi: AxiosInstance = axios.create(baseConfig);

// Handle errors for auth endpoints
authApi.interceptors.response.use(
  (res) => res,
  (error: AxiosError<{ error?: string }>) => {
    console.log("Auth API error:", error);
    const status = error.response?.status ?? 500;
    const message = error.response?.data?.error || SERVER_ERROR;

    if (status >= 500) toast.error(SERVER_ERROR);
    else if (status != 401) toast.error(message);

    return Promise.reject(new ApiError(status, message, error.response?.data));
  }
);

// Main API instance with full interceptors for protected endpoints
const api: AxiosInstance = axios.create(baseConfig);

// Add auth token to requests
api.interceptors.request.use((config) => {
  const session = useSessionStore.getState().session;
  if (session) config.headers.Authorization = `Bearer ${session.accessToken}`;
  return config;
});

// Handle unauthorized errors and token refresh
api.interceptors.response.use(
  (res) => res,
  async (error: AxiosError<{ error?: string }>) => {
    const status = error.response?.status ?? 500;
    const message = error.response?.data?.error || SERVER_ERROR;

    // Handle 401 errors with token refresh
    if (status === 401) {
      try {
        const session = useSessionStore.getState().session;
        const originalRequest = error.config;

        // If no session/token or already retried, expire session
        if (!session?.refreshToken || (originalRequest as any)?._retry) {
          return sessionExpired();
        }

        // Call PUT /sessions with refresh token using auth API
        const refreshResp = await authApi.put<{
          accessToken: string;
          refreshToken: string;
          name?: string;
          surname?: string;
          role?: string;
        }>("/sessions", { refreshToken: session.refreshToken });

        if (refreshResp.status === 200 && refreshResp.data) {
          const newSession = {
            accessToken: refreshResp.data.accessToken,
            refreshToken: refreshResp.data.refreshToken,
            name: refreshResp.data.name ?? session.name,
            surname: refreshResp.data.surname ?? session.surname,
            role: refreshResp.data.role ?? session.role,
          };

          // Update session and retry original request
          useSessionStore.getState().setSession(newSession as any);

          if (!originalRequest) {
            return Promise.reject(new ApiError(status, message, error.response?.data));
          }

          (originalRequest as any)._retry = true;
          originalRequest.headers = {
            ...(originalRequest.headers as Record<string, any>),
            Authorization: `Bearer ${newSession.accessToken}`,
          } as any;

          return api.request(originalRequest as any);
        }
      } catch (refreshError) {
        console.log("Refresh token attempt failed:", refreshError);
      }

      return sessionExpired();
    }

    // Handle other errors
    console.log("API error:", error);
    if (status >= 500) toast.error(SERVER_ERROR);
    else toast.error(message);

    return Promise.reject(new ApiError(status, message, error.response?.data));
  }
);

const sessionExpired = async () => {
  toast.error(SESSION_EXPIRED);
  useSessionStore.getState().reset();
  console.log("Session expired, redirecting to login...");

    // eslint-disable-next-line react-hooks/rules-of-hooks
  const navigate = useNavigate();
  await navigate("/login");
  throw new ApiError(401, SESSION_EXPIRED, undefined);
};

export { api, authApi, ApiError };
