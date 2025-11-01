import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import toast from "react-hot-toast";
import { useNavigate } from "react-router";
import { useSearchParams } from "react-router";

import { InputLabelGroup } from "../molecules/input-label-group";
import { Button } from "../ui/button";
import { Input } from "../ui/input";
import { Label } from "@radix-ui/react-label";
import { userService } from "@/services/user";
import {ResetPasswordSchema, ResetPasswordType} from "@/models/reset-password.ts";


export default function ResetPassword() {
    const [searchParams] = useSearchParams();
    const token = searchParams.get("token");
    const navigate = useNavigate();

    const {
        register,
        handleSubmit,
        formState: { errors, isSubmitting },
    } = useForm<ResetPasswordType>({
        resolver: zodResolver(ResetPasswordSchema),
    });

    const onSubmit = async (data: ResetPasswordType) => {
        if (!token) {
            toast.error("El enlace de restablecimiento no es válido.");
            return;
        }

        try {
            await userService.resetPassword(token, data.password);
            toast.success("Contraseña cambiada correctamente");
            navigate("/login");
            // eslint-disable-next-line @typescript-eslint/no-unused-vars
        } catch (err) {
            toast.error("El enlace de restablecimiento no es válido.");
            return;
        }
    };

    return (
        <section className="w-full min-h-dvh flex justify-center items-center p-8">
            <section className="w-11/12 lg:w-2/5 rounded-lg p-8 border-2 border-border-light bg-white dark:bg-gray-800">
                <h1 className="text-center text-3xl font-extrabold text-light dark:text-dark mb-6">
                    Cambiar contraseña
                </h1>

                <form onSubmit={handleSubmit(onSubmit)} className="space-y-6 flex flex-col">
                    <InputLabelGroup>
                        <Label htmlFor="password">Nueva contraseña</Label>
                        <Input
                            type="password"
                            placeholder="Nueva contraseña"
                            error={errors.password}
                            {...register("password")}
                        />
                    </InputLabelGroup>

                    <InputLabelGroup>
                        <Label htmlFor="confirmPassword">Repetir contraseña</Label>
                        <Input
                            type="password"
                            placeholder="Repetir contraseña"
                            error={errors.confirmPassword}
                            {...register("confirmPassword")}
                        />
                    </InputLabelGroup>

                    <Button
                        type="submit"
                        disabled={isSubmitting}
                        className="w-full cursor-pointer text-white font-bold px-8 py-6 rounded-lg"
                    >
                        {isSubmitting ? "Enviando..." : "Cambiar contraseña"}
                    </Button>
                </form>
            </section>
        </section>
    );
}
