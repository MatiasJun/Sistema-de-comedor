import {
    Dialog,
    DialogContent,
    DialogHeader,
    DialogTitle,
    DialogFooter,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { useState } from "react";
import { userService } from "@/services/user";
import { useSessionStore } from "@/store/session";
import toast from "react-hot-toast";
import defaultAvatar from "@/assets/images/avatar.png";
import {useUiStore} from "@/store/uiStore.ts";

interface AvatarDialogProps {
    open: boolean;
    onOpenChange: (open: boolean) => void;
    onAvatarUpdated: (newUrl: string) => void;
}

export function AvatarDialog({ open, onOpenChange, onAvatarUpdated }: AvatarDialogProps) {
    const { session } = useSessionStore();
    const [isLoading, setIsLoading] = useState(false);
    const [isDeleting, setIsDeleting] = useState(false);

    const { startLoading, stopLoading } = useUiStore();

    const handleUpload = async (event: React.ChangeEvent<HTMLInputElement>) => {
        startLoading();
        const file = event.target.files?.[0];
        if (!file || !session) return;

        // Validaciones antes de enviar
        if (!file.type.startsWith("image/")) {
            toast.error("Solo se permiten imágenes.");
            return;
        }

        if (file.size > 2 * 1024 * 1024) { // 2 MB
            toast.error("La imagen no puede superar los 2 MB.");
            return;
        }

        const formData = new FormData();
        formData.append("file", file);

        try {
            setIsLoading(true);
            const updated = await userService.updateAvatar(session.id, formData);
            if (updated) toast.success("Avatar actualizado correctamente ✅");

            // Agregar cache-buster para refrescar avatar
            onAvatarUpdated(`${userService.getAvatar(session.id)}?t=${Date.now()}`);
            onOpenChange(false);
        } catch (error) {
            toast.error("Error al actualizar el avatar");
            console.error(error);
        } finally {
            setIsLoading(false);
            stopLoading();
        }
    };

    const handleDelete = async () => {
        if (!session) return;

        try {
            startLoading();
            setIsDeleting(true);
            const deleted = await userService.deleteAvatar(session.id);
            if (deleted) toast.success("Avatar eliminado correctamente 🗑️");
            onAvatarUpdated(defaultAvatar);
            onOpenChange(false);
        } catch (error) {
            toast.error("Error al eliminar el avatar");
            console.error(error);
        } finally {
            setIsDeleting(false);
            stopLoading();
        }
    };

    return (
        <Dialog open={open} onOpenChange={onOpenChange}>
            <DialogContent className="sm:max-w-md bg-white dark:bg-background-dark rounded-lg shadow-lg p-6">
                <DialogHeader>
                    <DialogTitle className="text-lg font-semibold">Editar avatar</DialogTitle>
                </DialogHeader>

                <div className="space-y-4">
                    {/* Botón subir imagen */}
                    <label className="block">
                        <Button
                            asChild
                            className="w-full bg-primary text-white hover:bg-primary/90"
                            disabled={isLoading}
                        >
              <span>
                {isLoading ? "Subiendo..." : "Cambiar avatar"}
                  <input
                      type="file"
                      accept="image/*"
                      className="hidden"
                      onChange={handleUpload}
                  />
              </span>
                        </Button>
                    </label>

                    {/* Botón eliminar avatar */}
                    <Button
                        className="w-full bg-red-600 text-white hover:bg-red-700 dark:bg-red-500 dark:hover:bg-red-600 transition-colors"
                        onClick={handleDelete}
                        disabled={isDeleting}
                    >
                        {isDeleting ? "Eliminando..." : "Eliminar avatar"}
                    </Button>
                </div>

                <DialogFooter className="mt-4">
                    <Button
                        variant="outline"
                        onClick={() => onOpenChange(false)}
                        disabled={isDeleting}
                        className="cursor-pointer"
                    >
                        Cancelar
                    </Button>
                </DialogFooter>
            </DialogContent>
        </Dialog>
    );
}
