import type {
  Group, Member, Expense, Balance, Settlement,
  OptimizationResult, Notification, NotificationPreference,
  CreateGroupRequest, AddExpenseRequest, CreateSettlementRequest,
} from "./types";

const BASE = typeof window !== "undefined" ? "" : "http://localhost:3000";

async function request<T>(url: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`${BASE}${url}`, {
    ...init,
    headers: { "Content-Type": "application/json", ...init?.headers },
  });
  if (!res.ok) {
    const text = await res.text().catch(() => "");
    throw new Error(text || `${res.status} ${res.statusText}`);
  }
  if (res.status === 204) return undefined as T;
  return res.json();
}

export const api = {
  groups: {
    list: () => request<Group[]>("/api/groups"),
    get: (id: string) => request<Group>(`/api/groups/${id}`),
    create: (data: CreateGroupRequest) =>
      request<Group>("/api/groups", { method: "POST", body: JSON.stringify(data) }),
  },
  members: {
    list: (groupId: string) => request<Member[]>(`/api/groups/${groupId}/members`),
    add: (groupId: string, userId: string, displayName: string) =>
      request<Member>(`/api/groups/${groupId}/members`, {
        method: "POST",
        body: JSON.stringify({ userId, displayName }),
      }),
    remove: (groupId: string, userId: string) =>
      request<void>(`/api/groups/${groupId}/members/${userId}`, { method: "DELETE" }),
  },
  expenses: {
    list: (groupId: string, page = 0, size = 20) =>
      request<{ content: Expense[] }>(`/api/groups/${groupId}/expenses?page=${page}&size=${size}`),
    add: (groupId: string, data: AddExpenseRequest) =>
      request<Expense>(`/api/groups/${groupId}/expenses`, {
        method: "POST",
        body: JSON.stringify(data),
      }),
    delete: (groupId: string, expenseId: string) =>
      request<void>(`/api/groups/${groupId}/expenses/${expenseId}`, { method: "DELETE" }),
  },
  balances: {
    list: (groupId: string) => request<Balance[]>(`/api/groups/${groupId}/balances`),
    optimized: (groupId: string) => request<OptimizationResult>(`/api/groups/${groupId}/balances/optimized`),
  },
  settlements: {
    list: (groupId: string) => request<Settlement[]>(`/api/groups/${groupId}/settlements`),
    get: (id: string) => request<Settlement>(`/api/settlements/${id}`),
    create: (groupId: string, data: CreateSettlementRequest) =>
      request<Settlement>(`/api/groups/${groupId}/settlements`, {
        method: "POST",
        body: JSON.stringify(data),
      }),
    confirm: (id: string, userId: string) =>
      request<Settlement>(`/api/settlements/${id}/confirm?userId=${userId}`, { method: "POST" }),
    reject: (id: string, userId: string) =>
      request<Settlement>(`/api/settlements/${id}/reject?userId=${userId}`, { method: "POST" }),
  },
  notifications: {
    list: (userId: string, page = 0, size = 20) =>
      request<{ content: Notification[] }>(`/api/notifications/${userId}?page=${page}&size=${size}`),
    markRead: (id: number) =>
      request<void>(`/api/notifications/${id}/read`, { method: "POST" }),
    getPreferences: (userId: string) =>
      request<NotificationPreference>(`/api/notifications/${userId}/preferences`),
    updatePreferences: (userId: string, prefs: Partial<NotificationPreference>) =>
      request<NotificationPreference>(`/api/notifications/${userId}/preferences`, {
        method: "PUT",
        body: JSON.stringify(prefs),
      }),
  },
};
