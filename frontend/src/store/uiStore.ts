import { create } from 'zustand';

interface UiState {
    isGlobalLoading: boolean;
    startLoading: () => void;
    stopLoading: () => void;
}

export const useUiStore = create<UiState>((set) => ({
    isGlobalLoading: false,
    startLoading: () => set({ isGlobalLoading: true }),
    stopLoading: () => set({ isGlobalLoading: false }),
}));