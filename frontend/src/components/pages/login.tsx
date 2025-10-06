import { zodResolver } from "@hookform/resolvers/zod";
import { Label } from "@radix-ui/react-label";
import { useForm } from "react-hook-form";
import { NavLink, useNavigate } from "react-router";

import { InputLabelGroup } from "../molecules/input-label-group";
import { Button } from "../ui/button";
import { Input } from "../ui/input";
import { StudentLogin, StudentLoginType } from "@/models/auth";

export default function Login() {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<StudentLoginType>({
    resolver: zodResolver(StudentLogin),
    defaultValues: {
      role: "student"
    }
  });
  const navigate = useNavigate();
  // const setSession = useSessionStore((store) => store.setSession);
  const onSubmit = (data: StudentLoginType) => {
    // const response = await login(data.email, data.password);
    // setSession({ token: response.data.access_token });
    navigate("/login");
    console.log("epale men");

    console.log(data);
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
                error={errors.email}
                placeholder="liomessi@example.com"
                required
                {...register("email")}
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
            <p className=" self-end">
              <a className="font-medium text-primary hover:text-primary/90" href="#">
                ¿Olvidaste tu contraseña?
              </a>
            </p>
          <Button className="w-full  cursor-pointer text-white font-bold px-8 py-6 rounded-lg" type="submit">
            Iniciar Sesión
          </Button>
        </form>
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
