import { Edit, Ellipsis, ImageUp, Trash2 } from "lucide-react";
import { useRef, useState } from "react";
import { Button } from "@/components/ui/button";
import {
    Table, TableBody, TableCaption, TableCell,
    TableHead, TableHeader, TableRow,
} from "@/components/ui/table";
import { Switch } from "@/components/ui/switch";
import { useGetCombo } from "@/hooks/use-get-combo";
import { useSheet } from "@/hooks/use-sheet";
import { Combo } from "@/models/combo";
import { comboService } from "@/services/combo";
import CreateCombo from "./create-combo";
import EditCombo from "./edit-combo";
import genericFood from "@/assets/images/generic_food.webp";

export default function Combos() {
    const { combos, refetch, setCombo } = useGetCombo();
    const [selectedCombo, setSelectedCombo] = useState<Combo>();
    const [isLoading, setIsLoading] = useState(false);
    const [openDropdown, setOpenDropdown] = useState<number | null>(null);
    const [openImageMenu, setOpenImageMenu] = useState<number | null>(null);
    const { openSheet, closeSheet, isSheetOpen } = useSheet();
    const { openSheet: openCreateSheet, closeSheet: closeCreateSheet, isSheetOpen: isCreateSheetOpen } = useSheet();

    const fileInputRef = useRef<HTMLInputElement | null>(null);
    const [uploadingId, setUploadingId] = useState<number | null>(null);

    // ✅ Habilitar / deshabilitar combo
    const handleToggleCombo = async (id: number, enabled: boolean) => {
        setIsLoading(true);
        await comboService.toggleCombo(id, enabled);
        setCombo((prev) =>
            prev.map((combo) =>
                combo.id === id ? { ...combo, available: !combo.available } : combo
            )
        );
        setIsLoading(false);
    };

    // ✅ Subir imagen
    const handleImageChange = async (e: React.ChangeEvent<HTMLInputElement>, comboId: number) => {
        const file = e.target.files?.[0];
        if (!file) return;

        const formData = new FormData();
        formData.append("file", file);

        setUploadingId(comboId);
        try {
            await comboService.updateImage(comboId, formData);
            const newImageUrl = `${comboService.getImage(comboId)}?t=${Date.now()}`;
            setCombo((prev) =>
                prev.map((c) => (c.id === comboId ? { ...c, imageUrl: newImageUrl } : c))
            );
        } catch (error) {
            console.error("Error al subir la imagen:", error);
        } finally {
            setUploadingId(null);
            setOpenImageMenu(null);
        }
    };

    // ✅ Eliminar imagen
    const handleDeleteImage = async (comboId: number) => {
        try {
            await comboService.deleteImage(comboId);
            setCombo((prev) =>
                prev.map((c) => (c.id === comboId ? { ...c, imageUrl: undefined } : c))
            );
        } catch (error) {
            console.error("Error al eliminar la imagen:", error);
        } finally {
            setOpenImageMenu(null);
        }
    };

    return (
        <>
            <Button onClick={openCreateSheet} className="mb-4 ms-auto">
                Agrega un combo nuevo
            </Button>

            <Table>
                <TableCaption>Listado del stock de Combos</TableCaption>
                <TableHeader>
                    <TableRow>
                        <TableHead>Imagen</TableHead>
                        <TableHead>Nombre</TableHead>
                        <TableHead>Descripción</TableHead>
                        <TableHead>Precio</TableHead>
                        <TableHead>Disponible</TableHead>
                        <TableHead>Acciones</TableHead>
                    </TableRow>
                </TableHeader>

                <TableBody>
                    {combos?.map((combo, idx) => {
                        const imageUrl =
                            (combo as any).imageUrl ||
                            `${comboService.getImage(combo.id)}?t=${Date.now()}`;

                        return (
                            <TableRow key={idx}>
                                {/* ✅ Imagen del combo */}
                                <TableCell className="relative">
                                    <div
                                        className="relative w-12 h-12 cursor-pointer"
                                        onClick={() =>
                                            setOpenImageMenu(openImageMenu === idx ? null : idx)
                                        }
                                    >
                                        <img
                                            src={imageUrl || genericFood}
                                            alt={combo.name}
                                            onError={(e) => {
                                                (e.target as HTMLImageElement).src = genericFood;
                                            }}
                                            className={`h-12 w-12 rounded-md object-cover border ${
                                                uploadingId === combo.id ? "opacity-50" : ""
                                            }`}
                                        />
                                        {uploadingId === combo.id && (
                                            <div className="absolute inset-0 flex items-center justify-center bg-white/60 text-xs text-gray-600 rounded-md">
                                                Subiendo...
                                            </div>
                                        )}
                                    </div>

                                    {/* menú imagen */}
                                    {openImageMenu === idx && (
                                        <div className="absolute left-0 mt-1 bg-white border rounded-md shadow-md z-20 w-40">
                                            <button
                                                className="flex items-center gap-2 px-3 py-2 text-sm hover:bg-gray-100 w-full"
                                                onClick={() => {
                                                    fileInputRef.current?.click();
                                                    fileInputRef.current!.dataset.id = combo.id.toString();
                                                }}
                                            >
                                                <ImageUp className="w-4 h-4" /> Subir nueva
                                            </button>
                                            <button
                                                className="flex items-center gap-2 px-3 py-2 text-sm text-red-600 hover:bg-gray-100 w-full"
                                                onClick={() => handleDeleteImage(combo.id)}
                                            >
                                                <Trash2 className="w-4 h-4" /> Eliminar
                                            </button>
                                        </div>
                                    )}

                                    {/* input oculto */}
                                    <input
                                        type="file"
                                        ref={fileInputRef}
                                        accept="image/*"
                                        className="hidden"
                                        onChange={(e) =>
                                            handleImageChange(
                                                e,
                                                Number(fileInputRef.current?.dataset.id)
                                            )
                                        }
                                    />
                                </TableCell>

                                <TableCell className="font-medium">{combo.name}</TableCell>
                                <TableCell className="font-medium">
                                    {combo.description.slice(0, 10)}...
                                </TableCell>
                                <TableCell className="font-medium">{combo.price}</TableCell>

                                <TableCell className="font-medium">
                                    <Switch
                                        checked={combo.available}
                                        onCheckedChange={() =>
                                            handleToggleCombo(combo.id, !combo.available)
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
                                                        setSelectedCombo(combo);
                                                        openSheet();
                                                        setOpenDropdown(null);
                                                    }}
                                                    className="flex items-center gap-2 w-full px-3 py-2 text-sm text-gray-700 hover:bg-gray-100 cursor-pointer"
                                                >
                                                    <Edit className="h-4 w-4" />
                                                    Editar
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

            <EditCombo
                isOpen={isSheetOpen}
                closeSheet={closeSheet}
                combo={selectedCombo}
                onEdited={refetch}
            />
            <CreateCombo
                isOpen={isCreateSheetOpen}
                closeSheet={closeCreateSheet}
                onCreated={refetch}
            />
        </>
    );
}
