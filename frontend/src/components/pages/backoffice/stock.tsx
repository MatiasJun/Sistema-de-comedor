import Tabs from "@/components/atoms/tabs";
import { useTabs } from "@/hooks/use-tabs";
import Ingredients from "./ingredients/ingredients";
import Products from "./products/products";
import Combos from "./combos/combos";
import Offers from "./offers/offers";

const TABS = [
  {
    label: "Ingredientes",
    element: <Ingredients />
  },
  {
    label: "Productos",
    element: <Products />
  },
  {
    label: "Combos",
    element: <Combos />

  },
  {
    label: "Ofertas",
    element: <Offers />
  },
];

export default function Stock() {
  const tabState = useTabs();

  return (
    <section className="flex-1 p-8">
      <header className="mb-8">
        <h2 className="text-4xl font-bold text-slate-900 dark:text-white">Stock Manager</h2>
      </header>
      <Tabs tabs={TABS} {...tabState} />

      <section className="p-8 mt-8">
        {TABS[tabState.activeTab].element}
      </section>
    </section>
  );
}
