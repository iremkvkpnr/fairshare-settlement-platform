"use client";

import { create } from "zustand";
import { persist } from "zustand/middleware";
import type { UserProfile } from "./types";

function randomId() {
  return "xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx".replace(/[xy]/g, (c) => {
    const r = (Math.random() * 16) | 0;
    return (c === "x" ? r : (r & 0x3) | 0x8).toString(16);
  });
}

const AVATARS = [
  "bg-emerald-500", "bg-blue-500", "bg-purple-500", "bg-amber-500",
  "bg-rose-500", "bg-cyan-500", "bg-orange-500", "bg-pink-500",
];

interface AppState {
  user: UserProfile | null;
  setUser: (name: string) => void;
  logout: () => void;
}

export const useStore = create<AppState>()(
  persist(
    (set) => ({
      user: null,
      setUser: (name: string) =>
        set({
          user: {
            id: randomId(),
            displayName: name,
            avatar: AVATARS[Math.floor(Math.random() * AVATARS.length)],
          },
        }),
      logout: () => set({ user: null }),
    }),
    { name: "fairshare-user" }
  )
);
