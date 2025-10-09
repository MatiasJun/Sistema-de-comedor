import { BrowserRouter as Router, Route, Routes } from "react-router";


export function BackOfficeRouter() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<div>Bienvenido al dashboard</div>} />
      </Routes>
    </Router>
  );
}
