import type { TestOrder, OrderTarget, OrderPreview, OrderSubmission, OrderVerificationResult } from '../types';
import { clearStoredAuth, getStoredToken } from '../auth/AuthContext';
import type { ExecutionReport, Integration, Scenario, ScenarioRun, ScenarioRunSummary, Step } from '../types';

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? '/api';

export class ApiRequestError extends Error {
  readonly fieldErrors: Record<string, string>;
  readonly requestId?: string;

  constructor(message: string, fieldErrors: Record<string, string> = {}, requestId?: string) {
    super(message);
    this.name = 'ApiRequestError';
    this.fieldErrors = fieldErrors;
    this.requestId = requestId;
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const token = getStoredToken();
  const response = await fetch(`${API_BASE}${path}`, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...init?.headers,
    },
  });

  if (response.status === 401) {
    clearStoredAuth();
    window.location.href = '/login';
    throw new Error('Session expired — please log in again');
  }

  if (!response.ok) {
    const body = await response.json().catch(() => null);
    throw new ApiRequestError(body?.message ?? `Request failed with status ${response.status}`, body?.fieldErrors ?? {}, body?.requestId);
  }

  if (response.status === 204) {
    return undefined as T;
  }
  return response.json() as Promise<T>;
}

export const authApi = {
  login: (jpid: string, password: string) =>
    request<{ token: string; jpid: string }>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ jpid, password }),
    }),
};

export const scenariosApi = {
  list: () => request<Scenario[]>('/scenarios'),
  get: (id: string) => request<Scenario>(`/scenarios/${id}`),
  create: (data: Pick<Scenario, 'name' | 'description'>) =>
    request<Scenario>('/scenarios', { method: 'POST', body: JSON.stringify(data) }),
  update: (id: string, data: Pick<Scenario, 'name' | 'description'>) =>
    request<Scenario>(`/scenarios/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  remove: (id: string) => request<void>(`/scenarios/${id}`, { method: 'DELETE' }),
};

export const stepsApi = {
  listForScenario: (scenarioId: string) =>
    request<Step[]>(`/scenarios/${scenarioId}/steps`),
  create: (scenarioId: string, data: Partial<Step>) =>
    request<Step>(`/scenarios/${scenarioId}/steps`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  update: (id: string, data: Partial<Step>) =>
    request<Step>(`/steps/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  remove: (id: string) => request<void>(`/steps/${id}`, { method: 'DELETE' }),
  run: (id: string) => request<ExecutionReport>(`/steps/${id}/run`, { method: 'POST' }),
};

export const scenarioRunsApi = {
  start: (scenarioId: string) => request<ScenarioRun>(`/scenarios/${scenarioId}/runs`, { method: 'POST' }),
  recent: (limit = 25) => request<ScenarioRunSummary[]>(`/scenario-runs?limit=${limit}`),
  get: (runId: string) => request<ScenarioRun>(`/scenario-runs/${runId}`),
};

export const integrationsApi = {
  list: () => request<Integration[]>('/integrations'),
  update: (id: string, data: { name: string; secret?: string }) =>
    request<Integration>(`/integrations/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  adapt: (id: string, payload: unknown) =>
    request<unknown>(`/integrations/${id}/adapt`, { method: 'POST', body: JSON.stringify(payload) }),
  create: (data: { name: string; secret?: string }) =>
    request<Integration>('/integrations', { method: 'POST', body: JSON.stringify(data) }),
  remove: (id: string) => request<void>(`/integrations/${id}`, { method: 'DELETE' }),
};

export const ordersApi = {
  targets: () => request<OrderTarget[]>('/orders/targets'),
  generate: () => request<TestOrder>('/orders/generate', { method: 'POST' }),
  preview: (targetId: string, order: TestOrder) => request<OrderPreview>('/orders/preview', { method: 'POST', body: JSON.stringify({ targetId, order }) }),
  send: (targetId: string, order: TestOrder) => request<OrderSubmission>('/orders/send', { method: 'POST', body: JSON.stringify({ targetId, order }) }),
  verify: (targetId: string, mailNo: string) => request<OrderVerificationResult>('/orders/verify', {
    method: 'POST', body: JSON.stringify({ targetId, mailNo }),
  }),
};
