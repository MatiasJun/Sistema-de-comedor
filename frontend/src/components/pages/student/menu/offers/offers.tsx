import { useGetOffers } from "@/hooks/use-get-offers";
import { Tag } from "lucide-react";

export default function Offers() {
    const { offers, loading, error } = useGetOffers();

    if (loading) return <p>Cargando ofertas...</p>;
    if (error) return <p>Error: {error}</p>;
    if (offers.length === 0) return <p>No hay ofertas activas.</p>;

    return (
        <div className="flex flex-col gap-4 w-full">
            {offers.map((offer) => (
                <div
                    key={offer.id}
                    className="
                        p-5 border rounded-xl shadow-sm bg-card
                        hover:shadow-md transition-all duration-200
                        hover:border-primary/40
                    "
                >
                    <div className="flex items-center gap-2">
                        <Tag className="w-5 h-5 text-primary" />
                        <h2 className="text-lg font-semibold text-primary">
                            {offer.name}
                        </h2>
                    </div>

                    <p className="text-sm text-muted-foreground mt-2 leading-relaxed">
                        {offer.description}
                    </p>
                </div>
            ))}
        </div>
    );
}
