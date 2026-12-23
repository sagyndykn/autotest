import { Link2, Plug, Trash2, Pencil } from 'lucide-react';

import { useEffect, useState } from 'react';
import { integrationsApi } from '../api/client';
import Button from '../components/ui/Button';
import ConfirmDialog from '../components/ui/ConfirmDialog';
import EmptyState from '../components/ui/EmptyState';
import { SkeletonList } from '../components/ui/Skeleton';
import { useToast } from '../components/ui/ToastProvider';
import type { Integration } from '../types';

export default function IntegrationsPage() {
  const { notify } = useToast();
  const [integrations, setIntegrations] = useState<Integration[]>([]);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState<Integration | null>(null);

  const [name, setName] = useState('');

  const [secret, setSecret] = useState('');
  const [creating, setCreating] = useState(false);

  const [pendingDelete, setPendingDelete] = useState<Integration | null>(null);

  useEffect(() => {
    load();
  }, []);

  async function load() {
    setLoading(true);
    try {
      setIntegrations(await integrationsApi.list());
    } catch (err) {
      notify('error', err instanceof Error ? err.message : 'Failed to load integrations');
    } finally {
      setLoading(false);
    }
  }

  async function handleCreate(e: React.FormEvent) {
    e.preventDefault();
    if (!name.trim() || (!editing && !secret.trim())) return;

    setCreating(true);
    try {
      const data = { name: name.trim(), ...(secret ? { secret } : {}) };
      const created = editing ? await integrationsApi.update(editing.id, data) : await integrationsApi.create(data);
      setIntegrations((prev) => editing ? prev.map((item) => item.id === created.id ? created : item) : [created, ...prev]);
      setEditing(null);
      setName('');

      setSecret('');
      notify('success', 'Signed ping accepted. Integration saved');
    } catch (err) {
      notify('error', err instanceof Error ? err.message : 'Failed to register integration');
    } finally {
      setCreating(false);
    }
  }

  async function handleConfirmDelete() {
    if (!pendingDelete) return;
    try {
      await integrationsApi.remove(pendingDelete.id);
      setIntegrations((prev) => prev.filter((i) => i.id !== pendingDelete.id));
      notify('success', 'Integration removed');
    } catch (err) {
      notify('error', err instanceof Error ? err.message : 'Failed to remove integration');
    } finally {
      setPendingDelete(null);
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-[18px] font-bold text-slate-900">Integrations</h1>
        <p className="mt-1 text-sm text-slate-500">
          Register a Merchant API platform by name and secret. Its endpoint is generated automatically and a signed ping must succeed before saving.
        </p>
      </div>

      <form
        onSubmit={handleCreate}
        className="grid grid-cols-1 gap-3 rounded-xl border border-slate-200 bg-white p-4 shadow-sm sm:grid-cols-[1fr_1fr_auto] sm:items-end"
      >
        <div>
          <label className="mb-1 block text-xs font-medium text-slate-600">Name</label>
          <input
            value={name}
            onChange={(e) => setName(e.target.value)}
            placeholder="xport"
            className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none focus:ring-1 focus:ring-brand-500"
            required
          />
        </div>
        <div>
          <label className="mb-1 block text-xs font-medium text-slate-600">{editing ? 'Secret (leave blank to keep)' : 'Secret'}</label>
          <input
            value={secret}
            type="password"
            onChange={(e) => setSecret(e.target.value)}
            placeholder="Platform secret"
            required={!editing}
            className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none focus:ring-1 focus:ring-brand-500"
          />
        </div>
        <Button type="submit" variant="primary" icon={<Plug size={16} />} loading={creating}>
          {editing ? 'Verify and save' : 'Verify and register'}
        </Button>
      </form>

      {editing && <Button onClick={() => { setEditing(null); setName(''); setSecret(''); }}>Cancel editing</Button>}

      {loading ? (
        <SkeletonList rows={3} />
      ) : integrations.length === 0 ? (
        <EmptyState
          icon={Link2}
          title="No integrations yet"
          description="Register an external system above so steps can target it by name."
        />
      ) : (
        <div className="overflow-hidden rounded-xl border border-gray-200 bg-white shadow-sm">
          <table className="w-full text-left text-sm">
            <thead className="text-xs text-black">
              <tr className="border-b border-gray-200 bg-[#222E3A]/[0.06]">
                <th className="p-2 font-semibold">Name</th>
                <th className="p-2 font-semibold">Merchant API endpoint</th>
                <th className="p-2 font-semibold">Verification</th>
                <th className="p-2 text-right font-semibold">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-200">
              {integrations.map((integration) => (
                <tr key={integration.id} className="hover:bg-slate-50">
                  <td className="p-2 font-medium text-slate-900">{integration.name}</td>
                  <td className="p-2 font-mono text-xs text-slate-500">{integration.baseUrl}</td>
                  <td className="p-2 text-xs">{integration.verifiedAt ? 'Verified' : 'Legacy — re-register to verify'}</td>
                  <td className="p-2">
                    <div className="flex justify-end gap-1">
                      <button title="Edit integration" onClick={() => { setEditing(integration); setName(integration.name); setSecret(''); }} className="rounded-lg p-1.5 text-slate-600 hover:bg-slate-100"><Pencil size={16} /></button>
                      <button
                        title="Delete"
                        onClick={() => setPendingDelete(integration)}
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
        title="Remove this integration?"
        description={`"${pendingDelete?.name}" will be removed from the registry.`}
        onConfirm={async () => { if (editing?.id === pendingDelete?.id) setEditing(null); await handleConfirmDelete(); }}
        onCancel={() => setPendingDelete(null)}
      />
    </div>
  );
}
