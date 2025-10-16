import StudentLayout from "@/components/layout/student-layout";
import { PageWrapper } from "@/components/molecules/page-wrapper";
import { lazy } from "react";
import { BrowserRouter as Router, Route, Routes } from "react-router";
const Menu = lazy(() => import("@/components/pages/student/menu/menu"));

export function StudentRouter() {
  return (
    <Router>
        <Routes>
          <Route path="/" element={<StudentLayout />}>
            <Route path="/" element={<PageWrapper Component={Menu} title="Menú"/>}/>
          </Route>
        </Routes>
    </Router>
  );
}
