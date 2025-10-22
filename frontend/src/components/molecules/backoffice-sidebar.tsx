import { ListOrdered, LogOut, Box } from "lucide-react";
import { userService } from "@/services/user";
import { Link, useNavigate } from "react-router";
import { useSessionStore } from "@/store/session";

export default function Sidebar() {
    const navigate = useNavigate();
    return (
        <aside className="w-64 bg-background-light dark:bg-background-dark border-r border-slate-200 dark:border-slate-800 flex flex-col">
            <div className="p-6">
                <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
                    Comedor Fiuba
                </h1>
            </div>

            <nav className="flex-grow px-4">
                <ul className="space-y-1">
                    <li>
                        <Link
                            to="/"
                            className="flex cursor-pointer items-center gap-3 px-4 py-2 rounded-lg bg-primary/20 text-primary font-medium"
                        >
                            <ListOrdered className="h-5 w-5" />
                            Pedidos
                        </Link>
                    </li>
                    <li>
                         <Link
                            to="/stock"
                            className="flex cursor-pointer items-center gap-3 px-4 py-2 rounded-lg bg-primary/20 text-primary font-medium"
                        >
                            <Box className="h-5 w-5" />
                            Stock
                        </Link>
                    </li>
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
