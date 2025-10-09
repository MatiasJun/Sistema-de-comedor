import { UserLoginResponseType } from "@/models/login";
import {create} from "zustand"
import { devtools, persist} from "zustand/middleware"


type SessionType = UserLoginResponseType | null;

interface State {
  session: SessionType;
  reset: () => void;
  setSession: (session: SessionType) => void;
}

export const useSessionStore = create<State>()(
  devtools(
    persist(
      (set) => ({
        session: null,
        reset: () =>
          set((state) => ({
            ...state,
            session: null,
          })),
        setSession: (session: SessionType) => {
          set((state) => ({ ...state, session }));
        },
      }),
      {name: "session-store"}
    )
  )
);