// src/services/api.ts
import axios, { AxiosError, AxiosInstance } from "axios";
import { toast } from "react-hot-toast";
import { BASE_API_URL } from "@/config/app-query-client";
import { useSessionStore } from "@/store/session";
import { useNavigate } from "react-router-dom";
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

const api: AxiosInstance = axios.create({
  baseURL: BASE_API_URL,
  headers: { "Content-Type": "application/json" },
  timeout: 10_000,
});

api.interceptors.request.use((config) => {
  const session = useSessionStore.getState().session;
  if (session) config.headers.Authorization = `Bearer ${session.accessToken}`;
  return config;
});

api.interceptors.response.use(
  (res) => res,
  async (error: AxiosError<{ message?: string }>) => {
    console.log(error);

    const status = error.response?.status ?? 500;
    const message =
      error.response?.data?.message ||
      SERVER_ERROR;

    // If unauthorized, attempt to refresh session using refresh token.
    if (status === 401) {
      try {
        const session = useSessionStore.getState().session;
        const originalRequest = error.config;

        // If there's no session or no refresh token, fallback to default behavior.
        if (!session?.refreshToken) {
          return sessionExpired();
        }

        // Prevent retry loops: only retry once per request.
        if ((originalRequest as any)?._retry) {
          // Already retried once, give up.
          return sessionExpired();
        }

        // Create a fresh axios instance without our interceptors to avoid loops.
        const plainAxios = axios.create({ baseURL: BASE_API_URL, timeout: 10_000 });

        // Call PUT /sessions with the refresh token.
        const refreshResp = await plainAxios.put<{ accessToken: string; refreshToken: string; name?: string; surname?: string; role?: string }>(
          "/sessions",
          { refreshToken: session.refreshToken }
        );

        // If the refresh response is OK, update session store and retry original request.
        if (refreshResp.status === 200 && refreshResp.data) {
          const newSession = {
            accessToken: refreshResp.data.accessToken,
            refreshToken: refreshResp.data.refreshToken,
            name: refreshResp.data.name ?? session.name,
            surname: refreshResp.data.surname ?? session.surname,
            role: refreshResp.data.role ?? session.role,
          };

          // Update stored session
          useSessionStore.getState().setSession(newSession as any);

          // Ensure original request exists
          if (!originalRequest) {
            return Promise.reject(new ApiError(status, message, error.response?.data));
          }

          // Mark request as retried
          (originalRequest as any)._retry = true;

          // Set new Authorization header and retry original request (cast headers safely)
          originalRequest.headers = {
            ...(originalRequest.headers as Record<string, any>),
            Authorization: `Bearer ${newSession.accessToken}`,
          } as any;

          return api.request(originalRequest as any);
        }
      } catch (refreshError) {
        // If refresh returned 401 or failed, let the original flow continue
        console.log("Refresh token attempt failed:", refreshError);
        // Fallthrough to show toast and reject below
      }

      // If we reach here, treat as expired session
      return sessionExpired();
    }

    if (status >= 500) toast.error(SERVER_ERROR);
    else toast.error(message);

    return Promise.reject(new ApiError(status, message, error.response?.data));
  }
);

const sessionExpired = async () => {
  toast.error(SESSION_EXPIRED);
  useSessionStore.getState().reset();
  console.log("Session expired, redirecting to login...");

  const navigate = useNavigate();
  await navigate("/login");
  throw new ApiError(401, SESSION_EXPIRED, undefined);
};

export { api, ApiError };
