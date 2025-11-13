import StudentLayout from "@/components/layout/student-layout";
import { PageWrapper } from "@/components/molecules/page-wrapper";
import { lazy } from "react";
import { BrowserRouter as Router, Route, Routes } from "react-router";

const Menu = lazy(() => import("@/components/pages/student/menu"));
const Checkout = lazy(() => import("@/components/pages/student/checkout"));
const Status = lazy(() => import("@/components/pages/student/status"));
const OrderDetails = lazy(() => import("@/components/pages/student/status"));
const MyOrders = lazy(() => import("@/components/pages/student/my-orders"));
const OrderHistory = lazy(() => import("@/components/pages/student/OrderHistory"));

export function StudentRouter() {
    return (
        <Router>
            <Routes>
                {/* Layout principal del estudiante */}
                <Route path="/" element={<StudentLayout />}>
                    <Route
                        index
                        element={<PageWrapper Component={Menu} title="Menú" />}
                    />
                    <Route
                        path="checkout"
                        element={<PageWrapper Component={Checkout} title="Resumen" />}
                    />
                    <Route
                        path="status"
                        element={<PageWrapper Component={Status} title="Estado del pedido" />}
                    />
                    {/* 🆕 Nueva ruta para el historial */}
                    <Route
                        path="orders/history"
                        element={<PageWrapper Component={OrderHistory} title="Historial de pedidos" />}
                    />
                    <Route
                        path="/my-orders"
                        element={<PageWrapper Component={MyOrders} title="Mis pedidos" />}
                    />
                    <Route
                        path="/status/:id"
                        element={<PageWrapper Component={OrderDetails} title="Estado del pedido" />}
                    />
                </Route>
            </Routes>
        </Router>
    );
}
