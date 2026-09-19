import { useState } from 'react';
import { integrationsApi } from '../api/client';
import type { Integration } from '../types';
import Button from './ui/Button';

const input = 'w-full rounded-lg border border-slate-300 px-3 py-2 text-sm';

interface Props {
  integration: Integration;
  onSave: (integration: Integration) => void;
  onClose: () => void;
}

export default function IntegrationAdapter({ integration, onSave, onClose }: Props) {
  const [name, setName] = useState(integration.name);
  const [baseUrl, setBaseUrl] = useState(integration.baseUrl);
  const [mappings, setMappings] = useState(JSON.stringify(integration.fieldMappings ?? {}, null, 2));
  const [payload, setPayload] = useState('{\n  "mailNo": "JP123",\n  "buyer": { "name": "Test Buyer" }\n}');
  const [result, setResult] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [dirty, setDirty] = useState(false);

  async function save(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    setResult(null);
    setBusy(true);
    try {
      const parsed: unknown = JSON.parse(mappings);
      if (!parsed || Array.isArray(parsed) || typeof parsed !== 'object' ||
          Object.values(parsed).some((value) => typeof value !== 'string')) {
        throw new Error('Field mappings must be a JSON object of source paths to destination paths');
      }
      const updated = await integrationsApi.update(integration.id, {
        name,
      });
      onSave(updated);
      setDirty(false);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not save integration');
    } finally { setBusy(false); }
  }

  async function preview() {
    setError(null);
    setResult(null);
    setBusy(true);
    try {
      const transformed = await integrationsApi.adapt(integration.id, JSON.parse(payload));
      setResult(JSON.stringify(transformed, null, 2));
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not transform payload');
    } finally { setBusy(false); }
  }

  return (
    <section className="space-y-4 rounded-xl border border-slate-200 bg-white p-4">
      <div className="flex items-center justify-between">
        <h2 className="font-semibold">Edit integration and data adapter</h2>
        <Button onClick={onClose}>Close</Button>
      </div>
      <form onSubmit={save} className="space-y-3">
        <label className="block text-sm">Name
          <input className={input} value={name} required onChange={(e) => { setName(e.target.value); setDirty(true); }} />
        </label>
        <label className="block text-sm">Base URL
          <input className={input} value={baseUrl} type="url" required onChange={(e) => { setBaseUrl(e.target.value); setDirty(true); }} />
        </label>
        <label className="block text-sm">Field mappings: source → destination
          <textarea className={`${input} font-mono`} rows={5} value={mappings} onChange={(e) => { setMappings(e.target.value); setDirty(true); setResult(null); }} />
        </label>
        <p className="text-xs text-slate-500">Example: {'{"mailNo":"tracking_number","buyer.name":"recipient.full_name"}'}. Dot paths address object fields. Arrays are copied as whole values. With mappings, only selected fields are sent; {'{}'} preserves the original payload.</p>
        <Button type="submit" variant="primary" loading={busy}>Save integration</Button>
      </form>
      <div className="grid gap-4 md:grid-cols-2">
        <label className="block text-sm">Sample input JSON
          <textarea rows={8} className={`${input} font-mono`} value={payload} onChange={(e) => { setPayload(e.target.value); setResult(null); }} />
        </label>
        <div className="text-sm">Transformed output
          <pre className="min-h-44 overflow-auto rounded-lg bg-slate-50 p-3 text-xs">{result ?? 'Run preview to see the result.'}</pre>
        </div>
      </div>
      <Button onClick={preview} loading={busy} disabled={dirty}>Preview saved adapter</Button>
      {dirty && <p className="text-xs text-slate-500">Save your changes before previewing.</p>}
      {error && <p role="alert" className="text-sm text-danger-600">{error}</p>}
    </section>
  );
}
