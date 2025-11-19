// src/components/organisms/RecoverPasswordDialog.tsx
import {
    Dialog,
    DialogContent,
    DialogHeader,
    DialogTitle,
    DialogFooter,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@radix-ui/react-label";
import { useForm } from "react-hook-form";
import toast from "react-hot-toast";
import {userService} from "@/services/user.ts";
import {ResetPasswordRequestType} from "@/models/reset-password-request.ts";
import {useUiStore} from "@/store/uiStore.ts";

interface RecoverPasswordDialogProps {
    open: boolean;
    onOpenChange: (open: boolean) => void;
}

export function RecoverPasswordDialog({ open, onOpenChange }: RecoverPasswordDialogProps) {
    const { register, handleSubmit, formState: { isSubmitting }, reset } = useForm<{ email: unknown }>();

    const { startLoading, stopLoading } = useUiStore();

    const onSubmit = async (data: ResetPasswordRequestType) => {
        startLoading();
        try {
            const result = await userService.requestPasswordReset(data);
            if (result) toast.success("Si el email está registrado, te enviamos un enlace para recuperar tu contraseña.");
            reset();
            onOpenChange(false);
            stopLoading();
            // eslint-disable-next-line @typescript-eslint/no-unused-vars
        } catch (error) {
            toast.error("No se pudo procesar la solicitud. Verifica el email e intenta de nuevo.");
            stopLoading();
        }
    };

    return (
        <Dialog open={open} onOpenChange={onOpenChange}>
            <DialogContent className="sm:max-w-md bg-white rounded-lg shadow-lg p-6">
                <DialogHeader>
                    <DialogTitle>Recuperar contraseña</DialogTitle>
                </DialogHeader>
                <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
                    <div>
                        <Label htmlFor="email">Email</Label>
                        <Input
                            error={undefined}
                            id="email"
                            type="email"
                            placeholder="tucorreo@example.com"
                            {...register("email", { required: true })}
                        />
                    </div>
                    <DialogFooter>
                        <Button type="submit" disabled={isSubmitting}>
                            {isSubmitting ? "Enviando..." : "Enviar enlace"}
                        </Button>
                    </DialogFooter>
                </form>
            </DialogContent>

        </Dialog>
    );
}
