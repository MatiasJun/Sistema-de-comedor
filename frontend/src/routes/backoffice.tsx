import BackofficeLayout from "@/components/layout/backoffice-layout";
import Orders from "@/components/pages/backoffice/orders";
import { BrowserRouter as Router, Route, Routes } from "react-router";


export function BackOfficeRouter() {
  return (
    <Router>
      <Routes>
        <Route
          path="/"
          element={
            <BackofficeLayout>
              <Orders />
            </BackofficeLayout>
          }
        />
      </Routes>
    </Router>
  );
}
