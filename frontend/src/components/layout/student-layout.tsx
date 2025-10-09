import { Outlet } from "react-router";
import Navbar from "../molecules/navbar";

export default function StudentLayout() {
  return (
    <>
        <Navbar />
        <main className="w-full min-h-dvh">
            <Outlet />
        </main>
    </>
  )
}
