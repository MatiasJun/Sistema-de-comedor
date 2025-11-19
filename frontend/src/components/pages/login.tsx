import { zodResolver } from "@hookform/resolvers/zod";
import { Label } from "@radix-ui/react-label";
import { useForm } from "react-hook-form";
import toast from "react-hot-toast";
import { NavLink, useNavigate } from "react-router";
import { useState } from "react";

import { UserLogin, UserLoginType } from "@/models/login";
import { userService } from "@/services/user";
import { useSessionStore } from "@/store/session";

import { InputLabelGroup } from "../molecules/input-label-group";
import { Button } from "../ui/button";
import { Input } from "../ui/input";
import {RecoverPasswordDialog} from "@/components/molecules/recover-password-dialog.tsx";
import { useUiStore } from "@/store/uiStore";

export default function Login() {
    const [recoverOpen, setRecoverOpen] = useState(false);
    const { startLoading, stopLoading } = useUiStore();

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<UserLoginType>({
    resolver: zodResolver(UserLogin),
  });
  const navigate = useNavigate();
  const setSession = useSessionStore((store) => store.setSession);
  const onSubmit = async (data: UserLoginType) => {
      startLoading();
    const response = await userService.userLogin(data);
    if (!response) {
        stopLoading();
      return;
    }
    setSession(response);
    navigate("/");
    toast.success("Iniciaste sesión correctamente");
      stopLoading();
  };
  return (
    <section className="w-full min-h-dvh flex justify-center items-center p-8">
      <section className="w-11/12 lg:w-2/5 rounded-lg p-8 border-2 border-border-light">
        <h1 className="text-center text-3xl font-extrabold text-light dark:text-dark">Iniciar Sesión</h1>

        <form
          className="space-y-6 mt-4 flex flex-col items-center justify-center"
          onSubmit={handleSubmit(onSubmit)}
          noValidate
        >
          <InputLabelGroup>
            <Label htmlFor="email">Email</Label>
            <Input
              type="email"
              aria-label="Campo para rellenar con tu email"
              error={errors.mail}
              placeholder="liomessi@example.com"
              required
              {...register("mail")}
            />
          </InputLabelGroup>
          <InputLabelGroup>
            <Label htmlFor="password">Contraseña</Label>
            <Input
              type="password"
              aria-label="Campo para rellenar con tu apellido"
              error={errors.password}
              placeholder="Messi"
              required
              {...register("password")}
            />
          </InputLabelGroup>
          <p className="self-end">
            <button
                type="button"
                className="font-medium text-primary hover:text-primary/90 hover:underline transition-colors duration-200 cursor-pointer"
                onClick={() => setRecoverOpen(true)}
            >
                ¿Olvidaste tu contraseña?
            </button>
          </p>

          <Button className="w-full  cursor-pointer text-white font-bold px-8 py-6 rounded-lg" type="submit">
            Iniciar Sesión
          </Button>
        </form>
        <RecoverPasswordDialog open={recoverOpen} onOpenChange={setRecoverOpen} />
        <p className="mt-2 text-center text-sm text-text-light/80 dark:text-text-dark/80">
          ¿No tenés una cuenta?&nbsp;
          <NavLink className="font-medium text-primary hover:text-primary/90" to="/register">
            Registrate aquí
          </NavLink>
        </p>
      </section>
    </section>
  );
}
