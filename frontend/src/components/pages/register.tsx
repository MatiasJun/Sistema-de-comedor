import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import {Link, useNavigate } from "react-router";

import { InputLabelGroup } from "@/components/molecules/input-label-group";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Select, SelectContent, SelectGroup, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { StudentRegister, StudentRegisterType } from "@/models/register";
import { FieldError } from "../ui/field-error";
import { userService } from "@/services/user";
import toast from "react-hot-toast";
import { useUiStore } from "@/store/uiStore";

const GENDER_SELECT = [
  {
    label: "Hombre",
    value: "MALE"
  },
  {
    label: "Mujer",
    value: "FEMALE"
  },
  {
    label: "Otro",
    value: "OTHER"
  }
]

export default function Register() {
  const {
    register,
    handleSubmit,
    control,
    formState: { errors },
  } = useForm<StudentRegisterType>({
    resolver: zodResolver(StudentRegister),
    defaultValues: {
      role: "STUDENT"
    }
  });
  const { startLoading, stopLoading } = useUiStore();
  const navigate = useNavigate();
  const onSubmit = async (data: StudentRegisterType) => {
      startLoading();
      const response = await userService.studentRegister(data);
    if (response) {
      navigate("/login");
      toast.success("Te registraste exitosamente!");
      stopLoading();
    }
  };

  return (
    <section className="w-full min-h-dvh flex justify-center items-center p-8">
      <section className="w-11/12 lg:w-2/5 rounded-lg p-8 border-2 border-border-light">
        <h1 className="text-center text-3xl font-extrabold text-light dark:text-dark">Creá tu cuenta de estudiante</h1>
          <p className="mt-2 text-center text-sm text-text-light/80 dark:text-text-dark/80">
              ¿Ya tienes una cuenta?{" "}
              <Link
                  to="/login"
                  className="font-medium text-primary hover:text-primary/90"
              >
                  Iniciá Sesión.
              </Link>
          </p>
        <form
          className="space-y-6 mt-4 flex flex-col items-center justify-center"
          onSubmit={handleSubmit(onSubmit)}
          noValidate
        >
          <div className="flex flex-col lg:flex-row gap-4 w-full">
            <InputLabelGroup>
              <Label htmlFor="name">Nombre</Label>
              <Input
                aria-label="Campo para rellenar con tu nombre"
                error={errors.name}
                placeholder="Lionel"
                required
                {...register("name")}
              />
            </InputLabelGroup>
            <InputLabelGroup>
              <Label htmlFor="surname">Apellido</Label>
              <Input
                aria-label="Campo para rellenar con tu apellido"
                error={errors.surname}
                placeholder="Messi"
                required
                {...register("surname")}
              />
            </InputLabelGroup>
          </div>
          <InputLabelGroup>
            <Label htmlFor="email">Email</Label>
            <Input
              className="placeholder-placeholder-light"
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
              className="placeholder-placeholder-light"
              type="password"
              aria-label="Campo para rellenar con tu contraseña"
              error={errors.password}
              placeholder="Introduce una contraseña"
              required
              {...register("password")}
            />
          </InputLabelGroup>
          <div className="flex flex-col lg:flex-row gap-4 w-full">
            <InputLabelGroup>
              <Label htmlFor="age">Edad</Label>
              <Input
                type="number"
                aria-label="Campo para rellenar con tu edad"
                error={errors.age}
                placeholder="38"
                min={0}
                required
                {...register("age", { valueAsNumber: true })}
              />
            </InputLabelGroup>
            <InputLabelGroup>
              <Label htmlFor="gender">Género</Label>
              <Controller
                name="gender"
                control={control}
                rules={{ required: true }}
                render={({ field }) => (
                  <Select value={field.value || ""} onValueChange={field.onChange}>
                    <SelectTrigger className="w-full">
                      <SelectValue placeholder="Seleccioná tu género" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectGroup>
                        {GENDER_SELECT.map(({ label, value }) => (
                          <SelectItem key={`gender-select-${label}`} value={value}>
                            {label}
                          </SelectItem>
                        ))}
                      </SelectGroup>
                    </SelectContent>
                    <FieldError error={errors.gender} />
                  </Select>
                )}
              />
            </InputLabelGroup>
          </div>
          <InputLabelGroup>
            <Label htmlFor="address">Dirección</Label>
            <Input
              aria-label="Campo para rellenar con tu dirección"
              error={errors.address}
              placeholder="Calle 123"
              required
              {...register("address")}
            />
          </InputLabelGroup>
          <Button className="w-full  cursor-pointer text-white font-bold px-8 py-6 rounded-lg" type="submit">
            Registrarse
          </Button>
        </form>
      </section>
    </section>
  );
}
