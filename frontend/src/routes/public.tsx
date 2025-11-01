import { PageWrapper } from "@/components/molecules/page-wrapper";
import { lazy } from "react";
import { BrowserRouter as Router, Route, Routes, Navigate } from "react-router";
const Login = lazy(() => import("@/components/pages/login"));
const Register = lazy(() => import("@/components/pages/register"));
const ResetPassword = lazy(() => import("@/components/pages/reset-password"));

export function PublicRouter() {
  return (
    <Router>
        <Routes>
          <Route path="/" element={<Navigate to="/login" replace />} />
          <Route path="/login" element={<PageWrapper Component={Login} title="Login" />} />
          <Route path="/register" element={<PageWrapper Component={Register} title="Registro" />} />
          <Route path="/reset-password" element={<PageWrapper Component={ResetPassword} title="Restablecer contraseña" />} />
        </Routes>
    </Router>
  );
}
