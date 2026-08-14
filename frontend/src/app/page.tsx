import Link from "next/link";
import {
  ArrowRight, Wallet, Users, Zap, Shield, BarChart3, Bell,
} from "lucide-react";
import { Button } from "@/components/ui/button";

const features = [
  {
    icon: Users,
    title: "Group Expenses",
    desc: "Create groups, add expenses, and split them equally, by percentage, exact amounts, or shares.",
  },
  {
    icon: Zap,
    title: "Smart Optimization",
    desc: "OR-Tools CP-SAT solver reduces settlement transfers to the mathematical minimum.",
  },
  {
    icon: Shield,
    title: "Reliable Saga",
    desc: "Choreography saga with transactional outbox ensures no payment is lost or double-applied.",
  },
  {
    icon: BarChart3,
    title: "Live Balances",
    desc: "Directed pairwise balances update in real time with every expense and settlement.",
  },
  {
    icon: Bell,
    title: "Notifications",
    desc: "Event-driven alerts with configurable preferences and automatic settlement reminders.",
  },
  {
    icon: Wallet,
    title: "Settlement Flow",
    desc: "Request, confirm, or reject settlements with full state tracking and expiry handling.",
  },
];

const techStack = [
  "Java 21", "Spring Boot 3.3", "Apache Kafka", "PostgreSQL 16",
  "Redis 7", "OR-Tools", "Next.js", "Tailwind CSS", "Docker",
];

