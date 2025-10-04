import { InputLabelGroup } from "@/components/molecules/input-label-group";
import { Button } from "@/components/ui/button";
import { Label } from "@/components/ui/label";
import { Select, SelectContent, SelectGroup, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { GENDER_SELECT } from "@/services/user";
import { Input } from "@/components/ui/input";

export default function Register() {
  return (
    <section className="w-full min-h-dvh flex justify-center items-center">
      <section className="w-11/12 lg:w-2/5 rounded-lg p-8 border-2 border-border-light">
        <h1 className="text-center text-3xl font-extrabold text-light dark:text-dark">Creá tu cuenta de estudiante</h1>
        <p className="mt-2 text-center text-sm text-text-light/80 dark:text-text-dark/80">
          ¿Ya tienes una cuenta?{" "}
          <a className="font-medium text-primary hover:text-primary/90" href="#">
            Iniciá Sesión.
          </a>
        </p>
        <form className="space-y-6 mt-4 flex flex-col items-center justify-center">
          <div className="flex flex-col lg:flex-row gap-4 w-full">
            <InputLabelGroup>
              <Label htmlFor="name">Nombre</Label>
              <Input aria-label="Campo para rellenar con tu nombre" placeholder="Lionel" name="name" required />
            </InputLabelGroup>
            <InputLabelGroup>
              <Label htmlFor="surname">Apellido</Label>
              <Input aria-label="Campo para rellenar con tu apellido" placeholder="Messi" name="surname" required />
            </InputLabelGroup>
          </div>
          <InputLabelGroup>
            <Label htmlFor="email">Email</Label>
            <Input
              className="placeholder-placeholder-light"
              type="email"
              aria-label="Campo para rellenar con tu email"
              placeholder="liomessi@example.com"
              name="email"
              required
            />
          </InputLabelGroup>
          <div className="flex flex-col lg:flex-row gap-4 w-full">
            <InputLabelGroup>
              <Label htmlFor="age">Edad</Label>
              <Input type="number" aria-label="Campo para rellenar con tu edad" placeholder="38" name="age" required />
            </InputLabelGroup>
            <InputLabelGroup>
              <Label htmlFor="age">Género</Label>
              <Select>
                <SelectTrigger className="w-full">
                  <SelectValue placeholder="Seleccioná tu género" />
                </SelectTrigger>
                <SelectContent>
                  <SelectGroup>
                    {GENDER_SELECT.map(({ label, value }) => (
                      <SelectItem value={value}>{label}</SelectItem>
                    ))}
                  </SelectGroup>
                </SelectContent>
              </Select>
            </InputLabelGroup>
          </div>
          <InputLabelGroup>
            <Label htmlFor="address">Dirección</Label>
            <Input aria-label="Campo para rellenar con tu dirección" placeholder="Calle 123" name="address" required />
          </InputLabelGroup>
          <Button className="w-full point text-white font-bold px-8 py-6 rounded-lg" type="submit">Registrarse</Button>
        </form>
      </section>
    </section>
  );
}
