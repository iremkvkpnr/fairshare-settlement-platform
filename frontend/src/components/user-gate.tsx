"use client";

import { useState, type FormEvent } from "react";
import { useStore } from "@/lib/store";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Wallet } from "lucide-react";

export function UserGate({ children }: { children: React.ReactNode }) {
  const user = useStore((s) => s.user);
  const setUser = useStore((s) => s.setUser);
  const [name, setName] = useState("");

  if (user) return <>{children}</>;

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (name.trim()) setUser(name.trim());
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-background px-4">
      <div className="w-full max-w-sm space-y-8 text-center">
        <div>
          <div className="mx-auto size-14 rounded-2xl bg-primary flex items-center justify-center mb-4">
            <Wallet className="size-7 text-primary-foreground" />
          </div>
          <h1 className="text-2xl font-bold">Welcome to FairShare</h1>
          <p className="text-muted-foreground mt-2 text-sm">
            Enter your name to get started
          </p>
        </div>
        <form onSubmit={handleSubmit} className="flex gap-2">
          <Input
            placeholder="Your name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            autoFocus
            className="flex-1"
          />
          <Button type="submit" disabled={!name.trim()}>
            Continue
          </Button>
        </form>
      </div>
    </div>
  );
}
