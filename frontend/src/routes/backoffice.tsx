import BackofficeLayout from "@/components/layout/backoffice-layout";
import { PageWrapper } from "@/components/molecules/page-wrapper";
import Orders from "@/components/pages/backoffice/orders";
import { Staff } from "@/components/pages/backoffice/staff";
import Stock from "@/components/pages/backoffice/stock";
import { BrowserRouter as Router, Route, Routes, Navigate } from "react-router";
import { useSessionStore } from "@/store/session";


export function BackOfficeRouter() {
  const session = useSessionStore((s) => s.session);
  const role = session?.role;

  return (
    <Router>
      <Routes>
        <Route path="/" element={<BackofficeLayout />}>
          <Route path="/" element={<PageWrapper Component={Orders} title="Órdenes" />} />
          <Route path="/stock" element={<PageWrapper Component={Stock} title="Stock" />} />
          <Route
            path="/staff"
            element={
              role === "ADMIN" ? (
                <PageWrapper Component={Staff} title="Personal" />
              ) : (
                <Navigate to="/" replace />
              )
            }
          />
        </Route>
      </Routes>
    </Router>
  );
}
