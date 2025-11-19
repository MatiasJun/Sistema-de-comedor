import { Edit, Ellipsis,  } from "lucide-react";
import { Trash2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import {
    Table, TableBody, TableCaption, TableCell,
    TableHead, TableHeader, TableRow,
} from "@/components/ui/table";
import { Switch } from "@/components/ui/switch";
import { useSheet } from "@/hooks/use-sheet";
import CreateOffer from "./create-offer";
import EditOffer from "./edit-offer";
import { useGetOffers } from "@/hooks/use-get.offers";
import { Offer } from "@/models/offer";
import { useState } from "react";
import { offerService } from "@/services/offer";
import toast from "react-hot-toast";

export default function Offers() {
    const { offers, refetch, setOffers } = useGetOffers();
    const [selectedOffer, setSelectedOffer] = useState<Offer>();
    const [isLoading, setIsLoading] = useState(false);
    const [openDropdown, setOpenDropdown] = useState<number | null>(null);
    const { openSheet, closeSheet, isSheetOpen } = useSheet();
    const { openSheet: openCreateSheet, closeSheet: closeCreateSheet, isSheetOpen: isCreateSheetOpen } = useSheet();


    // ✅ Habilitar / deshabilitar combo
    const handleToggleOffer = async (id: number, enabled: boolean) => {
        setIsLoading(true);
        await offerService.toggleOffer(id, enabled);
        setOffers((prev) =>
            prev.map((offer) =>
                offer.id === id ? { ...offer, available: !offer.available } : offer
            )
        );
        setIsLoading(false);
    };

    const handleDelete = async (id: number) => {
        setIsLoading(true);
        try {
            await offerService.deleteOffer(id);

            setOffers((prev) => prev.filter((o) => o.id !== id));
            toast.success("Oferta eliminada con éxito");
            // eslint-disable-next-line @typescript-eslint/no-unused-vars
        } catch (_error: any) {
            toast.error("No se puede borrar la oferta por su relación con una orden");
        } finally {
            setIsLoading(false);
        }
    };


    return (
        <>
            <Button onClick={openCreateSheet} className="mb-4 ms-auto">
                Agrega una oferta nueva
            </Button>

            <Table>
                <TableCaption>Listado de Ofertas</TableCaption>
                <TableHeader>
                    <TableRow>
                        <TableHead>Nombre</TableHead>
                        <TableHead>Descripción</TableHead>
                        <TableHead>Disponible</TableHead>
                        <TableHead>Acciones</TableHead>
                    </TableRow>
                </TableHeader>

                <TableBody>
                    {offers?.map((offer, idx) => {

                        return (
                            <TableRow key={idx}>

                                <TableCell className="font-medium">{offer.name}</TableCell>
                                <TableCell className="font-medium">
                                    {offer.description.slice(0, 10)}...
                                </TableCell>

                                <TableCell className="font-medium">
                                    <Switch
                                        checked={offer.available}
                                        onCheckedChange={() =>
                                            handleToggleOffer(offer.id, !offer.available)
                                        }
                                        disabled={isLoading}
                                    />
                                </TableCell>

                                {/* acciones */}
                                <TableCell className="text-right relative">
                                    <Button
                                        variant="ghost"
                                        size="sm"
                                        onClick={() =>
                                            setOpenDropdown(openDropdown === idx ? null : idx)
                                        }
                                        className="p-2 cursor-pointer"
                                    >
                                        <Ellipsis className="h-4 w-4" />
                                    </Button>

                                    {openDropdown === idx && (
                                        <div className="absolute right-0 top-8 z-10 bg-white border border-gray-200 rounded-md shadow-lg min-w-[120px]">
                                            <div className="py-1">
                                                <button
                                                    onClick={() => {
                                                        setSelectedOffer(offer);
                                                        openSheet();
                                                        setOpenDropdown(null);
                                                    }}
                                                    className="flex items-center gap-2 w-full px-3 py-2 text-sm text-gray-700 hover:bg-gray-100 cursor-pointer"
                                                >
                                                    <Edit className="h-4 w-4" />
                                                    Editar
                                                </button>
                                                <button
                                                    onClick={() => {
                                                        handleDelete(offer.id);
                                                        setOpenDropdown(null);
                                                    }}
                                                    className="flex items-center gap-2 w-full px-3 py-2 text-sm text-red-600 hover:bg-red-50 cursor-pointer"
                                                >
                                                    <Trash2 className="h-4 w-4" />
                                                    Eliminar
                                                </button>
                                            </div>
                                        </div>
                                    )}
                                </TableCell>
                            </TableRow>
                        );
                    })}
                </TableBody>
            </Table>

            <CreateOffer
                isOpen={isCreateSheetOpen}
                closeSheet={closeCreateSheet}
                onCreated={refetch}
                />
            <EditOffer
                isOpen={isSheetOpen}
                closeSheet={closeSheet}
                onEdited={refetch}
                offer ={selectedOffer}
            />
        </>
    );
}
