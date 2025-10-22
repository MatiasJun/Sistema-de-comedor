import { ReactElement, useState } from "react";

import Products from "@/components/pages/student/menu/products/products";
import Combos from "@/components/pages/student/menu/combos/combos";
import Cart from "@/components/molecules/cart";

enum MenuDisplay {
  products,
  combos,
}

const MENU_DISPLAYS: Record<MenuDisplay, ReactElement> = {
  [MenuDisplay.combos]: <Combos />,
  [MenuDisplay.products]: <Products />,
};

export default function Menu() {
  const [menuDisplay, setMenuDisplay] = useState<MenuDisplay>(MenuDisplay.products);
  return (
    <section className="w-full p-4 lg:p-8">
      <h2 className="text-4xl font-extrabold text-background-dark dark:text-background-light mb-8">Menú</h2>
      <div className="mb-8 border-b border-primary/20">
        <div className="flex gap-6">
          <p
            className={`cursor-pointer border-b-2  pb-2 text-sm border-primay ${menuDisplay == MenuDisplay.products ? "cursor-pointer border-b-2 border-primary pb-2 text-sm font-bold text-primary" : "border-transparent font-medium text-background-dark/60 hover:text-primary dark:text-background-light/60 dark:hover:text-primary"}`}
            onClick={() => setMenuDisplay(MenuDisplay.products)}
          >
            Productos
          </p>
          <p
            className={`cursor-pointer border-b-2  pb-2 text-sm border-primay ${menuDisplay == MenuDisplay.combos ? "cursor-pointer border-b-2 border-primary pb-2 text-sm font-bold text-primary" : "border-transparent font-medium text-background-dark/60 hover:text-primary dark:text-background-light/60 dark:hover:text-primary"}`}
            onClick={() => setMenuDisplay(MenuDisplay.combos)}
          >
            Combos
          </p>
        </div>
      </div>
      <div className="flex justify-center md:justify-start gap-4 flex-wrap">{MENU_DISPLAYS[menuDisplay]}</div>
      <Cart />
    </section>
  );
}
