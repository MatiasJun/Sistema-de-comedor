import BackofficeLayout from "@/components/layout/backoffice-layout";
import { PageWrapper } from "@/components/molecules/page-wrapper";
import Orders from "@/components/pages/backoffice/orders";
import Stock from "@/components/pages/backoffice/stock";
import { BrowserRouter as Router, Route, Routes } from "react-router";


export function BackOfficeRouter() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<BackofficeLayout />}>
          <Route path="/" element={<PageWrapper Component={Orders} title="Órdenes" />} />
          <Route path="/stock" element={<PageWrapper Component={Stock} title="Stock" />} />
        </Route>
      </Routes>
    </Router>
  );
}
