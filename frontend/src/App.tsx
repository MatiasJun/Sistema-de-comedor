import { QueryClientProvider } from "@tanstack/react-query";
import { Toaster } from 'react-hot-toast'
import { appQueryClient } from "@/config/app-query-client";
import { PublicRouter } from "./routes/public";
import { StudentRouter } from "./routes/student";
import { useSessionStore } from "./store/session";

export function App() {
  const session = useSessionStore((store) => store.session);
  return (
    <QueryClientProvider client={appQueryClient}>
      <Toaster />
      {session ? <StudentRouter /> : <PublicRouter/>}
    </QueryClientProvider>
  );
}
