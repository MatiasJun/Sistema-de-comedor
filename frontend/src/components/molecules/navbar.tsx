import { useState } from "react";
import SvgLogo from "@/components/ui/svg-logo";
import { ShoppingBasket, LogOut, Menu, X } from "lucide-react";
import { useCartStore } from "@/store/cart";
import { userService } from "@/services/user";
import { useSessionStore } from "@/store/session";
import { useNavigate } from "react-router-dom";

export default function Navbar() {
  const [menuOpen, setMenuOpen] = useState(false);
  const {openCart} = useCartStore();
  const navigate = useNavigate();

  return (
    <header className="sticky top-0 z-10 border-b border-primary/20 bg-background-light/80 backdrop-blur-sm dark:bg-background-dark/80">
      <nav className="flex items-center justify-between px-4 py-3 md:px-10">
        <div className="flex items-center gap-3">
          <SvgLogo />
          <h1 className="text-xl font-bold text-background-dark dark:text-background-light">
            Comedor Fiuba
          </h1>
        </div>

        <div className="hidden sm:flex items-center gap-3">
          <button onClick={async () => {
            try {
              await userService.logout();
              useSessionStore.getState().reset();
              navigate('/login');
            } catch (error) {
              console.error('Error during logout:', error);
            }
          }} className="min-w-[84px] cursor-pointer items-center justify-center overflow-hidden rounded-lg bg-primary/10 px-4 py-2 text-sm font-bold text-primary transition-colors hover:bg-primary/20 dark:bg-primary/20 dark:hover:bg-primary/30">
            Cerrar Sesión
          </button>
          <button className="cursor-pointer flex h-10 w-10 items-center justify-center rounded-lg bg-primary text-white" onClick={openCart}>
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

      <div
        className={`sm:hidden overflow-hidden transition-all duration-300 ${menuOpen ? "max-h-32 opacity-100" : "max-h-0 opacity-0"
          }`}
      >
        <div className="flex flex-col items-center gap-3 pb-3">
          <button className="cursor-pointer flex w-4/5 items-center justify-center rounded-lg bg-primary/10 px-4 py-2 text-sm font-bold text-primary transition-colors hover:bg-primary/20 dark:bg-primary/20 dark:hover:bg-primary/30">
            <LogOut className="mr-2 h-4 w-4" />
            Cerrar Sesión
          </button>
          <button className="cursor-pointer flex h-10 w-10 items-center justify-center rounded-lg bg-primary text-white" onClick={openCart}>
            <ShoppingBasket />
          </button>
        </div>
      </div>
    </header>
  );
}
