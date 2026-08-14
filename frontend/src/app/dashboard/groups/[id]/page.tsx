"use client";

import { useEffect, useState, use, type FormEvent } from "react";
import Link from "next/link";
import { api } from "@/lib/api";
import { useStore } from "@/lib/store";
import type {
  Group, Member, Expense, Balance, Settlement, OptimizationResult,
  SplitType, AddExpenseRequest,
} from "@/lib/types";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import {
  Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger,
} from "@/components/ui/dialog";
import { Label } from "@/components/ui/label";
import { Badge } from "@/components/ui/badge";
import { Separator } from "@/components/ui/separator";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import {
  ArrowLeft, Plus, Receipt, Users, ArrowRightLeft, Zap,
  Trash2, Check, X, UserPlus, Clock, RefreshCw,
} from "lucide-react";
import { toast } from "sonner";
import { format } from "date-fns";

function currencySymbol(c: string) {
  return c === "TRY" ? "₺" : c === "USD" ? "$" : c === "EUR" ? "€" : "£";
}

function memberName(members: Member[], userId: string) {
  return members.find((m) => m.userId === userId)?.displayName || userId.slice(0, 8);
}

export default function GroupDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const { id: groupId } = use(params);
  const user = useStore((s) => s.user);
  const [group, setGroup] = useState<Group | null>(null);
  const [members, setMembers] = useState<Member[]>([]);
  const [expenses, setExpenses] = useState<Expense[]>([]);
  const [balances, setBalances] = useState<Balance[]>([]);
  const [optimized, setOptimized] = useState<OptimizationResult | null>(null);
  const [settlements, setSettlements] = useState<Settlement[]>([]);
  const [loading, setLoading] = useState(true);
  const [tab, setTab] = useState("expenses");

  async function loadAll() {
    setLoading(true);
    try {
      const [g, m, e, b, s] = await Promise.all([
        api.groups.get(groupId),
        api.members.list(groupId),
        api.expenses.list(groupId).then((r) => r.content).catch(() => []),
        api.balances.list(groupId).catch(() => []),
        api.settlements.list(groupId).catch(() => []),
      ]);
      setGroup(g);
      setMembers(m);
      setExpenses(e);
      setBalances(b);
      setSettlements(s);
      try {
        const opt = await api.balances.optimized(groupId);
        setOptimized(opt);
      } catch { /* optimization is optional */ }
    } catch {
      toast.error("Failed to load group");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { loadAll(); }, [groupId]);

  if (loading || !group) {
    return (
      <div className="space-y-4">
        <div className="h-8 bg-muted rounded w-48 animate-pulse" />
        <div className="h-64 bg-muted rounded animate-pulse" />
      </div>
    );
  }

  const sym = currencySymbol(group.currency);

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-3">
          <Link href="/dashboard">
            <Button variant="ghost" size="icon" className="size-8">
              <ArrowLeft className="size-4" />
            </Button>
          </Link>
          <div>
            <h1 className="text-2xl font-bold">{group.name}</h1>
            <p className="text-sm text-muted-foreground">
              {members.length} members · {group.currency}
            </p>
          </div>
        </div>
        <Button variant="outline" size="sm" onClick={loadAll}>
          <RefreshCw className="size-4 mr-1" /> Refresh
        </Button>
      </div>

      {/* Tabs */}
      <Tabs value={tab} onValueChange={setTab}>
        <TabsList className="grid grid-cols-4 w-full sm:w-auto sm:inline-grid">
          <TabsTrigger value="expenses" className="gap-1.5">
            <Receipt className="size-3.5" />
            <span className="hidden sm:inline">Expenses</span>
          </TabsTrigger>
          <TabsTrigger value="balances" className="gap-1.5">
            <ArrowRightLeft className="size-3.5" />
            <span className="hidden sm:inline">Balances</span>
          </TabsTrigger>
          <TabsTrigger value="settlements" className="gap-1.5">
            <Check className="size-3.5" />
            <span className="hidden sm:inline">Settlements</span>
          </TabsTrigger>
          <TabsTrigger value="members" className="gap-1.5">
            <Users className="size-3.5" />
            <span className="hidden sm:inline">Members</span>
          </TabsTrigger>
        </TabsList>

        {/* EXPENSES TAB */}
        <TabsContent value="expenses" className="space-y-4 mt-4">
          <AddExpenseDialog
            groupId={groupId}
            members={members}
            user={user}
            sym={sym}
            onSuccess={loadAll}
          />
          {expenses.length === 0 ? (
            <Card className="border-dashed">
              <CardContent className="flex flex-col items-center py-12 text-center">
                <Receipt className="size-10 text-muted-foreground mb-3" />
                <p className="font-medium">No expenses yet</p>
                <p className="text-sm text-muted-foreground">
                  Add your first expense to start tracking
                </p>
              </CardContent>
            </Card>
          ) : (
            <div className="space-y-2">
              {expenses.map((exp) => (
                <Card key={exp.id}>
                  <CardContent className="flex items-center justify-between py-4">
                    <div className="flex items-center gap-3 min-w-0">
                      <div className="size-10 rounded-lg bg-primary/10 flex items-center justify-center shrink-0">
                        <Receipt className="size-5 text-primary" />
                      </div>
                      <div className="min-w-0">
                        <p className="font-medium truncate">{exp.description}</p>
                        <p className="text-sm text-muted-foreground">
                          {memberName(members, exp.payerId)} paid ·{" "}
                          {format(new Date(exp.createdAt), "MMM d")} ·{" "}
                          <span className="lowercase">{exp.splitType}</span>
                        </p>
                      </div>
                    </div>
                    <div className="flex items-center gap-3 shrink-0">
                      <span className="font-semibold">
                        {sym}{exp.amount.toFixed(2)}
                      </span>
                      <Button
                        variant="ghost"
                        size="icon"
                        className="size-8 text-muted-foreground hover:text-destructive"
                        onClick={async () => {
                          try {
                            await api.expenses.delete(groupId, exp.id);
                            toast.success("Expense deleted");
                            loadAll();
                          } catch {
                            toast.error("Failed to delete");
                          }
                        }}
                      >
                        <Trash2 className="size-4" />
                      </Button>
                    </div>
                  </CardContent>
                </Card>
              ))}
            </div>
          )}
        </TabsContent>

        {/* BALANCES TAB */}
        <TabsContent value="balances" className="space-y-4 mt-4">
          {balances.length === 0 ? (
            <Card className="border-dashed">
              <CardContent className="flex flex-col items-center py-12 text-center">
                <ArrowRightLeft className="size-10 text-muted-foreground mb-3" />
                <p className="font-medium">All settled up!</p>
                <p className="text-sm text-muted-foreground">
                  No outstanding balances in this group
                </p>
              </CardContent>
            </Card>
          ) : (
            <>
              <div className="space-y-2">
                {balances.map((b, i) => (
                  <Card key={i}>
                    <CardContent className="flex items-center justify-between py-4">
                      <div className="flex items-center gap-2">
                        <Badge variant="outline" className="font-medium">
                          {memberName(members, b.fromUserId)}
                        </Badge>
                        <ArrowRightLeft className="size-4 text-muted-foreground" />
                        <Badge variant="outline" className="font-medium">
                          {memberName(members, b.toUserId)}
                        </Badge>
                      </div>
                      <span className="font-semibold text-destructive">
                        {sym}{b.amount.toFixed(2)}
                      </span>
                    </CardContent>
                  </Card>
                ))}
              </div>
              {optimized && optimized.transfers.length > 0 && (
                <Card className="border-primary/30 bg-primary/5">
                  <CardHeader className="pb-3">
                    <div className="flex items-center gap-2">
                      <Zap className="size-5 text-primary" />
                      <CardTitle className="text-base">Optimized Settlement Plan</CardTitle>
                      <Badge className="ml-auto">
                        {optimized.savings} fewer transfers
                      </Badge>
                    </div>
                    <p className="text-sm text-muted-foreground">
                      {optimized.originalTransferCount} → {optimized.optimizedTransferCount} transfers
                      · Solver: {optimized.solver} ({optimized.solveTimeMs}ms)
                    </p>
                  </CardHeader>
                  <CardContent className="space-y-2">
                    {optimized.transfers.map((t, i) => (
                      <div key={i} className="flex items-center justify-between text-sm">
                        <div className="flex items-center gap-2">
                          <span className="font-medium">
                            {memberName(members, t.from)}
                          </span>
                          <ArrowRightLeft className="size-3.5 text-primary" />
                          <span className="font-medium">
                            {memberName(members, t.to)}
                          </span>
                        </div>
                        <span className="font-semibold">{sym}{t.amount.toFixed(2)}</span>
                      </div>
                    ))}
                  </CardContent>
                </Card>
              )}
            </>
          )}
        </TabsContent>

        {/* SETTLEMENTS TAB */}
        <TabsContent value="settlements" className="space-y-4 mt-4">
          <CreateSettlementDialog
            groupId={groupId}
            balances={balances}
            members={members}
            user={user}
            sym={sym}
            onSuccess={loadAll}
          />
          {settlements.length === 0 ? (
            <Card className="border-dashed">
              <CardContent className="flex flex-col items-center py-12 text-center">
                <Check className="size-10 text-muted-foreground mb-3" />
                <p className="font-medium">No settlements yet</p>
                <p className="text-sm text-muted-foreground">
                  Request a settlement when someone owes you
                </p>
              </CardContent>
            </Card>
          ) : (
            <div className="space-y-2">
              {settlements.map((s) => (
                <SettlementCard
                  key={s.id}
                  settlement={s}
                  members={members}
                  user={user}
                  sym={sym}
                  onAction={loadAll}
                />
              ))}
            </div>
          )}
        </TabsContent>

        {/* MEMBERS TAB */}
        <TabsContent value="members" className="space-y-4 mt-4">
          <AddMemberDialog groupId={groupId} user={user} onSuccess={loadAll} />
          <div className="space-y-2">
            {members.map((m) => (
              <Card key={m.userId}>
                <CardContent className="flex items-center justify-between py-4">
                  <div className="flex items-center gap-3">
                    <div className="size-9 rounded-full bg-primary/10 flex items-center justify-center text-sm font-semibold text-primary">
                      {m.displayName.charAt(0).toUpperCase()}
                    </div>
                    <div>
                      <p className="font-medium">{m.displayName}</p>
                      <p className="text-xs text-muted-foreground font-mono">
                        {m.userId.slice(0, 8)}...
                      </p>
                    </div>
                  </div>
                  {m.userId === user?.id && (
                    <Badge variant="secondary">You</Badge>
                  )}
                </CardContent>
              </Card>
            ))}
          </div>
        </TabsContent>
      </Tabs>
    </div>
  );
}

