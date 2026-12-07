import { Activity, CheckCircle2, CircleX, Clock3, Play, RefreshCw } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { scenarioRunsApi, scenariosApi } from '../api/client';
import ExecutionResultPanel from '../components/ExecutionResultPanel';
import Badge from '../components/ui/Badge';
import Button from '../components/ui/Button';
import EmptyState from '../components/ui/EmptyState';
import { SkeletonList } from '../components/ui/Skeleton';
import { useToast } from '../components/ui/ToastProvider';
import type { RunOutcome, Scenario, ScenarioRun, ScenarioRunSummary } from '../types';

const outcomeLabel: Record<RunOutcome, string> = {
  PASSED: 'Passed',
  FAILED: 'Failed',
  NOT_RUN: 'Not run',
  SKIPPED: 'Skipped',
};

const outcomeTone = (outcome: RunOutcome): 'success' | 'danger' | 'neutral' => {
  if (outcome === 'PASSED') return 'success';
  if (outcome === 'FAILED') return 'danger';
  return 'neutral';
};

function formatDate(value?: string | null) {
  if (!value) return '—';
  return new Date(value).toLocaleString();
}

function OutcomeCard({ title, outcome, detail }: { title: string; outcome: RunOutcome; detail: string }) {
  const Icon = outcome === 'PASSED' ? CheckCircle2 : outcome === 'FAILED' ? CircleX : Clock3;
  const color = outcome === 'PASSED' ? 'text-success-700' : outcome === 'FAILED' ? 'text-danger-700' : 'text-slate-500';
  return (
    <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
      <div className="flex items-start justify-between gap-3">
        <div>
          <p className="text-xs font-semibold uppercase tracking-wide text-slate-500">{title}</p>
          <div className={`mt-2 flex items-center gap-2 text-lg font-semibold ${color}`}>
            <Icon size={19} /> {outcomeLabel[outcome]}
          </div>
          <p className="mt-1 text-sm text-slate-500">{detail}</p>
        </div>
        <Badge tone={outcomeTone(outcome)}>{outcomeLabel[outcome]}</Badge>
      </div>
    </section>
  );
}

