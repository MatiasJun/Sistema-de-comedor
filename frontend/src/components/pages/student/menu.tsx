export default function Menu() {
  return (
    <section className="w-full p-4 lg:p-8">
      <h2 className="text-4xl font-extrabold text-background-dark dark:text-background-light mb-8">Menú</h2>
      <div className="mb-8 border-b border-primary/20">
        <div className="flex gap-6">
          <a className="border-b-2 border-primary pb-2 text-sm font-bold text-primary" href="#">
            Productos
          </a>
          <a
            className="border-b-2 border-transparent pb-2 text-sm font-medium text-background-dark/60 hover:text-primary dark:text-background-light/60 dark:hover:text-primary"
            href="#"
          >
            Combos
          </a>
        </div>
      </div>
    </section>
  );
}