export default function LandingPage() {
  return (
    <div className="flex flex-col min-h-screen">
      {/* Navbar */}
      <header className="sticky top-0 z-50 border-b bg-background/80 backdrop-blur-lg">
        <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-4">
          <Link href="/" className="flex items-center gap-2 font-bold text-xl">
            <div className="size-8 rounded-lg bg-primary flex items-center justify-center">
              <Wallet className="size-4 text-primary-foreground" />
            </div>
            FairShare
          </Link>
          <nav className="hidden md:flex items-center gap-6 text-sm text-muted-foreground">
            <a href="#features" className="hover:text-foreground transition-colors">Features</a>
            <a href="#how-it-works" className="hover:text-foreground transition-colors">How It Works</a>
            <a href="#tech" className="hover:text-foreground transition-colors">Tech Stack</a>
          </nav>
          <Link href="/dashboard">
            <Button>
              Open App <ArrowRight className="ml-1 size-4" />
            </Button>
          </Link>
        </div>
      </header>

      {/* Hero */}
      <section className="relative overflow-hidden">
        <div className="absolute inset-0 -z-10 bg-[radial-gradient(ellipse_60%_50%_at_50%_-20%,var(--color-primary)/15,transparent)]" />
        <div className="mx-auto max-w-6xl px-4 py-24 md:py-36 text-center">
          <div className="inline-flex items-center gap-2 rounded-full border bg-muted/50 px-4 py-1.5 text-sm text-muted-foreground mb-6">
            <Zap className="size-3.5 text-primary" />
            Powered by constraint optimization
          </div>
          <h1 className="text-4xl md:text-6xl font-bold tracking-tight leading-[1.1] mb-6">
            Split expenses,{" "}
            <span className="text-primary">settle smart</span>
          </h1>
          <p className="mx-auto max-w-2xl text-lg md:text-xl text-muted-foreground mb-10">
            FairShare tracks group expenses, calculates who owes whom, and finds the
            <strong className="text-foreground"> minimum number of transfers</strong> to settle
            everyone up. No more messy IOUs.
          </p>
          <div className="flex flex-col sm:flex-row items-center justify-center gap-4">
            <Link href="/dashboard">
              <Button size="lg" className="text-base px-8">
                Get Started <ArrowRight className="ml-2 size-4" />
              </Button>
            </Link>
            <a
              href="https://github.com/iremkvkpnr/fairshare-settlement-platform"
              target="_blank"
              rel="noopener noreferrer"
            >
              <Button variant="outline" size="lg" className="text-base px-8">
                View on GitHub
              </Button>
            </a>
          </div>
        </div>
      </section>

      {/* Optimization showcase */}
      <section id="how-it-works" className="border-y bg-muted/30">
        <div className="mx-auto max-w-6xl px-4 py-20">
          <h2 className="text-center text-3xl font-bold mb-4">
            Fewer transfers, less hassle
          </h2>
          <p className="text-center text-muted-foreground mb-12 max-w-xl mx-auto">
            Our CP-SAT constraint solver reduces the number of payments needed to
            settle a group — often by 40% or more.
          </p>
          <div className="grid md:grid-cols-2 gap-8 max-w-4xl mx-auto">
            <div className="rounded-xl border bg-card p-6">
              <div className="text-sm font-medium text-destructive mb-3">Before — 5 transfers</div>
              <div className="space-y-2 font-mono text-sm">
                {[
                  "Ali → Ayşe   ₺50",
                  "Ali → Mehmet  ₺30",
                  "Ayşe → Mehmet ₺20",
                  "Mehmet → Zeynep ₺40",
                  "Zeynep → Ali   ₺25",
                ].map((t) => (
                  <div key={t} className="flex items-center gap-2 text-muted-foreground">
                    <div className="size-1.5 rounded-full bg-destructive/60" />
                    {t}
                  </div>
                ))}
              </div>
            </div>
            <div className="rounded-xl border bg-card p-6 ring-2 ring-primary/20">
              <div className="text-sm font-medium text-primary mb-3">After — 3 transfers (40% fewer)</div>
              <div className="space-y-2 font-mono text-sm">
                {[
                  "Ali → Ayşe   ₺30",
                  "Ali → Mehmet  ₺10",
                  "Ali → Zeynep  ₺15",
                ].map((t) => (
                  <div key={t} className="flex items-center gap-2">
                    <div className="size-1.5 rounded-full bg-primary" />
                    {t}
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Features */}
      <section id="features" className="py-20">
        <div className="mx-auto max-w-6xl px-4">
          <h2 className="text-center text-3xl font-bold mb-4">Everything you need</h2>
          <p className="text-center text-muted-foreground mb-12 max-w-xl mx-auto">
            A complete expense-splitting platform with enterprise-grade backend patterns.
          </p>
          <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-6">
            {features.map((f) => (
              <div key={f.title} className="group rounded-xl border bg-card p-6 hover:shadow-md transition-shadow">
                <div className="size-10 rounded-lg bg-primary/10 flex items-center justify-center mb-4 group-hover:bg-primary/20 transition-colors">
                  <f.icon className="size-5 text-primary" />
                </div>
                <h3 className="font-semibold mb-2">{f.title}</h3>
                <p className="text-sm text-muted-foreground">{f.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Tech stack */}
      <section id="tech" className="border-t bg-muted/30 py-16">
        <div className="mx-auto max-w-6xl px-4 text-center">
          <h2 className="text-2xl font-bold mb-8">Built with</h2>
          <div className="flex flex-wrap items-center justify-center gap-3">
            {techStack.map((t) => (
              <span key={t} className="rounded-full border bg-card px-4 py-1.5 text-sm font-medium">
                {t}
              </span>
            ))}
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="border-t py-8">
        <div className="mx-auto max-w-6xl px-4 flex flex-col sm:flex-row items-center justify-between gap-4 text-sm text-muted-foreground">
          <div className="flex items-center gap-2">
            <div className="size-6 rounded-md bg-primary flex items-center justify-center">
              <Wallet className="size-3 text-primary-foreground" />
            </div>
            FairShare
          </div>
          <p>Event-driven microservice platform for shared expenses</p>
          <a
            href="https://github.com/iremkvkpnr/fairshare-settlement-platform"
            target="_blank"
            rel="noopener noreferrer"
            className="hover:text-foreground transition-colors"
          >
            GitHub
          </a>
        </div>
      </footer>
    </div>
  );
}
