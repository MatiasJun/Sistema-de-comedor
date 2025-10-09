import { Outlet } from "react-router";
import Navbar from "../molecules/navbar";

export default function StudentLayout() {
  return (
    <>
        <Navbar />
        <main className="w-full px-4 py-8 md:px-10 lg:px-20 flex-1">
            <Outlet />
        </main>
    </>
  )
}
