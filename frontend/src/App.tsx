import { QueryClientProvider } from "@tanstack/react-query";
import { Toaster } from 'react-hot-toast'
import { appQueryClient } from "@/config/app-query-client";
import { PublicRouter } from "./routes/public";

export function App() {
  return (
    <QueryClientProvider client={appQueryClient}>
      <Toaster />
      <PublicRouter />
    </QueryClientProvider>
  );
}
