import {useEffect, useState} from "react";
import SvgLogo from "@/components/ui/svg-logo";
import {ShoppingBasket, Menu, X, ListOrdered} from "lucide-react";
import { useCartStore } from "@/store/cart";
import { userService } from "@/services/user";
import { useSessionStore } from "@/store/session";
import { useNavigate } from "react-router";
import defaultAvatar from "@/assets/images/avatar.png";
import { AvatarDialog } from "@/components/molecules/avatar-dialog";// 👈 nuevo import

export default function Navbar() {
    const [menuOpen, setMenuOpen] = useState(false);
    const [avatarModalOpen, setAvatarModalOpen] = useState(false);
    const { openCart } = useCartStore();
    const navigate = useNavigate();
    const { session } = useSessionStore();
    const [avatarUrl, setAvatarUrl] = useState(defaultAvatar);


    //cache buster en ambos para que la imagen se cargue correctamente
    const handleAvatarUpdated = (newUrl: string) => {
        setAvatarUrl(`${newUrl}?t=${Date.now()}`);
    };

    useEffect(() => {
        if (session) {
            const url = userService.getAvatar(session.id);
            setAvatarUrl(`${url}?t=${Date.now()}`);
        }
    }, [session]);



    return (
        <header className="sticky top-0 z-10 border-b border-primary/20 bg-background-light/80 backdrop-blur-sm dark:bg-background-dark/80">
            <nav className="flex items-center justify-between px-4 py-3 md:px-10">
                <div className="flex items-center gap-3 cursor-pointer"
                     onClick={() => navigate("/")}>
                    <SvgLogo />
                    <h1 className="text-xl font-bold text-background-dark dark:text-background-light">
                        Comedor Fiuba
                    </h1>
                </div>

                <div className="hidden sm:flex items-center gap-3">

                    <button
                        className="cursor-pointer flex h-10 w-10 items-center justify-center rounded-lg bg-primary text-white"
                        onClick={() => navigate("/my-orders")}
                    >
                        <ListOrdered />
                    </button>


                    <div className="relative">
                        <button
                            onClick={() => setMenuOpen((prev) => !prev)}
                            className="w-10 h-10 rounded-full overflow-hidden border-2 border-primary shadow-md focus:outline-none cursor-pointer hover:ring-2 hover:ring-primary/40 transition-all"
                        >
                            <img
                                src={avatarUrl}
                                alt="Avatar del usuario"
                                className="w-full h-full object-cover"
                                onError={(e) => (e.currentTarget.src = defaultAvatar)}
                            />
                        </button>

                        {menuOpen && (
                            <div className="absolute top-full right-0 mt-2 w-44 rounded-xl bg-background-light dark:bg-background-dark border border-primary/10 shadow-lg z-50">
                                <button
                                    onClick={() => {
                                        setMenuOpen(false);
                                        setAvatarModalOpen(true); // 👈 abre el popup
                                    }}
                                    className="w-full text-left px-4 py-2 text-sm hover:bg-primary/10 dark:hover:bg-primary/20 rounded-t-xl transition-colors cursor-pointer"
                                >
                                    Editar avatar
                                </button>

                                <button
                                    className="w-full text-left px-4 py-2 text-sm hover:bg-primary/10 dark:hover:bg-primary/20 transition-colors cursor-pointer"
                                    onClick={() => navigate("/orders/history")}
                                >
                                    Mi Historial
                                </button>

                                <button
                                    onClick={async () => {
                                        try {
                                            await userService.logout();
                                            useSessionStore.getState().reset();
                                            navigate("/login");
                                        } catch (error) {
                                            console.error("Error during logout:", error);
                                        }
                                    }}
                                    className="w-full text-left px-4 py-2 text-sm text-red-600 hover:bg-red-50 dark:hover:bg-red-900/30 rounded-b-xl transition-colors cursor-pointer"
                                >
                                    Cerrar sesión
                                </button>
                            </div>
                        )}
                    </div>

                    <button
                        className="cursor-pointer flex h-10 w-10 items-center justify-center rounded-lg bg-primary text-white"
                        onClick={openCart}
                    >
                        <ShoppingBasket />
                    </button>
                </div>

                <button
                    className="sm:hidden flex h-10 w-10 items-center justify-center rounded-lg bg-primary text-white"
                    onClick={() => setMenuOpen((prev) => !prev)}
                    aria-label="Abrir menú móvil"
                >
                    {menuOpen ? <X /> : <Menu />}
                </button>
            </nav>

            <AvatarDialog
                open={avatarModalOpen}
                onOpenChange={setAvatarModalOpen}
                onAvatarUpdated={handleAvatarUpdated}
            />
        </header>
    );
}
