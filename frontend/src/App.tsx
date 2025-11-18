import { QueryClientProvider } from "@tanstack/react-query";
import { Toaster } from 'react-hot-toast'
import { appQueryClient } from "@/config/app-query-client";
import { PublicRouter } from "./routes/public";
import { StudentRouter } from "./routes/student";
import { useSessionStore } from "./store/session";
import { BackOfficeRouter } from "./routes/backoffice";
import { GlobalLoader } from './components/molecules/global-loader';
export function App() {
  const session = useSessionStore((store) => store.session);

  let router = <PublicRouter />;

  if (session) {
    switch (session.role) {
      case "STUDENT":
        router = <StudentRouter />;
        break;
      default:
        router = <BackOfficeRouter />
    }
  }

  return (
    <QueryClientProvider client={appQueryClient}>
      <Toaster />
      {router}
        <GlobalLoader />
    </QueryClientProvider>
  );
}
