import { Plus } from "lucide-react";
import { useEffect, useState } from "react";
import { userService } from "@/services/user";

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

    const loadStaff = async () => {
        setLoading(true);
        setError(null);
        try {
            const data = await userService.getStaff();
            if (data) {
                const mapped = data.map((u) => ({
                    id: String(u.id),
                    name: `${u.name} ${u.surname}`,
                    email: u.email,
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
                <button className="cursor-pointer bg-primary text-white font-semibold py-2 px-4 rounded-lg hover:bg-primary/90 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary/50 dark:focus:ring-offset-background-dark transition flex items-center gap-2">
                    <Plus className="h-5 w-5" />
                    <span>Agregar Personal</span>
                </button>
            </header>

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