export default function RunsPage() {
  const { notify } = useToast();
  const [searchParams, setSearchParams] = useSearchParams();
  const initialScenarioId = searchParams.get('scenarioId') ?? '';
  const [scenarios, setScenarios] = useState<Scenario[]>([]);
  const [scenarioId, setScenarioId] = useState(initialScenarioId);
  const [history, setHistory] = useState<ScenarioRunSummary[]>([]);
  const [historyQuery, setHistoryQuery] = useState('');
  const [historyStatus, setHistoryStatus] = useState<'ALL' | 'PASSED' | 'FAILED' | 'RUNNING'>('ALL');
  const [run, setRun] = useState<ScenarioRun | null>(null);
  const [loading, setLoading] = useState(true);
  const [starting, setStarting] = useState(false);
  const [historyLoading, setHistoryLoading] = useState(false);

  const selectedScenario = useMemo(
    () => scenarios.find((scenario) => scenario.id === scenarioId),
    [scenarios, scenarioId],
  );
  const visibleHistory = useMemo(() => {
    const query = historyQuery.trim().toLowerCase();
    return history.filter((item) =>
      (historyStatus === 'ALL' || item.status === historyStatus)
      && (!query || item.scenarioName.toLowerCase().includes(query)),
    );
  }, [history, historyQuery, historyStatus]);

  useEffect(() => {
    void loadPage();
  }, []);

  async function loadPage() {
    setLoading(true);
    try {
      const [scenarioList, runList] = await Promise.all([scenariosApi.list(), scenarioRunsApi.recent()]);
      setScenarios(scenarioList);
      setHistory(runList);
      const initial = initialScenarioId || runList[0]?.scenarioId || scenarioList[0]?.id || '';
      setScenarioId(initial);
      if (initial) setSearchParams({ scenarioId: initial }, { replace: true });
      const initialRun = runList.find((item) => item.scenarioId === initial);
      if (initialRun) setRun(await scenarioRunsApi.get(initialRun.id));
    } catch (err) {
      notify('error', err instanceof Error ? err.message : 'Could not load scenario runs');
    } finally {
      setLoading(false);
    }
  }

  async function refreshHistory() {
    setHistoryLoading(true);
    try {
      setHistory(await scenarioRunsApi.recent());
    } catch (err) {
      notify('error', err instanceof Error ? err.message : 'Could not refresh run history');
    } finally {
      setHistoryLoading(false);
    }
  }

  async function startRun(e: React.FormEvent) {
    e.preventDefault();
    if (!scenarioId) return;
    setStarting(true);
    setRun(null);
    try {
      const started = await scenarioRunsApi.start(scenarioId);
      setRun(started);
      await refreshHistory();
    } catch (err) {
      notify('error', err instanceof Error ? err.message : 'Could not run scenario');
    } finally {
      setStarting(false);
    }
  }

  async function openRun(item: ScenarioRunSummary) {
    setScenarioId(item.scenarioId);
    setSearchParams({ scenarioId: item.scenarioId }, { replace: true });
    setRun(null);
    try {
      setRun(await scenarioRunsApi.get(item.id));
    } catch (err) {
      notify('error', err instanceof Error ? err.message : 'Could not load run details');
    }
  }

  if (loading) return <SkeletonList rows={4} />;

  return (
    <div className="space-y-7">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-[18px] font-bold text-slate-900">Scenario runs</h1>
          <p className="mt-1 text-sm text-slate-500">Run a scenario and review request execution and validation as separate outcomes.</p>
        </div>
        <Button variant="secondary" icon={<RefreshCw size={15} />} loading={historyLoading} onClick={refreshHistory}>
          Refresh history
        </Button>
      </div>

      <form onSubmit={startRun} className="flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-4 shadow-sm sm:flex-row sm:items-end">
        <label className="flex-1 text-xs font-medium text-slate-600">
          Scenario to run
          <select
            value={scenarioId}
            onChange={(e) => {
              const nextScenarioId = e.target.value;
              setScenarioId(nextScenarioId);
              setSearchParams(nextScenarioId ? { scenarioId: nextScenarioId } : {}, { replace: true });
            }}
            className="mt-1 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-800 focus:border-brand-500 focus:outline-none focus:ring-1 focus:ring-brand-500"
            required
          >
            <option value="" disabled>Select a scenario</option>
            {scenarios.map((scenario) => <option key={scenario.id} value={scenario.id}>{scenario.name}</option>)}
          </select>
        </label>
        <Button type="submit" variant="primary" icon={<Play size={15} />} loading={starting} disabled={!scenarioId || scenarios.length === 0}>
          Run scenario
        </Button>
      </form>

      {starting && (
        <div role="status" className="flex items-center gap-2 rounded-lg border border-brand-100 bg-brand-50 px-4 py-3 text-sm text-brand-700">
          <Activity size={16} className="animate-pulse" /> Running {selectedScenario?.name ?? 'scenario'}… active steps execute in order.
        </div>
      )}

      {run ? (
        <section className="space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <p className="text-xs font-semibold uppercase tracking-wide text-slate-500">Run result</p>
              <h2 className="mt-1 text-base font-semibold text-slate-900">{run.scenarioName}</h2>
              <p className="mt-1 text-xs text-slate-500">Started {formatDate(run.startedAt)} · {run.durationMs} ms</p>
            </div>
            <Badge tone={run.status === 'PASSED' ? 'success' : 'danger'}>{run.status === 'PASSED' ? 'Scenario passed' : 'Scenario failed'}</Badge>
          </div>

          <div className="grid gap-4 lg:grid-cols-2">
            <OutcomeCard
              title="HTTP execution"
              outcome={run.executionOutcome}
              detail={`${run.executedSteps} of ${run.activeSteps} active steps completed${run.skippedSteps ? ` · ${run.skippedSteps} skipped` : ''}`}
            />
            <OutcomeCard
              title="Validation checks"
              outcome={run.validationOutcome}
              detail={run.totalRules > 0 ? `${run.passedRules} of ${run.totalRules} rules passed` : 'No validation rules ran'}
            />
          </div>

          <div className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
            <div className="border-b border-slate-200 px-4 py-3">
              <h3 className="text-sm font-semibold text-slate-800">Step results</h3>
              <p className="mt-0.5 text-xs text-slate-500">Steps run in order. The scenario stops after a request cannot execute.</p>
            </div>
            <div className="divide-y divide-slate-200">
              {run.steps.map((step, index) => (
                <div key={`${step.stepId}-${index}`} className="p-4">
                  <div className="mb-2 flex flex-wrap items-center justify-between gap-2">
                    <div className="flex items-center gap-2">
                      <span className="flex h-6 w-6 items-center justify-center rounded-full bg-slate-100 text-xs font-semibold text-slate-600">{index + 1}</span>
                      <span className="text-sm font-medium text-slate-800">{step.stepName}</span>
                    </div>
                    <div className="flex items-center gap-2">
                      <Badge tone={outcomeTone(step.executionOutcome)}>Request {outcomeLabel[step.executionOutcome].toLowerCase()}</Badge>
                      <Badge tone={outcomeTone(step.validationOutcome)}>Checks {outcomeLabel[step.validationOutcome].toLowerCase()}</Badge>
                    </div>
                  </div>
                  {step.report ? (
                    <ExecutionResultPanel report={step.report} />
                  ) : (
                    <p className="ml-8 rounded-lg bg-slate-50 px-3 py-2 text-xs text-slate-500">
                      {step.executionOutcome === 'SKIPPED' ? 'Not run: inactive step or an earlier request failed.' : 'No execution result was recorded.'}
                    </p>
                  )}
                </div>
              ))}
            </div>
          </div>
        </section>
      ) : scenarios.length === 0 ? (
        <EmptyState icon={Activity} title="No scenarios to run" description="Create a scenario and add at least one active step first." />
      ) : (
        <div className="rounded-xl border border-dashed border-slate-300 bg-white px-5 py-8 text-center text-sm text-slate-500">
          Choose a scenario above to start a run, or select a previous run from the history below.
        </div>
      )}

      <section className="space-y-3">
        <div className="flex flex-wrap items-end justify-between gap-3">
          <div>
            <h2 className="text-sm font-semibold text-slate-800">Recent runs</h2>
            <p className="mt-1 text-xs text-slate-500">Saved run history, newest first.</p>
          </div>
          <div className="flex flex-wrap items-center gap-2">
            <input
              type="search"
              value={historyQuery}
              onChange={(event) => setHistoryQuery(event.target.value)}
              placeholder="Filter by scenario"
              aria-label="Filter run history by scenario"
              className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-xs text-slate-700 outline-none focus:border-brand-500 focus:ring-1 focus:ring-brand-500"
            />
            <select
              value={historyStatus}
              onChange={(event) => setHistoryStatus(event.target.value as typeof historyStatus)}
              aria-label="Filter run history by status"
              className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-xs text-slate-700 outline-none focus:border-brand-500 focus:ring-1 focus:ring-brand-500"
            >
              <option value="ALL">All statuses</option>
              <option value="PASSED">Passed</option>
              <option value="FAILED">Failed</option>
              <option value="RUNNING">Running</option>
            </select>
            <span className="text-xs text-slate-500">{visibleHistory.length} of {history.length}</span>
          </div>
        </div>
        {history.length === 0 ? (
          <div className="rounded-xl border border-slate-200 bg-white px-4 py-6 text-sm text-slate-500">No runs yet. Your results will appear here after the first scenario run.</div>
        ) : visibleHistory.length === 0 ? (
          <div className="rounded-xl border border-slate-200 bg-white px-4 py-6 text-sm text-slate-500">No saved runs match these filters.</div>
        ) : (
          <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-sm">
            <table className="w-full min-w-[760px] text-left text-sm">
              <thead className="bg-slate-50 text-xs text-slate-500">
                <tr>
                  <th className="px-4 py-3 font-semibold">Scenario</th>
                  <th className="px-4 py-3 font-semibold">Started</th>
                  <th className="px-4 py-3 font-semibold">Run</th>
                  <th className="px-4 py-3 font-semibold">HTTP</th>
                  <th className="px-4 py-3 font-semibold">Validation</th>
                  <th className="px-4 py-3 text-right font-semibold">Duration</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {visibleHistory.map((item) => (
                  <tr key={item.id} className={`hover:bg-slate-50 ${run?.id === item.id ? 'bg-brand-50/60' : ''}`}>
                    <td className="px-4 py-3 font-medium text-slate-800">
                      <button type="button" className="text-left hover:text-brand-700 focus-visible:rounded focus-visible:outline focus-visible:outline-2 focus-visible:outline-brand-600" onClick={() => void openRun(item)}>
                        {item.scenarioName}
                      </button>
                    </td>
                    <td className="px-4 py-3 text-xs text-slate-500">{formatDate(item.startedAt)}</td>
                    <td className="px-4 py-3"><Badge tone={item.status === 'PASSED' ? 'success' : item.status === 'RUNNING' ? 'neutral' : 'danger'}>{item.status}</Badge></td>
                    <td className="px-4 py-3"><Badge tone={outcomeTone(item.executionOutcome)}>{outcomeLabel[item.executionOutcome]}</Badge></td>
                    <td className="px-4 py-3"><Badge tone={outcomeTone(item.validationOutcome)}>{outcomeLabel[item.validationOutcome]}{item.totalRules ? ` · ${item.passedRules}/${item.totalRules}` : ''}</Badge></td>
                    <td className="px-4 py-3 text-right text-xs text-slate-500">{item.durationMs} ms</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
