import { ApiError } from "@/services/api";
import { clsx, type ClassValue } from "clsx"
import toast from "react-hot-toast";
import { twMerge } from "tailwind-merge"
import { z, ZodType } from "zod";

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs))
}

export async function apiRequest<TResponse>(
  request: Promise<{ data: unknown }>,
  schema?: ZodType<TResponse>
): Promise<TResponse | undefined> {
  try {
    const { data } = await request;
    if (schema) return schema.parse(data);
    return data as TResponse;
  } catch (err) {
    if (err instanceof ApiError) {
      // already handled via toast in interceptor
      console.warn("Handled ApiError:", err.status, err.message);
    } else if (err instanceof z.ZodError) {
      console.error("Schema validation failed:", err.message);
      toast.error("Error al procesar la respuesta del servidor.");
    } else {
      console.error("Unexpected error:", err);
      toast.error("Error desconocido.");
    }
    return undefined; // 👈 So UI code stays simple
  }
}