import { ListOrdered, LogOut, Box, Users } from "lucide-react";
import { userService } from "@/services/user";
import { NavLink, useNavigate } from "react-router";
import { useSessionStore } from "@/store/session";
import type { ReactNode } from "react";

export default function Sidebar() {
    const navigate = useNavigate();
    // shared class logic to avoid duplication
    const navClass = (isActive: boolean) =>
        `flex cursor-pointer items-center gap-3 px-4 py-2 rounded-lg ${isActive
            ? "bg-primary/20 text-primary font-medium"
            : "text-slate-700 dark:text-slate-300 hover:bg-primary/10"
        }`;

    function NavItem({ to, children, icon }: { to: string; children: ReactNode; icon?: ReactNode }) {
        return (
            <li>
                <NavLink to={to} className={({ isActive }) => navClass(isActive)}>
                    {icon}
                    {children}
                </NavLink>
            </li>
        );
    }
    const role = useSessionStore((s) => s.session?.role);

    return (
        <aside className="w-64 bg-background-light dark:bg-background-dark border-r border-slate-200 dark:border-slate-800 flex flex-col">
            <div className="p-6">
                <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
                    Comedor Fiuba
                </h1>
            </div>

            <nav className="flex-grow px-4">
                <ul className="space-y-1">
                    <NavItem to="/" icon={<ListOrdered className="h-5 w-5" />}>
                        Pedidos
                    </NavItem>
                    <NavItem to="/stock" icon={<Box className="h-5 w-5" />}>
                        Stock
                    </NavItem>
                    {role === "ADMIN" && (
                        <NavItem to="/staff" icon={<Users className="h-5 w-5" />}>
                            Personal
                        </NavItem>
                    )}
                </ul>
            </nav>

            <div className="p-4 border-t border-slate-200 dark:border-slate-800">
                <button
                    onClick={async () => {
                        try {
                            await userService.logout();
                            useSessionStore.getState().reset();
                            navigate('/login');
                        } catch (error) {
                            console.error('Error during logout:', error);
                        }
                    }}
                    className="flex cursor-pointer items-center gap-3 px-4 py-2 rounded-lg hover:bg-primary/10 dark:hover:bg-primary/20 text-slate-700 dark:text-slate-300 font-medium w-full text-left"
                >
                    <LogOut className="h-5 w-5" />
                    Cerrar sesión
                </button>
            </div>
        </aside>
    );
}
