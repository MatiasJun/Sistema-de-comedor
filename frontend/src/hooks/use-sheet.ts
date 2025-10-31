import { useState } from "react"

export const useSheet = () => {
    const [isSheetOpen, setIsSheetOpen] = useState<boolean>(false);

    const closeSheet = () => setIsSheetOpen(false);
    const openSheet = () => setIsSheetOpen(true);

    return {isSheetOpen, closeSheet, openSheet}
}