/* ---------- Add Expense Dialog ---------- */

function AddExpenseDialog({
  groupId, members, user, sym, onSuccess,
}: {
  groupId: string;
  members: Member[];
  user: { id: string; displayName: string } | null;
  sym: string;
  onSuccess: () => void;
}) {
  const [open, setOpen] = useState(false);
  const [desc, setDesc] = useState("");
  const [amount, setAmount] = useState("");
  const [splitType, setSplitType] = useState<SplitType>("EQUAL");
  const [payerId, setPayerId] = useState(user?.id || "");
  const [participants, setParticipants] = useState<string[]>([]);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (open) {
      const isMember = members.some((m) => m.userId === user?.id);
      setPayerId(isMember ? user!.id : members[0]?.userId || "");
      setParticipants(members.map((m) => m.userId));
    }
  }, [open, user?.id, members]);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!amount || !desc.trim() || participants.length < 2) return;
    setSubmitting(true);
    try {
      const data: AddExpenseRequest = {
        payerId,
        amount: parseFloat(amount),
        description: desc.trim(),
        splitType,
        participantIds: participants,
      };
      await api.expenses.add(groupId, data);
      setOpen(false);
      setDesc("");
      setAmount("");
      toast.success("Expense added");
      onSuccess();
    } catch {
      toast.error("Failed to add expense");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Dialog open={open} onOpenChange={setOpen}>
      <DialogTrigger asChild>
        <Button size="sm"><Plus className="size-4 mr-1" /> Add Expense</Button>
      </DialogTrigger>
      <DialogContent className="max-w-md">
        <DialogHeader>
          <DialogTitle>Add Expense</DialogTitle>
        </DialogHeader>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-2">
            <Label>Description</Label>
            <Input
              placeholder="e.g. Dinner, Groceries"
              value={desc}
              onChange={(e) => setDesc(e.target.value)}
              autoFocus
            />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label>Amount ({sym})</Label>
              <Input
                type="number"
                step="0.01"
                min="0.01"
                placeholder="0.00"
                value={amount}
                onChange={(e) => setAmount(e.target.value)}
              />
            </div>
            <div className="space-y-2">
              <Label>Split Type</Label>
              <Select value={splitType} onValueChange={(v) => setSplitType(v as SplitType)}>
                <SelectTrigger><SelectValue /></SelectTrigger>
                <SelectContent>
                  <SelectItem value="EQUAL">Equal</SelectItem>
                  <SelectItem value="PERCENTAGE">Percentage</SelectItem>
                  <SelectItem value="EXACT">Exact</SelectItem>
                  <SelectItem value="SHARES">Shares</SelectItem>
                </SelectContent>
              </Select>
            </div>
          </div>
          <div className="space-y-2">
            <Label>Paid by</Label>
            <Select value={payerId} onValueChange={setPayerId}>
              <SelectTrigger><SelectValue /></SelectTrigger>
              <SelectContent>
                {members.map((m) => (
                  <SelectItem key={m.userId} value={m.userId}>
                    {m.displayName}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
          <div className="space-y-2">
            <Label>Split between</Label>
            <div className="flex flex-wrap gap-2">
              {members.map((m) => {
                const selected = participants.includes(m.userId);
                return (
                  <button
                    key={m.userId}
                    type="button"
                    onClick={() =>
                      setParticipants((prev) =>
                        selected
                          ? prev.filter((id) => id !== m.userId)
                          : [...prev, m.userId]
                      )
                    }
                    className={`rounded-full px-3 py-1 text-sm border transition-colors ${
                      selected
                        ? "bg-primary text-primary-foreground border-primary"
                        : "bg-muted text-muted-foreground border-transparent hover:border-border"
                    }`}
                  >
                    {m.displayName}
                  </button>
                );
              })}
            </div>
          </div>
          <Separator />
          <Button type="submit" className="w-full" disabled={submitting || !desc.trim() || !amount}>
            {submitting ? "Adding..." : "Add Expense"}
          </Button>
        </form>
      </DialogContent>
    </Dialog>
  );
}

/* ---------- Create Settlement Dialog ---------- */

function CreateSettlementDialog({
  groupId, balances, members, user, sym, onSuccess,
}: {
  groupId: string;
  balances: Balance[];
  members: Member[];
  user: { id: string } | null;
  sym: string;
  onSuccess: () => void;
}) {
  const [open, setOpen] = useState(false);
  const [toUser, setToUser] = useState("");
  const [amount, setAmount] = useState("");
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!user || !toUser || !amount) return;
    setSubmitting(true);
    try {
      await api.settlements.create(groupId, {
        fromUserId: user.id,
        toUserId: toUser,
        amount: parseFloat(amount),
      });
      setOpen(false);
      toast.success("Settlement requested");
      onSuccess();
    } catch {
      toast.error("Failed to request settlement");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Dialog open={open} onOpenChange={setOpen}>
      <DialogTrigger asChild>
        <Button size="sm" variant="outline">
          <Plus className="size-4 mr-1" /> Request Settlement
        </Button>
      </DialogTrigger>
      <DialogContent className="max-w-sm">
        <DialogHeader><DialogTitle>Request Settlement</DialogTitle></DialogHeader>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-2">
            <Label>Pay to</Label>
            <Select value={toUser} onValueChange={setToUser}>
              <SelectTrigger><SelectValue placeholder="Select member" /></SelectTrigger>
              <SelectContent>
                {members
                  .filter((m) => m.userId !== user?.id)
                  .map((m) => (
                    <SelectItem key={m.userId} value={m.userId}>
                      {m.displayName}
                    </SelectItem>
                  ))}
              </SelectContent>
            </Select>
          </div>
          <div className="space-y-2">
            <Label>Amount ({sym})</Label>
            <Input
              type="number"
              step="0.01"
              min="0.01"
              placeholder="0.00"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
            />
          </div>
          <Button type="submit" className="w-full" disabled={submitting || !toUser || !amount}>
            {submitting ? "Requesting..." : "Request Settlement"}
          </Button>
        </form>
      </DialogContent>
    </Dialog>
  );
}

/* ---------- Settlement Card ---------- */

function SettlementCard({
  settlement: s, members, user, sym, onAction,
}: {
  settlement: Settlement;
  members: Member[];
  user: { id: string } | null;
  sym: string;
  onAction: () => void;
}) {
  const statusColors: Record<string, string> = {
    PENDING: "bg-amber-100 text-amber-800 dark:bg-amber-900/30 dark:text-amber-400",
    CONFIRMED: "bg-emerald-100 text-emerald-800 dark:bg-emerald-900/30 dark:text-emerald-400",
    REJECTED: "bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400",
    EXPIRED: "bg-gray-100 text-gray-800 dark:bg-gray-900/30 dark:text-gray-400",
  };

  return (
    <Card>
      <CardContent className="py-4 space-y-3">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2 text-sm">
            <span className="font-medium">{memberName(members, s.fromUserId)}</span>
            <ArrowRightLeft className="size-3.5 text-muted-foreground" />
            <span className="font-medium">{memberName(members, s.toUserId)}</span>
          </div>
          <div className="flex items-center gap-2">
            <span className="font-semibold">{sym}{s.amount.toFixed(2)}</span>
            <span className={`text-xs px-2 py-0.5 rounded-full font-medium ${statusColors[s.status]}`}>
              {s.status}
            </span>
          </div>
        </div>
        <div className="flex items-center justify-between text-xs text-muted-foreground">
          <div className="flex items-center gap-1">
            <Clock className="size-3" />
            {format(new Date(s.createdAt), "MMM d, HH:mm")}
          </div>
          {s.status === "PENDING" && s.toUserId === user?.id && (
            <div className="flex gap-2">
              <Button
                size="sm"
                variant="outline"
                className="h-7 text-xs text-destructive"
                onClick={async () => {
                  try {
                    await api.settlements.reject(s.id, user.id);
                    toast.success("Settlement rejected");
                    onAction();
                  } catch { toast.error("Failed"); }
                }}
              >
                <X className="size-3 mr-1" /> Reject
              </Button>
              <Button
                size="sm"
                className="h-7 text-xs"
                onClick={async () => {
                  try {
                    await api.settlements.confirm(s.id, user.id);
                    toast.success("Settlement confirmed");
                    onAction();
                  } catch { toast.error("Failed"); }
                }}
              >
                <Check className="size-3 mr-1" /> Confirm
              </Button>
            </div>
          )}
        </div>
      </CardContent>
    </Card>
  );
}

/* ---------- Add Member Dialog ---------- */

function AddMemberDialog({
  groupId, user, onSuccess,
}: {
  groupId: string;
  user: { id: string } | null;
  onSuccess: () => void;
}) {
  const [open, setOpen] = useState(false);
  const [name, setName] = useState("");
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!name.trim()) return;
    setSubmitting(true);
    const userId = crypto.randomUUID?.() ||
      "xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx".replace(/[xy]/g, (c) => {
        const r = (Math.random() * 16) | 0;
        return (c === "x" ? r : (r & 0x3) | 0x8).toString(16);
      });
    try {
      await api.members.add(groupId, userId, name.trim());
      setOpen(false);
      setName("");
      toast.success("Member added");
      onSuccess();
    } catch {
      toast.error("Failed to add member");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Dialog open={open} onOpenChange={setOpen}>
      <DialogTrigger asChild>
        <Button size="sm"><UserPlus className="size-4 mr-1" /> Add Member</Button>
      </DialogTrigger>
      <DialogContent className="max-w-sm">
        <DialogHeader><DialogTitle>Add Member</DialogTitle></DialogHeader>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-2">
            <Label>Name</Label>
            <Input
              placeholder="Member name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              autoFocus
            />
          </div>
          <Button type="submit" className="w-full" disabled={submitting || !name.trim()}>
            {submitting ? "Adding..." : "Add Member"}
          </Button>
        </form>
      </DialogContent>
    </Dialog>
  );
}
