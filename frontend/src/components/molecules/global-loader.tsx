import { useUiStore } from '@/store/uiStore';
import { Loader2 } from 'lucide-react';

export function GlobalLoader() {
    const isLoading = useUiStore((state) => state.isGlobalLoading);

    if (!isLoading) {
        return null;
    }

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm">
            <div className="flex flex-col items-center p-6 bg-white dark:bg-gray-800 rounded-lg shadow-2xl">
                <Loader2 className="w-8 h-8 text-primary animate-spin" />
                <p className="mt-2 text-sm text-gray-700 dark:text-gray-300">Cargando...</p>
            </div>
        </div>
    );
}