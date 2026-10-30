import { ArrowDown, ArrowLeft, ArrowUp, ListPlus, Pencil, Play, Trash2 } from 'lucide-react';
import { Fragment, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { scenariosApi, stepsApi } from '../api/client';
import ExecutionResultPanel from '../components/ExecutionResultPanel';
import StepForm from '../components/StepForm';
import Badge from '../components/ui/Badge';
import Button from '../components/ui/Button';
import ConfirmDialog from '../components/ui/ConfirmDialog';
import EmptyState from '../components/ui/EmptyState';
import { SkeletonList } from '../components/ui/Skeleton';
import { useToast } from '../components/ui/ToastProvider';
import type { ExecutionReport, Scenario, Step } from '../types';

export default function ScenarioDetailPage() {
  const { id } = useParams<{ id: string }>();
  const scenarioId = id!;
  const { notify } = useToast();

  const [scenario, setScenario] = useState<Scenario | null>(null);
  const [steps, setSteps] = useState<Step[]>([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingStep, setEditingStep] = useState<Step | null>(null);
  const [pendingDelete, setPendingDelete] = useState<Step | null>(null);

  const [runningStepId, setRunningStepId] = useState<string | null>(null);
  const [reports, setReports] = useState<Record<string, ExecutionReport>>({});

  useEffect(() => {
    load();
  }, [scenarioId]);

  async function load() {
    setLoading(true);
    try {
      const [scenarioData, stepsData] = await Promise.all([
        scenariosApi.get(scenarioId),
        stepsApi.listForScenario(scenarioId),
      ]);
      setScenario(scenarioData);
      setSteps(stepsData);
    } catch (err) {
      notify('error', err instanceof Error ? err.message : 'Failed to load scenario');
    } finally {
      setLoading(false);
    }
  }

  async function handleCreateStep(step: Partial<Step>) {
    const saved = editingStep
      ? await stepsApi.update(editingStep.id, step)
      : await stepsApi.create(scenarioId, step);
    setSteps((prev) => editingStep ? prev.map(item => item.id === saved.id ? saved : item).sort((a,b)=>a.orderIndex-b.orderIndex) : [...prev, saved].sort((a,b)=>a.orderIndex-b.orderIndex));
    if (editingStep) setReports(prev => { const next = { ...prev }; delete next[editingStep.id]; return next; });
    setEditingStep(null);
    setShowForm(false);
    notify('success', 'Step added');
  }

  async function moveStep(index: number, delta: number) {
    const target = index + delta;
    if (target < 0 || target >= steps.length) return;
    const reordered = [...steps];
    [reordered[index], reordered[target]] = [reordered[target], reordered[index]];
    try {
      const updated = await Promise.all(reordered.map((item, orderIndex) => stepsApi.update(item.id, { ...item, orderIndex })));
      setSteps(updated.sort((a,b)=>a.orderIndex-b.orderIndex));
      setReports({});
    } catch (err) {
      notify('error', err instanceof Error ? err.message : 'Failed to reorder steps');
      await load();
    }
  }

  async function handleConfirmDeleteStep() {
    if (!pendingDelete) return;
    try {
      await stepsApi.remove(pendingDelete.id);
      setSteps((prev) => prev.filter((s) => s.id !== pendingDelete.id));
      notify('success', 'Step deleted');
    } catch (err) {
      notify('error', err instanceof Error ? err.message : 'Failed to delete step');
    } finally {
      setPendingDelete(null);
    }
  }

  async function handleRunStep(stepId: string) {
    setRunningStepId(stepId);
    try {
      const report = await stepsApi.run(stepId);
      setReports((prev) => ({ ...prev, [stepId]: report }));
    } catch (err) {
      notify('error', err instanceof Error ? err.message : 'Failed to run step');
    } finally {
      setRunningStepId(null);
    }
  }

  if (loading) {
    return (
      <div className="space-y-6">
        <div className="h-4 w-32 animate-pulse-soft rounded bg-slate-200" />
        <div className="h-8 w-64 animate-pulse-soft rounded bg-slate-200" />
        <SkeletonList rows={2} />
      </div>
    );
  }
  if (!scenario) return <p className="text-sm text-danger-600">Scenario not found</p>;

  return (
    <div className="space-y-6">
      <Link
        to="/"
        className="inline-flex items-center gap-1.5 text-sm font-medium text-slate-500 hover:text-slate-900"
      >
        <ArrowLeft size={15} /> Back to scenarios
      </Link>

      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <h1 className="text-[18px] font-bold text-slate-900">{scenario.name}</h1>
          {scenario.description && <p className="mt-1 text-sm text-slate-500">{scenario.description}</p>}
        </div>
        <Link
          to={`/runs?scenarioId=${encodeURIComponent(scenarioId)}`}
          className="inline-flex items-center gap-2 rounded-lg bg-brand-600 px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-brand-700"
        >
          <Play size={15} /> Run scenario
        </Link>
      </div>

      <div className="flex items-center justify-between">
        <h2 className="text-sm font-semibold text-slate-800">Steps ({steps.length})</h2>
        {!showForm && (
          <Button variant="primary" icon={<ListPlus size={16} />} onClick={() => setShowForm(true)}>
            Add step
          </Button>
        )}
      </div>

      {showForm && <StepForm step={editingStep ?? undefined} onSubmit={handleCreateStep} onCancel={() => { setShowForm(false); setEditingStep(null); }} />}

      {steps.length === 0 && !showForm ? (
        <EmptyState
          icon={ListPlus}
          title="No steps yet"
          description="Add an HTTP step to start building this scenario."
        />
      ) : steps.length > 0 ? (
        <div className="overflow-hidden rounded-xl border border-gray-200 bg-white shadow-sm">
          <table className="w-full text-left text-sm">
            <thead className="text-xs text-black">
              <tr className="border-b border-gray-200 bg-[#222E3A]/[0.06]">
                <th className="w-8 p-2 font-semibold">#</th>
                <th className="p-2 font-semibold">Step</th>
                <th className="p-2 font-semibold">Request</th>
                <th className="p-2 font-semibold">Status</th>
                <th className="p-2 text-right font-semibold">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-200">
              {steps.map((step, index) => (
                <Fragment key={step.id}>
                  <tr className="hover:bg-slate-50">
                    <td className="p-2 text-slate-400">{index + 1}</td>
                    <td className="p-2 font-medium text-slate-900">{step.name}</td>
                    <td className="p-2 font-mono text-xs text-slate-500">
                      {step.request?.method} {step.request?.url}
                    </td>
                    <td className="p-2">
                      <Badge tone={step.active ? 'success' : 'neutral'}>
                        {step.active ? 'Active' : 'Inactive'}
                      </Badge>
                    </td>
                    <td className="p-2">
                      <div className="flex justify-end gap-1">
                        <button
                          title="Edit step"
                          onClick={() => { setEditingStep(step); setShowForm(true); }}
                          className="rounded-lg p-1.5 text-slate-600 hover:bg-slate-100"
                        ><Pencil size={16} /></button>
                        <button title="Move up" disabled={index === 0} onClick={() => moveStep(index, -1)} className="rounded-lg p-1.5 text-slate-500 hover:bg-slate-100 disabled:opacity-30"><ArrowUp size={16} /></button>
                        <button title="Move down" disabled={index === steps.length - 1} onClick={() => moveStep(index, 1)} className="rounded-lg p-1.5 text-slate-500 hover:bg-slate-100 disabled:opacity-30"><ArrowDown size={16} /></button>
                        <button
                          title="Run"
                          disabled={runningStepId === step.id}
                          onClick={() => handleRunStep(step.id)}
                          className="rounded-lg p-1.5 text-success-600 hover:bg-success-50 disabled:opacity-50"
                        >
                          <Play size={16} />
                        </button>
                        <button
                          title="Delete"
                          onClick={() => setPendingDelete(step)}
                          className="rounded-lg p-1.5 text-danger-600 hover:bg-danger-50"
                        >
                          <Trash2 size={16} />
                        </button>
                      </div>
                    </td>
                  </tr>
                  {reports[step.id] && (
                    <tr>
                      <td colSpan={5} className="bg-slate-50/60 px-2 pb-4">
                        <ExecutionResultPanel report={reports[step.id]} />
                      </td>
                    </tr>
                  )}
                </Fragment>
              ))}
            </tbody>
          </table>
        </div>
      ) : null}

      <ConfirmDialog
        open={pendingDelete !== null}
        title="Delete this step?"
        description={`"${pendingDelete?.name}" will be permanently removed from this scenario.`}
        onConfirm={handleConfirmDeleteStep}
        onCancel={() => setPendingDelete(null)}
      />
    </div>
  );
}
