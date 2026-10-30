import { ArrowRight, FolderKanban, Pencil, Plus, Trash2 } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ApiRequestError, scenariosApi } from '../api/client';
import Button from '../components/ui/Button';
import ConfirmDialog from '../components/ui/ConfirmDialog';
import EmptyState from '../components/ui/EmptyState';
import { SkeletonList } from '../components/ui/Skeleton';
import { useToast } from '../components/ui/ToastProvider';
import type { Scenario } from '../types';

export default function ScenariosPage() {
  const { notify } = useToast();
  const [scenarios, setScenarios] = useState<Scenario[]>([]);
  const [loading, setLoading] = useState(true);

  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [editing, setEditing] = useState<Scenario | null>(null);
  const [formError, setFormError] = useState('');
  const [creating, setCreating] = useState(false);

  const [pendingDelete, setPendingDelete] = useState<Scenario | null>(null);

  useEffect(() => {
    load();
  }, []);

  async function load() {
    setLoading(true);
    try {
      setScenarios(await scenariosApi.list());
    } catch (err) {
      notify('error', err instanceof Error ? err.message : 'Failed to load scenarios');
    } finally {
      setLoading(false);
    }
  }

  async function handleCreate(e: React.FormEvent) {
    e.preventDefault();
    if (!name.trim()) return;
    setFormError('');

    setCreating(true);
    try {
      const saved = editing
        ? await scenariosApi.update(editing.id, { name: name.trim(), description: description.trim() })
        : await scenariosApi.create({ name: name.trim(), description: description.trim() });
      setScenarios((prev) => editing ? prev.map(item => item.id === saved.id ? saved : item) : [saved, ...prev]);
      setName('');
      setDescription('');
      setEditing(null);
      notify('success', editing ? 'Scenario updated' : 'Scenario created');
    } catch (err) {
      if (err instanceof ApiRequestError && Object.keys(err.fieldErrors).length) setFormError(Object.entries(err.fieldErrors).map(([field, message]) => `${field}: ${message}`).join(' | '));
      else if (err instanceof Error) setFormError(err.message);
      notify('error', err instanceof Error ? err.message : 'Failed to create scenario');
    } finally {
      setCreating(false);
    }
  }

  async function handleConfirmDelete() {
    if (!pendingDelete) return;
    try {
      await scenariosApi.remove(pendingDelete.id);
      setScenarios((prev) => prev.filter((s) => s.id !== pendingDelete.id));
      notify('success', 'Scenario deleted');
    } catch (err) {
      notify('error', err instanceof Error ? err.message : 'Failed to delete scenario');
    } finally {
      setPendingDelete(null);
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-[18px] font-bold text-slate-900">Scenarios</h1>
          <p className="mt-1 text-sm text-slate-500">
            An ordered set of steps. Each step calls something and checks the result.
          </p>
        </div>
        {!loading && <span className="text-sm text-slate-500">Total: {scenarios.length}</span>}
      </div>

      <form
        onSubmit={handleCreate}
        className="flex flex-col gap-3 rounded-xl border border-slate-200 bg-white p-4 shadow-sm sm:flex-row sm:items-end"
      >
        <div className="flex-1">
          <label className="mb-1 block text-xs font-medium text-slate-600">Name</label>
          <input
            value={name}
            onChange={(e) => setName(e.target.value)}
            placeholder="Create order — happy path"
            className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none focus:ring-1 focus:ring-brand-500"
            required
          />
        </div>
        <div className="flex-1">
          <label className="mb-1 block text-xs font-medium text-slate-600">Description</label>
          <input
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="Optional"
            className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none focus:ring-1 focus:ring-brand-500"
          />
        </div>
        <Button type="submit" variant="primary" icon={<Plus size={16} />} loading={creating}>
          {editing ? 'Save changes' : 'New scenario'}
        </Button>
        {editing && <Button type="button" variant="secondary" onClick={() => { setEditing(null); setName(''); setDescription(''); setFormError(''); }}>Cancel</Button>}
      </form>
      {formError && <p role="alert" className="-mt-4 text-sm text-danger-600">{formError}</p>}

      {loading ? (
        <SkeletonList rows={3} />
      ) : scenarios.length === 0 ? (
        <EmptyState
          icon={FolderKanban}
          title="No scenarios yet"
          description="Create your first scenario above to start defining steps."
        />
      ) : (
        <div className="overflow-hidden rounded-xl border border-gray-200 bg-white shadow-sm">
          <table className="w-full text-left text-sm">
            <thead className="text-xs text-black">
              <tr className="border-b border-gray-200 bg-[#222E3A]/[0.06]">
                <th className="p-2 font-semibold">Name</th>
                <th className="p-2 font-semibold">Description</th>
                <th className="p-2 font-semibold">Created</th>
                <th className="p-2 text-right font-semibold">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-200">
              {scenarios.map((scenario) => (
                <tr key={scenario.id} className="hover:bg-slate-50">
                  <td className="p-2 font-medium text-slate-900">
                    <Link to={`/scenarios/${scenario.id}`} className="hover:text-brand-600">
                      {scenario.name}
                    </Link>
                  </td>
                  <td className="max-w-xs truncate p-2 text-slate-500">
                    {scenario.description || '—'}
                  </td>
                  <td className="p-2 text-slate-500">
                    {new Date(scenario.createdAt).toLocaleDateString()}
                  </td>
                  <td className="p-2">
                    <div className="flex justify-end gap-1">
                      <Link
                        to={`/scenarios/${scenario.id}`}
                        title="Open"
                        className="rounded-lg p-1.5 text-brand-600 hover:bg-brand-50"
                      >
                        <ArrowRight size={16} />
                      </Link>
                      <button
                        title="Edit"
                        onClick={() => { setEditing(scenario); setName(scenario.name); setDescription(scenario.description ?? ''); window.scrollTo({ top: 0, behavior: 'smooth' }); }}
                        className="rounded-lg p-1.5 text-slate-600 hover:bg-slate-100"
                      >
                        <Pencil size={16} />
                      </button>
                      <button
                        title="Delete"
                        onClick={() => setPendingDelete(scenario)}
                        className="rounded-lg p-1.5 text-danger-600 hover:bg-danger-50"
                      >
                        <Trash2 size={16} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <ConfirmDialog
        open={pendingDelete !== null}
        title="Delete this scenario?"
        description={`"${pendingDelete?.name}" and all of its steps will be permanently removed.`}
        onConfirm={handleConfirmDelete}
        onCancel={() => setPendingDelete(null)}
      />
    </div>
  );
}
