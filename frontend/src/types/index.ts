export interface Scenario {
  id: string;
  name: string;
  description: string;
  createdAt: string;
  updatedAt: string;
}

export type StepType = 'HTTP_REQUEST';

export interface HttpRequestSpec {
  method: string;
  url: string;
  integrationId?: string;
  headers: Record<string, string>;
  body?: unknown;
}

export type ValidationOperator =
  | 'EQUALS'
  | 'NOT_EQUALS'
  | 'CONTAINS'
  | 'GREATER_THAN'
  | 'LESS_THAN'
  | 'MATCHES'
  | 'NOT_EMPTY';

export interface ValidationRule {
  name: string;
  field: string;
  operator: ValidationOperator;
  expectedValue?: unknown;
}

export interface Step {
  id: string;
  scenarioId: string;
  name: string;
  description: string;
  orderIndex: number;
  active: boolean;
  type: StepType;
  request?: HttpRequestSpec;
  validationRules: ValidationRule[];
}

export interface StepResult {
  executed: boolean;
  error?: string;
  statusCode?: number;
  headers?: Record<string, string>;
  body?: unknown;
  durationMs: number;
}

export interface RuleOutcome {
  ruleName: string;
  field: string;
  passed: boolean;
  actualValue?: unknown;
  expectedValue?: unknown;
  message: string;
}

export interface ValidationOutcome {
  passed: boolean;
  passedCount: number;
  totalCount: number;
  ruleOutcomes: RuleOutcome[];
}

export interface ExecutionReport {
  stepId: string;
  stepName: string;
  result: StepResult;
  validation: ValidationOutcome;
}

export type RunOutcome = 'PASSED' | 'FAILED' | 'NOT_RUN' | 'SKIPPED';
export type ScenarioRunStatus = 'RUNNING' | 'PASSED' | 'FAILED';

export interface ScenarioRunStep {
  stepId: string;
  stepName: string;
  orderIndex: number;
  active: boolean;
  executionOutcome: RunOutcome;
  validationOutcome: RunOutcome;
  report?: ExecutionReport | null;
}

export interface ScenarioRunSummary {
  id: string;
  scenarioId: string;
  scenarioName: string;
  status: ScenarioRunStatus;
  executionOutcome: RunOutcome;
  validationOutcome: RunOutcome;
  startedAt: string;
  completedAt?: string | null;
  durationMs: number;
  totalSteps: number;
  activeSteps: number;
  executedSteps: number;
  skippedSteps: number;
  passedRules: number;
  totalRules: number;
}

export interface ScenarioRun extends ScenarioRunSummary {
  steps: ScenarioRunStep[];
}

export interface Integration {
  id: string;
  name: string;
  baseUrl: string;
  secret?: string;
  fieldMappings?: Record<string, string>;
  verifiedAt?: string;
  createdAt: string;
  updatedAt: string;
}

export interface TestOrder {
  mailNo: string; orderId: string; timestamp: number;
  buyer: { id: string; name: string; phone: string };
  address: { country: string; province: string; city: string; district: string; street: string; home: string; postCode: string };
  deliveryType: 'STATION' | 'DOOR'; transportMethod: 'AIR' | 'AUTO'; stationCode: string; weightKg: number;
  items: { sku: string; name: string; category: string; quantity: number; price: number; currency: string }[];
}
export interface OrderTarget { id: string; name: string; format: string; endpoint: string; available: boolean }
export interface OrderPreview { targetId: string; endpoint: string; payload: unknown }
export interface OrderSubmission { mailNo: string; endpoint: string; payload: unknown; response: StepResult }
export type OrderVerificationStatus = 'FOUND' | 'NOT_FOUND' | 'NOT_CONFIGURED' | 'UNSUPPORTED' | 'ERROR';
export interface OrderVerificationResult {
  mailNo: string;
  targetId: string;
  status: OrderVerificationStatus;
  checkedAt: string;
  message: string;
}
