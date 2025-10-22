import BackofficeLayout from "@/components/layout/backoffice-layout";
import Orders from "@/components/pages/backoffice/orders";
import Stock from "@/components/pages/backoffice/stock";
import { BrowserRouter as Router, Route, Routes } from "react-router";


export function BackOfficeRouter() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<BackofficeLayout />}>
          <Route path="/" element={<Orders />} />
          <Route path="/stock" element={<Stock />} />
        </Route>
      </Routes>
    </Router>
  );
}
