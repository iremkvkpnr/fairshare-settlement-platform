"use client";

import { useEffect, useState, type FormEvent } from "react";
import Link from "next/link";
import { api } from "@/lib/api";
import { useStore } from "@/lib/store";
import type { Group, Balance, Member } from "@/lib/types";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import {
  Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger,
} from "@/components/ui/dialog";
import { Label } from "@/components/ui/label";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Plus, Users, ArrowRight, Wallet, TrendingDown, RefreshCw } from "lucide-react";
import { toast } from "sonner";

interface GroupCardData extends Group {
  members: Member[];
  balances: Balance[];
}

export default function DashboardPage() {
  const user = useStore((s) => s.user);
  const [groups, setGroups] = useState<GroupCardData[]>([]);
  const [loading, setLoading] = useState(true);
  const [open, setOpen] = useState(false);
  const [name, setName] = useState("");
  const [currency, setCurrency] = useState("TRY");
  const [creating, setCreating] = useState(false);

  async function load() {
    if (!user) return;
    setLoading(true);
    try {
      const list = await api.groups.list();
      const enriched = await Promise.all(
        list.map(async (g) => {
          const [members, balances] = await Promise.all([
            api.members.list(g.id).catch(() => []),
            api.balances.list(g.id).catch(() => []),
          ]);
          return { ...g, members, balances };
        })
      );
      setGroups(enriched);
    } catch {
      toast.error("Failed to load groups");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, [user?.id]);

  async function handleCreate(e: FormEvent) {
    e.preventDefault();
    if (!user || !name.trim()) return;
    setCreating(true);
    try {
      await api.groups.create({
        name: name.trim(),
        currency,
        createdBy: user.id,
        createdByDisplayName: user.displayName,
      });
      setName("");
      setOpen(false);
      toast.success("Group created");
      load();
    } catch {
      toast.error("Failed to create group");
    } finally {
      setCreating(false);
    }
  }

  function userNetBalance(balances: Balance[]): number {
    if (!user) return 0;
    let net = 0;
    for (const b of balances) {
      if (b.fromUserId === user.id) net -= b.amount;
      if (b.toUserId === user.id) net += b.amount;
    }
    return net;
  }

  const totalOwed = groups.reduce((sum, g) => {
    const n = userNetBalance(g.balances);
    return n < 0 ? sum + Math.abs(n) : sum;
  }, 0);

  const totalOwedToYou = groups.reduce((sum, g) => {
    const n = userNetBalance(g.balances);
    return n > 0 ? sum + n : sum;
  }, 0);

  return (
    <div className="space-y-8">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">Dashboard</h1>
          <p className="text-muted-foreground text-sm">Manage your groups and expenses</p>
        </div>
        <div className="flex gap-2">
          <Button variant="outline" size="sm" onClick={load}>
            <RefreshCw className="size-4 mr-1" /> Refresh
          </Button>
          <Dialog open={open} onOpenChange={setOpen}>
            <DialogTrigger asChild>
              <Button size="sm">
                <Plus className="size-4 mr-1" /> New Group
              </Button>
            </DialogTrigger>
            <DialogContent>
              <DialogHeader>
                <DialogTitle>Create Group</DialogTitle>
              </DialogHeader>
              <form onSubmit={handleCreate} className="space-y-4">
                <div className="space-y-2">
                  <Label>Group Name</Label>
                  <Input
                    placeholder="e.g. Roommates, Trip to Antalya"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    autoFocus
                  />
                </div>
                <div className="space-y-2">
                  <Label>Currency</Label>
                  <Select value={currency} onValueChange={setCurrency}>
                    <SelectTrigger><SelectValue /></SelectTrigger>
                    <SelectContent>
                      <SelectItem value="TRY">TRY (₺)</SelectItem>
                      <SelectItem value="USD">USD ($)</SelectItem>
                      <SelectItem value="EUR">EUR (€)</SelectItem>
                      <SelectItem value="GBP">GBP (£)</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
                <Button type="submit" className="w-full" disabled={creating || !name.trim()}>
                  {creating ? "Creating..." : "Create Group"}
                </Button>
              </form>
            </DialogContent>
          </Dialog>
        </div>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <Card>
          <CardContent className="pt-6">
            <div className="flex items-center gap-3">
              <div className="size-10 rounded-lg bg-primary/10 flex items-center justify-center">
                <Users className="size-5 text-primary" />
              </div>
              <div>
                <p className="text-sm text-muted-foreground">Groups</p>
                <p className="text-2xl font-bold">{groups.length}</p>
              </div>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="pt-6">
            <div className="flex items-center gap-3">
              <div className="size-10 rounded-lg bg-destructive/10 flex items-center justify-center">
                <TrendingDown className="size-5 text-destructive" />
              </div>
              <div>
                <p className="text-sm text-muted-foreground">You owe</p>
                <p className="text-2xl font-bold text-destructive">
                  {totalOwed > 0 ? `₺${totalOwed.toFixed(2)}` : "—"}
                </p>
              </div>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="pt-6">
            <div className="flex items-center gap-3">
              <div className="size-10 rounded-lg bg-emerald-500/10 flex items-center justify-center">
                <Wallet className="size-5 text-emerald-600" />
              </div>
              <div>
                <p className="text-sm text-muted-foreground">Owed to you</p>
                <p className="text-2xl font-bold text-emerald-600">
                  {totalOwedToYou > 0 ? `₺${totalOwedToYou.toFixed(2)}` : "—"}
                </p>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Groups */}
      {loading ? (
        <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {[1, 2, 3].map((i) => (
            <Card key={i} className="animate-pulse">
              <CardContent className="pt-6 space-y-3">
                <div className="h-5 bg-muted rounded w-2/3" />
                <div className="h-4 bg-muted rounded w-1/3" />
                <div className="h-4 bg-muted rounded w-1/2" />
              </CardContent>
            </Card>
          ))}
        </div>
      ) : groups.length === 0 ? (
        <Card className="border-dashed">
          <CardContent className="flex flex-col items-center justify-center py-16 text-center">
            <div className="size-14 rounded-2xl bg-muted flex items-center justify-center mb-4">
              <Users className="size-7 text-muted-foreground" />
            </div>
            <h3 className="font-semibold mb-1">No groups yet</h3>
            <p className="text-sm text-muted-foreground mb-4">
              Create a group to start tracking shared expenses
            </p>
            <Button onClick={() => setOpen(true)} size="sm">
              <Plus className="size-4 mr-1" /> Create your first group
            </Button>
          </CardContent>
        </Card>
      ) : (
        <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {groups.map((g) => {
            const net = userNetBalance(g.balances);
            const currSymbol = g.currency === "TRY" ? "₺" : g.currency === "USD" ? "$" : g.currency === "EUR" ? "€" : "£";
            return (
              <Link key={g.id} href={`/dashboard/groups/${g.id}`}>
                <Card className="hover:shadow-md transition-all hover:border-primary/30 cursor-pointer h-full">
                  <CardHeader className="pb-3">
                    <div className="flex items-start justify-between">
                      <CardTitle className="text-lg">{g.name}</CardTitle>
                      <ArrowRight className="size-4 text-muted-foreground mt-1" />
                    </div>
                  </CardHeader>
                  <CardContent className="space-y-3">
                    <div className="flex items-center gap-2 text-sm text-muted-foreground">
                      <Users className="size-3.5" />
                      {g.members.length} members
                      <span className="text-xs">·</span>
                      <span>{g.currency}</span>
                    </div>
                    {net !== 0 && (
                      <div
                        className={`text-sm font-medium ${
                          net > 0 ? "text-emerald-600" : "text-destructive"
                        }`}
                      >
                        {net > 0
                          ? `You are owed ${currSymbol}${net.toFixed(2)}`
                          : `You owe ${currSymbol}${Math.abs(net).toFixed(2)}`}
                      </div>
                    )}
                    {net === 0 && g.balances.length > 0 && (
                      <div className="text-sm text-muted-foreground">All settled up</div>
                    )}
                  </CardContent>
                </Card>
              </Link>
            );
          })}
        </div>
      )}
    </div>
  );
}
