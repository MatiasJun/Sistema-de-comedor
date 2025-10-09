import { QueryClientProvider } from "@tanstack/react-query";
import { Toaster } from 'react-hot-toast'
import { appQueryClient } from "@/config/app-query-client";
// import { PublicRouter } from "./routes/public";
import { StudentRouter } from "./routes/student";

export function App() {
  return (
    <QueryClientProvider client={appQueryClient}>
      <Toaster />
      <StudentRouter />
    </QueryClientProvider>
  );
}
