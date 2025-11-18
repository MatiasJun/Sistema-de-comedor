import { Plus, X } from "lucide-react";
import { useEffect, useState } from "react";
import { userService } from "@/services/user";
import {useUiStore} from "@/store/uiStore.ts";

type StaffMember = {
    id: string;
    name: string;
    email: string;
    initials: string;
    hasAccess: boolean;
};

export function Staff() {
    const [staffMembers, setStaffMembers] = useState<StaffMember[]>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [isPanelOpen, setIsPanelOpen] = useState(false);
    const [formData, setFormData] = useState({
        name: "",
        surname: "",
        email: ""
    });
    const [formError, setFormError] = useState<string | null>(null);
    const { startLoading, stopLoading } = useUiStore();


    const loadStaff = async () => {
        setLoading(true);
        setError(null);
        try {
            const data = await userService.getStaff();
            if (data) {
                const mapped = data.map((u) => ({
                    id: String(u.id),
                    name: `${u.name} ${u.surname}`,
                    email: u.email, // backend returns `email` on GET
                    initials: `${(u.name || "").charAt(0)}${(u.surname || "").charAt(0)}`,
                    hasAccess: !!u.hasAccess,
                }));
                setStaffMembers(mapped);
            }
        } catch (err) {
            console.error(err);
            setError("Error al cargar el personal");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadStaff();
    }, []);

    const handleAccessToggle = async (staffId: string) => {
        const staff = staffMembers.find(s => s.id === staffId);
        if (!staff) return;

        const newAccess = !staff.hasAccess;

        try {
            await userService.updateStaffAccess(Number(staffId), newAccess);
            setStaffMembers(prev =>
                prev.map(s =>
                    s.id === staffId
                        ? { ...s, hasAccess: newAccess }
                        : s
                )
            );
        } catch (err) {
            console.error('Error updating access:', err);
            setError('Error al actualizar el acceso');
            // Revert optimistic update if needed by re-fetching
            loadStaff();
        }
    };
    return (
        <main className="flex-1 p-8">
            <header className="flex items-center justify-between mb-8">
                <h2 className="text-4xl font-bold text-slate-900 dark:text-white">
                    Personal
                </h2>
                <button
                    onClick={() => setIsPanelOpen(true)}
                    className="cursor-pointer bg-primary text-white font-semibold py-2 px-4 rounded-lg hover:bg-primary/90 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary/50 dark:focus:ring-offset-background-dark transition flex items-center gap-2"
                >
                    <Plus className="h-5 w-5" />
                    <span>Agregar Personal</span>
                </button>
            </header>

            {/* Sliding Panel */}
            <div
                className={`fixed inset-0 bg-black/30 z-40 transition-opacity ${isPanelOpen ? 'opacity-100' : 'opacity-0 pointer-events-none'
                    }`}
                onClick={() => setIsPanelOpen(false)}
            />
            <div
                className={`fixed top-0 right-0 h-full w-full max-w-md bg-white dark:bg-slate-900 shadow-2xl z-50 transform transition-transform duration-300 ease-in-out ${isPanelOpen ? 'translate-x-0' : 'translate-x-full'
                    }`}
            >
                <div className="flex h-full flex-col">
                    <header className="flex items-center justify-between p-6 border-b border-slate-200 dark:border-slate-800">
                        <h2 className="text-xl font-bold text-slate-900 dark:text-white">Agregar Personal</h2>
                        <button
                            onClick={() => setIsPanelOpen(false)}
                            className="cursor-pointer text-slate-400 hover:text-slate-600 dark:hover:text-slate-200 transition-colors"
                        >
                            <X className="h-6 w-6" />
                        </button>
                    </header>

                    <form onSubmit={async (e) => {
                        startLoading();
                        e.preventDefault();
                        setFormError(null);

                        try {
                            await userService.staffRegister(formData);
                            setIsPanelOpen(false);
                            loadStaff(); // Refresh the staff list
                            setFormData({ name: "", surname: "", email: "" }); // Reset form
                            stopLoading();
                        } catch (err: any) {
                            setFormError(err.message || "Error al crear la cuenta");
                            console.error(err);
                            stopLoading();
                        }
                    }} className="flex-1 p-6 space-y-6 overflow-y-auto">
                        {formError && (
                            <div className="p-3 rounded-lg bg-red-50 dark:bg-red-900/50 text-red-600 dark:text-red-200 text-sm">
                                {formError}
                            </div>
                        )}
                        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                            <div>
                                <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1" htmlFor="first-name">
                                    Nombre
                                </label>
                                <input
                                    className="w-full rounded-lg border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white focus:ring-2 focus:ring-primary/50 focus:border-primary dark:focus:border-primary text-sm px-3 py-2"
                                    id="first-name"
                                    placeholder="ej., Juan"
                                    type="text"
                                    value={formData.name}
                                    onChange={(e) => setFormData(prev => ({ ...prev, name: e.target.value }))}
                                    required
                                />
                            </div>
                            <div>
                                <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1" htmlFor="last-name">
                                    Apellido
                                </label>
                                <input
                                    className="w-full rounded-lg border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white focus:ring-2 focus:ring-primary/50 focus:border-primary dark:focus:border-primary text-sm px-3 py-2"
                                    id="last-name"
                                    placeholder="ej., Pérez"
                                    type="text"
                                    value={formData.surname}
                                    onChange={(e) => setFormData(prev => ({ ...prev, surname: e.target.value }))}
                                    required
                                />
                            </div>
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1" htmlFor="email">
                                Email
                            </label>
                            <input
                                className="w-full rounded-lg border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white focus:ring-2 focus:ring-primary/50 focus:border-primary dark:focus:border-primary text-sm px-3 py-2"
                                id="email"
                                placeholder="ej., juan.perez@example.com"
                                type="email"
                                value={formData.email}
                                onChange={(e) => setFormData(prev => ({ ...prev, email: e.target.value }))}
                                required
                            />
                        </div>

                        <div className="pt-4">
                            <button
                                type="submit"
                                className="cursor-pointer w-full flex items-center justify-center gap-2 rounded-lg h-11 px-4 bg-primary text-white text-sm font-bold tracking-wide shadow-sm hover:bg-primary/90 transition-colors"
                            >
                                <span className="truncate">Crear Cuenta</span>
                            </button>
                        </div>
                    </form>
                </div>
            </div>

            {/* Search and Table Section */}
            <div className="bg-white dark:bg-slate-900/50 rounded-lg shadow-sm">

                {loading && <div className="p-6 text-center text-slate-500">Cargando...</div>}
                {error && <div className="p-4 text-center text-red-500">{error}</div>}

                {/* Personnel Table */}
                <div className="overflow-x-auto">
                    <table className="w-full text-sm">
                        <thead>
                            <tr className="border-b border-slate-200 dark:border-slate-800">
                                <th className="px-6 py-4 text-left font-medium text-slate-500 dark:text-slate-400 uppercase tracking-wider">
                                    Usuario
                                </th>
                                <th className="px-6 py-4 text-left font-medium text-slate-500 dark:text-slate-400 uppercase tracking-wider">
                                    Acceso al Sistema
                                </th>
                            </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-200 dark:divide-slate-800">
                            {staffMembers.map(staff => (
                                <tr key={staff.id}>
                                    <td className="px-6 py-4 whitespace-nowrap">
                                        <div className="flex items-center gap-4">
                                            <div className="bg-primary/10 dark:bg-primary/20 rounded-full size-10 flex items-center justify-center font-bold text-primary">
                                                {staff.initials}
                                            </div>
                                            <div>
                                                <p className="font-medium text-slate-900 dark:text-white">
                                                    {staff.name}
                                                </p>
                                                <p className="text-slate-500 dark:text-slate-400">
                                                    {staff.email}
                                                </p>
                                            </div>
                                        </div>
                                    </td>
                                    <td className="px-6 py-4 whitespace-nowrap">
                                        <label className="relative inline-flex cursor-pointer items-center">
                                            <input
                                                type="checkbox"
                                                checked={staff.hasAccess}
                                                onChange={() => handleAccessToggle(staff.id)}
                                                className="sr-only peer"
                                            />
                                            <div className={`h-6 w-11 rounded-full transition-all ${staff.hasAccess ? 'bg-primary' : 'bg-slate-200 dark:bg-slate-700'} after:absolute after:top-0.5 after:left-0.5 after:h-5 after:w-5 after:rounded-full after:border after:border-slate-300 after:bg-white after:transition-all ${staff.hasAccess ? 'after:translate-x-full' : 'after:translate-x-0'}`}></div>
                                        </label>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            </div>
        </main>
    );
}