"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useStore } from "@/lib/store";
import { UserGate } from "@/components/user-gate";
import { Button } from "@/components/ui/button";
import { Avatar, AvatarFallback } from "@/components/ui/avatar";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { Wallet, LayoutDashboard, Bell, LogOut, Moon, Sun } from "lucide-react";
import { useTheme } from "next-themes";

function DashboardShell({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();
  const user = useStore((s) => s.user);
  const logout = useStore((s) => s.logout);
  const { theme, setTheme } = useTheme();

  const nav = [
    { href: "/dashboard", label: "Dashboard", icon: LayoutDashboard },
    { href: "/dashboard/notifications", label: "Notifications", icon: Bell },
  ];

  return (
    <div className="min-h-screen flex flex-col">
      <header className="sticky top-0 z-50 border-b bg-background/80 backdrop-blur-lg">
        <div className="mx-auto flex h-14 max-w-6xl items-center justify-between px-4">
          <div className="flex items-center gap-6">
            <Link href="/dashboard" className="flex items-center gap-2 font-bold text-lg">
              <div className="size-7 rounded-lg bg-primary flex items-center justify-center">
                <Wallet className="size-3.5 text-primary-foreground" />
              </div>
              FairShare
            </Link>
            <nav className="hidden sm:flex items-center gap-1">
              {nav.map((n) => (
                <Link key={n.href} href={n.href}>
                  <Button
                    variant={pathname === n.href ? "secondary" : "ghost"}
                    size="sm"
                    className="gap-1.5"
                  >
                    <n.icon className="size-4" />
                    {n.label}
                  </Button>
                </Link>
              ))}
            </nav>
          </div>
          <div className="flex items-center gap-2">
            <Button
              variant="ghost"
              size="icon"
              className="size-8"
              onClick={() => setTheme(theme === "dark" ? "light" : "dark")}
            >
              <Sun className="size-4 dark:hidden" />
              <Moon className="size-4 hidden dark:block" />
            </Button>
            <DropdownMenu>
              <DropdownMenuTrigger asChild>
                <div role="button" tabIndex={0} className="flex items-center gap-2 rounded-full p-1 hover:bg-muted transition-colors cursor-pointer">
                  <Avatar className="size-7">
                    <AvatarFallback className={`${user?.avatar} text-white text-xs`}>
                      {user?.displayName.charAt(0).toUpperCase()}
                    </AvatarFallback>
                  </Avatar>
                  <span className="text-sm font-medium pr-2 hidden sm:block">
                    {user?.displayName}
                  </span>
                </div>
              </DropdownMenuTrigger>
              <DropdownMenuContent align="end">
                <div className="px-2 py-1.5 text-sm text-muted-foreground">
                  {user?.displayName}
                </div>
                <DropdownMenuSeparator />
                <DropdownMenuItem onClick={logout} className="text-destructive">
                  <LogOut className="size-4 mr-2" />
                  Log out
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
          </div>
        </div>
      </header>
      <main className="flex-1">
        <div className="mx-auto max-w-6xl px-4 py-6">{children}</div>
      </main>
    </div>
  );
}

export default function DashboardLayout({ children }: { children: React.ReactNode }) {
  return (
    <UserGate>
      <DashboardShell>{children}</DashboardShell>
    </UserGate>
  );
}
