import { create } from "zustand";
import { devtools, persist } from "zustand/middleware";

interface CartItem {
  id: number;
  quantity: number;
  name: string;
  stock: number;
  price: string;
}

const addItemToCollection = (items: CartItem[], newItem: CartItem): CartItem[] => {
  const existingProductIndex = items.findIndex((p) => p.id === newItem.id);

  if (existingProductIndex < 0) {
    return [...items, newItem];
  }

    return items.map((p, idx) => {
        if (idx !== existingProductIndex) return p;

        const updatedQuantity = p.quantity + newItem.quantity;

        if (updatedQuantity > p.stock) {
            return { ...p, quantity: p.stock };
        }

        return { ...p, quantity: updatedQuantity };
    });
};


const removeItemFromCollection = (items: CartItem[], id: number): CartItem[] => {
  return items.filter((item) => item.id !== id);
};

const addItemQuantity = (items: CartItem[], id: number): CartItem[] => {
  return items.map((item) => (item.id === id ? { ...item, quantity: item.quantity + 1 } : item));
};

const subtractItemQuantity = (items: CartItem[], id: number): CartItem[] => {
  return items
    .map((item) => (item.id === id && item.quantity > 0 ? { ...item, quantity: item.quantity - 1 } : item))
    .filter((item) => item.quantity > 0);
};

interface Cart {
  isCartOpen: boolean;
  openCart: () => void;
  closeCart: () => void;
  products: CartItem[];
  combos: CartItem[];
  offers: CartItem[];

  // Actions
  addProduct: (item: CartItem) => void;
  removeProduct: (id: number) => void;
  increaseProductQuantity: (id: number) => void;
  decreaseProductQuantity: (id: number) => void;

  addCombo: (item: CartItem) => void;
  removeCombo: (id: number) => void;
  increaseComboQuantity: (id: number) => void;
  decreaseComboQuantity: (id: number) => void;

  addOffer: (item: CartItem) => void;
  removeOffer: (id: number) => void;
  increaseOfferQuantity: (id: number) => void;
  decreaseOfferQuantity: (id: number) => void;

  clearCart: () => void;
  getTotalItems: () => number;
}

export const useCartStore = create<Cart>()(
  devtools(
    persist(
      (set, get) => ({
        isCartOpen: false,
        products: [],
        combos: [],
        offers: [],

        openCart: () =>
          set((state) => ({
            ...state,
            isCartOpen: true,
          })),
        closeCart: () =>
          set((state) => ({
            ...state,
            isCartOpen: false,
          })),
          
        // Product actions
        addProduct: (item) =>
          set((state) => ({
            ...state,
            products: addItemToCollection(state.products, item),
          })),

        removeProduct: (id) =>
          set((state) => ({
            ...state,
            products: removeItemFromCollection(state.products, id),
          })),

        increaseProductQuantity: (id) =>
          set((state) => ({
            ...state,
            products: addItemQuantity(state.products, id),
          })),

        decreaseProductQuantity: (id) =>
          set((state) => ({
            ...state,
            products: subtractItemQuantity(state.products, id),
          })),

        // Combo actions
        addCombo: (item) =>
          set((state) => ({
            ...state,
            combos: addItemToCollection(state.combos, item),
          })),

        removeCombo: (id) =>
          set((state) => ({
            ...state,
            combos: removeItemFromCollection(state.combos, id),
          })),

        increaseComboQuantity: (id) =>
          set((state) => ({
            ...state,
            combos: addItemQuantity(state.combos, id),
          })),

        decreaseComboQuantity: (id) =>
          set((state) => ({
            ...state,
            combos: subtractItemQuantity(state.combos, id),
          })),

        // Offer actions
        addOffer: (item) =>
          set((state) => ({
            ...state,
            offers: addItemToCollection(state.offers, item),
          })),

        removeOffer: (id) =>
          set((state) => ({
            ...state,
            offers: removeItemFromCollection(state.offers, id),
          })),

        increaseOfferQuantity: (id) =>
          set((state) => ({
            ...state,
            offers: addItemQuantity(state.offers, id),
          })),

        decreaseOfferQuantity: (id) =>
          set((state) => ({
            ...state,
            offers: subtractItemQuantity(state.offers, id),
          })),

        // Utility actions
        clearCart: () =>
          set(() => ({
            products: [],
            combos: [],
            offers: [],
          })),

        getTotalItems: () => {
          const state = get();
          const productCount = state.products.reduce((sum, item) => sum + item.quantity, 0);
          const comboCount = state.combos.reduce((sum, item) => sum + item.quantity, 0);
          const offerCount = state.offers.reduce((sum, item) => sum + item.quantity, 0);
          return productCount + comboCount + offerCount;
        },
      }),
      { name: "cart-store" },
    ),
  ),
);
