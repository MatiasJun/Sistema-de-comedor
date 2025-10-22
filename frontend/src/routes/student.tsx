import StudentLayout from "@/components/layout/student-layout";
import { PageWrapper } from "@/components/molecules/page-wrapper";
import { lazy } from "react";
import { BrowserRouter as Router, Route, Routes } from "react-router";
const Menu = lazy(() => import("@/components/pages/student/menu"));
const Checkout = lazy(() => import("@/components/pages/student/checkout"));
const Status = lazy(() => import("@/components/pages/student/status"));

export function StudentRouter() {
  return (
    <Router>
        <Routes>
          <Route path="/" element={<StudentLayout />}>
            <Route path="/" element={<PageWrapper Component={Menu} title="Menú"/>} />
          </Route>
          <Route path="/checkout" element={<PageWrapper Component={Checkout} title="Resumen" />} />
          <Route path="/status" element={<PageWrapper Component={Status} title="Estado del pedido" />} />
        </Routes>
    </Router>
  );
}
