import { Plus, Save, Trash2, X } from 'lucide-react';
import { useEffect, useState } from 'react';
import { ApiRequestError, integrationsApi } from '../api/client';
import type { Integration, Step, ValidationOperator, ValidationRule } from '../types';
import Button from './ui/Button';

const OPERATORS: ValidationOperator[] = ['EQUALS','NOT_EQUALS','CONTAINS','GREATER_THAN','LESS_THAN','MATCHES','NOT_EMPTY'];
const inputClass = 'rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none focus:ring-1 focus:ring-brand-500';
interface StepFormProps { step?: Step; onSubmit: (step: Partial<Step>) => Promise<void>; onCancel: () => void }

export default function StepForm({ step, onSubmit, onCancel }: StepFormProps) {
  const [integrations, setIntegrations] = useState<Integration[]>([]);
  const [integrationId, setIntegrationId] = useState(step?.request?.integrationId ?? '');
  const [name, setName] = useState(step?.name ?? '');
  const [description, setDescription] = useState(step?.description ?? '');
  const [method, setMethod] = useState(step?.request?.method ?? 'GET');
  const [url, setUrl] = useState(step?.request?.url ?? '');
  const [headers, setHeaders] = useState(JSON.stringify(step?.request?.headers ?? {}, null, 2));
  const [body, setBody] = useState(step?.request?.body === undefined ? '' : JSON.stringify(step.request.body, null, 2));
  const [active, setActive] = useState(step?.active ?? true);
  const [rules, setRules] = useState<ValidationRule[]>(step?.validationRules?.length ? step.validationRules : [{ name: 'status is 200', field: 'status', operator: 'EQUALS', expectedValue: 200 }]);
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);
  useEffect(() => { integrationsApi.list().then(setIntegrations).catch(() => setError('Could not load integrations')); }, []);
  useEffect(() => {
    setIntegrationId(step?.request?.integrationId ?? ''); setName(step?.name ?? ''); setDescription(step?.description ?? '');
    setMethod(step?.request?.method ?? 'GET'); setUrl(step?.request?.url ?? '');
    setHeaders(JSON.stringify(step?.request?.headers ?? {}, null, 2));
    setBody(step?.request?.body === undefined ? '' : JSON.stringify(step.request.body, null, 2));
    setActive(step?.active ?? true);
    setRules(step?.validationRules?.length ? step.validationRules : [{ name: 'status is 200', field: 'status', operator: 'EQUALS', expectedValue: 200 }]);
  }, [step?.id]);

  function updateRule(index: number, patch: Partial<ValidationRule>) { setRules(prev => prev.map((rule, i) => i === index ? { ...rule, ...patch } : rule)); }
  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault(); setError(null);
    let parsedBody: unknown; let parsedHeaders: Record<string, string>;
    try { parsedHeaders = headers.trim() ? JSON.parse(headers) : {}; if (!parsedHeaders || Array.isArray(parsedHeaders) || typeof parsedHeaders !== 'object') throw new Error(); }
    catch { setError('Headers must be a JSON object'); return; }
    try { parsedBody = body.trim() ? JSON.parse(body) : undefined; }
    catch { setError('Request body must be valid JSON'); return; }
    setSaving(true);
    try {
      await onSubmit({ ...(step ?? {}), name: name.trim(), description: description.trim(), active, type: 'HTTP_REQUEST', request: { method, url: url.trim(), integrationId: integrationId || undefined, headers: parsedHeaders, body: parsedBody }, validationRules: rules.filter(r => r.field.trim()) });
    } catch (err) {
      const fieldErrors = err instanceof ApiRequestError ? Object.entries(err.fieldErrors).map(([field, message]) => `${field}: ${message}`).join(' · ') : '';
      setError(fieldErrors || (err instanceof Error ? err.message : 'Failed to save step'));
    }
    finally { setSaving(false); }
  }

  return <form onSubmit={handleSubmit} className="space-y-4 rounded-xl border border-slate-200 bg-white p-4">
    <div className="grid gap-3 sm:grid-cols-2">
      <label className="text-xs font-medium text-slate-600">Step name<input value={name} onChange={e=>setName(e.target.value)} placeholder="Create order" className={`${inputClass} mt-1 w-full`} required /></label>
      <label className="text-xs font-medium text-slate-600">Description<input value={description} onChange={e=>setDescription(e.target.value)} placeholder="Optional" className={`${inputClass} mt-1 w-full`} /></label>
    </div>
    <label className="block text-xs font-medium text-slate-600">Target system<select className={`${inputClass} mt-1 w-full`} value={integrationId} onChange={e=>{setIntegrationId(e.target.value);setUrl(e.target.value?'/mode1/order/pre_create':'');}}><option value="">Direct URL</option>{integrations.map(item=><option key={item.id} value={item.id}>{item.name}</option>)}</select></label>
    <div className="flex gap-3"><select value={method} onChange={e=>setMethod(e.target.value)} className={`${inputClass} w-28 shrink-0`}>{['GET','POST','PUT','PATCH','DELETE'].map(m=><option key={m}>{m}</option>)}</select><input disabled={!!integrations.find(i=>i.id===integrationId)?.verifiedAt} value={url} onChange={e=>setUrl(e.target.value)} placeholder={integrationId?'/orders':'https://api.example.com/orders'} className={`${inputClass} flex-1 font-mono`} required /></div>
    <label className="block text-xs font-medium text-slate-600">Headers (JSON object)<textarea value={headers} onChange={e=>setHeaders(e.target.value)} rows={3} className={`${inputClass} mt-1 w-full font-mono`} /></label>
    <label className="block text-xs font-medium text-slate-600">Request body (JSON, optional)<textarea value={body} onChange={e=>setBody(e.target.value)} rows={4} placeholder={'{ "mailNo": "JP123" }'} className={`${inputClass} mt-1 w-full font-mono`} /></label>
    <div className="flex items-center gap-2"><input id="step-active" type="checkbox" checked={active} onChange={e=>setActive(e.target.checked)} /><label htmlFor="step-active" className="text-sm text-slate-700">Step is active</label></div>
    <div><div className="mb-2 flex items-center justify-between"><label className="text-xs font-medium text-slate-600">Validation rules</label><button type="button" onClick={()=>setRules(p=>[...p,{name:'',field:'status',operator:'EQUALS',expectedValue:''}])} className="flex items-center gap-1 text-xs font-medium text-brand-600"><Plus size={13}/> Add rule</button></div><div className="space-y-2">{rules.map((rule,index)=><div key={index} className="grid grid-cols-[1fr_9rem_1fr_2rem] items-center gap-2"><input value={rule.field} onChange={e=>updateRule(index,{field:e.target.value})} placeholder="status | body.id" className={`${inputClass} w-full font-mono`} /><select value={rule.operator} onChange={e=>updateRule(index,{operator:e.target.value as ValidationOperator})} className={`${inputClass} w-full`}>{OPERATORS.map(op=><option key={op}>{op}</option>)}</select><input value={String(rule.expectedValue ?? '')} onChange={e=>updateRule(index,{expectedValue:e.target.value})} placeholder="expected value" className={`${inputClass} w-full`} /><button type="button" onClick={()=>setRules(p=>p.filter((_,i)=>i!==index))} className="rounded-lg px-2 text-slate-400 hover:text-danger-600"><Trash2 size={15}/></button></div>)}</div></div>
    {error&&<p role="alert" className="text-sm text-danger-600">{error}</p>}
    <div className="flex justify-end gap-2 pt-2"><Button type="button" variant="secondary" icon={<X size={15}/>} onClick={onCancel}>Cancel</Button><Button type="submit" variant="primary" icon={<Save size={15}/>} loading={saving}>{step?'Save changes':'Save step'}</Button></div>
  </form>;
}
