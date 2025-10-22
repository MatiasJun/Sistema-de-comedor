
import { Outlet } from "react-router";
import BackofficeSidebar from "../molecules/backoffice-sidebar";


export default function BackofficeLayout() {
    return (
        <div className="flex min-h-screen bg-background-light dark:bg-background-dark font-display text-slate-800 dark:text-slate-200">
            <BackofficeSidebar />
            <main className="flex-1"><Outlet /></main>
        </div>
    );
}
