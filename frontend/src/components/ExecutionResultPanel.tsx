import { CheckCircle2, ChevronDown, Timer, XCircle } from 'lucide-react';
import type { ExecutionReport } from '../types';
import Badge from './ui/Badge';

export default function ExecutionResultPanel({ report }: { report: ExecutionReport }) {
  const { result, validation } = report;

  return (
    <div className="mt-3 space-y-3 rounded-lg border border-slate-200 bg-slate-50 p-3 text-sm">
      <div className="flex items-center justify-between">
        <span className="flex items-center gap-1.5 font-medium text-slate-800">
          {result.executed ? (
            <CheckCircle2 className="text-success-600" size={16} />
          ) : (
            <XCircle className="text-danger-600" size={16} />
          )}
          Call {result.executed ? 'completed' : 'failed'}
        </span>
        <div className="flex items-center gap-2">
          {typeof result.statusCode === 'number' && (
            <Badge tone={result.statusCode < 400 ? 'success' : 'danger'}>{result.statusCode}</Badge>
          )}
          <span className="flex items-center gap-1 text-xs text-slate-500">
            <Timer size={12} />
            {result.durationMs}ms
          </span>
        </div>
      </div>

      {result.error && <p className="font-mono text-xs text-danger-700">{result.error}</p>}

      {result.body !== undefined && result.body !== null && (
        <details className="group">
          <summary className="flex cursor-pointer items-center gap-1 text-xs font-medium text-brand-600 hover:text-brand-700">
            <ChevronDown className="transition-transform group-open:rotate-180" size={12} />
            Response body
          </summary>
          <pre className="mt-1 max-h-48 overflow-auto rounded bg-white p-2 text-xs">
            {JSON.stringify(result.body, null, 2)}
          </pre>
        </details>
      )}

      {validation.totalCount > 0 && (
        <div className="border-t border-slate-200 pt-3">
          <div className="mb-2 flex items-center justify-between">
            <span className="font-medium text-slate-800">Validation</span>
            <Badge tone={validation.passed ? 'success' : 'danger'}>
              {validation.passedCount}/{validation.totalCount} passed
            </Badge>
          </div>
          <ul className="space-y-1">
            {validation.ruleOutcomes.map((rule, i) => (
              <li key={i} className="flex items-start gap-2 font-mono text-xs">
                {rule.passed ? (
                  <CheckCircle2 className="mt-0.5 shrink-0 text-success-600" size={13} />
                ) : (
                  <XCircle className="mt-0.5 shrink-0 text-danger-600" size={13} />
                )}
                <span className="text-slate-700">
                  {rule.field} — {rule.message}
                </span>
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}
