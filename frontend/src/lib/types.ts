export interface Group {
  id: string;
  name: string;
  currency: string;
  createdBy: string;
  createdAt: string;
}

export interface Member {
  groupId: string;
  userId: string;
  displayName: string;
}

export interface Expense {
  id: string;
  groupId: string;
  payerId: string;
  amount: number;
  description: string;
  splitType: SplitType;
  category: string | null;
  createdAt: string;
  shares: ExpenseShare[];
}

export interface ExpenseShare {
  expenseId: string;
  userId: string;
  shareAmount: number;
}

export type SplitType = "EQUAL" | "PERCENTAGE" | "EXACT" | "SHARES";

export interface Balance {
  fromUserId: string;
  toUserId: string;
  amount: number;
}

export interface Settlement {
  id: string;
  groupId: string;
  fromUserId: string;
  toUserId: string;
  amount: number;
  status: SettlementStatus;
  createdAt: string;
  confirmedAt: string | null;
  rejectedAt: string | null;
  expiresAt: string;
}

export type SettlementStatus = "PENDING" | "CONFIRMED" | "REJECTED" | "EXPIRED";

export interface OptimizationResult {
  originalTransferCount: number;
  optimizedTransferCount: number;
  savings: string;
  transfers: Transfer[];
  solveTimeMs: number;
  solver: string;
}

export interface Transfer {
  from: string;
  to: string;
  amount: number;
}

export interface Notification {
  id: number;
  userId: string;
  type: string;
  title: string;
  body: string;
  read: boolean;
  createdAt: string;
}

export interface NotificationPreference {
  userId: string;
  expenseAdded: boolean;
  settlementRequests: boolean;
  reminders: boolean;
}

export interface UserProfile {
  id: string;
  displayName: string;
  avatar: string;
}

export interface CreateGroupRequest {
  name: string;
  currency: string;
  createdBy: string;
  createdByDisplayName: string;
}

export interface AddExpenseRequest {
  payerId: string;
  amount: number;
  description: string;
  splitType: SplitType;
  participantIds: string[];
  customShares?: Record<string, number>;
  category?: string;
}

export interface CreateSettlementRequest {
  fromUserId: string;
  toUserId: string;
  amount: number;
}
