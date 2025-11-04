import { useEffect, useState } from "react";
import { menuService } from "@/services/product";
import { comboService } from "@/services/combo";

const TABS = [
    { label: "Productos", type: "PRODUCT" },
    { label: "Combos", type: "COMBO" },
];

export default function ManagerMenu() {
    const [activeTab, setActiveTab] = useState(0);
    const [products, setProducts] = useState<any[]>([]);
    const [combos, setCombos] = useState<any[]>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        (async () => {
            setLoading(true);
            setError(null);
            try {
                if (TABS[activeTab].type === "PRODUCT") {
                    const data = await menuService.getMenuProducts();
                    setProducts(data ?? []);
                } else {
                    const data = await comboService.getCombos();
                    setCombos(data ?? []);
                }
            } catch (err: unknown) {
                if (err instanceof Error) setError(err.message);
                else setError("Error desconocido");
            } finally {
                setLoading(false);
            }
        })();
    }, [activeTab]);

    const handleToggle = async (id: number, enabled: boolean) => {
        try {
            setLoading(true);
            if (TABS[activeTab].type === "PRODUCT") {
                await menuService.toggleProduct(id, enabled ?  "HABILITADO" : "DESHABILITADO");
                setProducts((prev) =>
                    prev.map((p) => (p.id === id ? { ...p, available: enabled } : p))
                );
            } else {
                await comboService.toggleCombo(id, enabled);
                setCombos((prev) =>
                    prev.map((c) => (c.id === id ? { ...c, available: enabled } : c))
                );
            }
        } catch (err) {
            console.error("Error al cambiar estado:", err);
            setError("No se pudo actualizar el estado");
        } finally {
            setLoading(false);
        }
    };

    return (
        <main className="flex-1 p-8">
            <header className="mb-8">
                <h2 className="text-4xl font-bold text-slate-900 dark:text-white">
                    Gestión del Menú
                </h2>
            </header>

            {/* Tabs */}
            <div className="border-b border-slate-200 dark:border-slate-800">
                <nav aria-label="Tabs" className="flex gap-8">
                    {TABS.map((tab, idx) => (
                        <button
                            key={tab.type}
                            onClick={() => setActiveTab(idx)}
                            className={`pb-4 px-1 border-b-2 font-semibold ${
                                activeTab === idx
                                    ? "border-primary text-primary"
                                    : "border-transparent text-slate-500 dark:text-slate-400 hover:text-primary hover:border-primary/50"
                            }`}
                        >
                            {tab.label}
                        </button>
                    ))}
                </nav>
            </div>

            {/* Listado */}
            <div className="mt-6 space-y-4">
                {loading && (
                    <div className="text-center text-slate-500">Cargando...</div>
                )}
                {error && <div className="text-center text-red-500">{error}</div>}

                {!loading &&
                    !error &&
                    (activeTab === 0 ? products : combos).length === 0 && (
                        <div className="text-center text-slate-500">
                            No hay elementos disponibles
                        </div>
                    )}

                {activeTab === 0 &&
                    products.map((p) => (
                        <div
                            key={p.id}
                            className="bg-white dark:bg-slate-900/50 rounded-lg shadow-sm"
                        >
                            <div className="py-2 px-3 border-b border-slate-200 dark:border-slate-800 flex justify-between items-center">
                                <h3 className="text-lg font-semibold text-slate-900 dark:text-white">
                                    {p.name}
                                </h3>
                                <p className="font-medium text-slate-800 dark:text-slate-200">
                                    ${p.price.toFixed(2)}
                                </p>
                            </div>

                            <div className="py-2 px-3 bg-slate-50 dark:bg-slate-900/70 rounded-b-lg flex justify-end">
                                <button
                                    onClick={() => handleToggle(p.id, !p.available)}
                                    className="bg-primary text-white font-semibold py-1 px-3 rounded-md hover:bg-primary/90 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary/50 dark:focus:ring-offset-background-dark transition text-sm"
                                >
                                    {p.available ? "Deshabilitar" : "Habilitar"}
                                </button>
                            </div>
                        </div>
                    ))}

                {activeTab === 1 &&
                    combos.map((c) => (
                        <div
                            key={c.id}
                            className="bg-white dark:bg-slate-900/50 rounded-lg shadow-sm"
                        >
                            <div className="py-2 px-3 border-b border-slate-200 dark:border-slate-800 flex justify-between items-center">
                                <h3 className="text-lg font-semibold text-slate-900 dark:text-white">
                                    {c.name}
                                </h3>
                                <p className="font-medium text-slate-800 dark:text-slate-200">
                                    ${c.price.toFixed(2)}
                                </p>
                            </div>

                            <div className="py-2 px-3 bg-slate-50 dark:bg-slate-900/70 rounded-b-lg flex justify-end">
                                <button
                                    onClick={() => handleToggle(c.id, !c.available)}
                                    className="bg-primary text-white font-semibold py-1 px-3 rounded-md hover:bg-primary/90 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary/50 dark:focus:ring-offset-background-dark transition text-sm"
                                >
                                    {c.available ? "Deshabilitar" : "Habilitar"}
                                </button>
                            </div>
                        </div>
                    ))}
            </div>
        </main>
    );
}
