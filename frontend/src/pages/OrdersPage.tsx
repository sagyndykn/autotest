import { useEffect, useState } from 'react';
import { ArrowUpRight, RefreshCw, Copy, Check, Database } from 'lucide-react';
import { ordersApi } from '../api/client';
import type { OrderTarget, TestOrder, OrderPreview, OrderSubmission, OrderVerificationResult } from '../types';
import OrderForm from '../components/OrderForm';
import './orders.css';

export default function OrdersPage() {
  const [targets,setTargets]=useState<OrderTarget[]>([]);
  const [targetId,setTargetId]=useState('ALI1688');
  const [order,setOrder]=useState<TestOrder|null>(null);
  const [preview,setPreview]=useState<OrderPreview|null>(null);
  const [submission,setSubmission]=useState<OrderSubmission|null>(null);
  const [verification,setVerification]=useState<OrderVerificationResult|null>(null);
  const [busy,setBusy]=useState<string|null>('load');
  const [checking,setChecking]=useState(false);
  const [error,setError]=useState<string|null>(null);
  const [tab,setTab]=useState<'request'|'response'>('request');
  const [copied,setCopied]=useState(false);
  useEffect(()=>{
    let active=true;
    Promise.all([ordersApi.targets(),ordersApi.generate()]).then(([list,draft])=>{if(active){setTargets(list);setOrder(draft);}}).catch((e:Error)=>{if(active)setError(e.message);}).finally(()=>{if(active)setBusy(null);});
    return ()=>{active=false;};
  },[]);
  function clearResults(){setPreview(null);setSubmission(null);setVerification(null);setError(null);setTab('request');setCopied(false);}
  async function generate(){
    setBusy('generate');clearResults();
    try{setOrder(await ordersApi.generate());}catch(e){setError(e instanceof Error?e.message:'Could not generate order');}finally{setBusy(null);}
  }
  async function run(send:boolean){
    if(!order||busy||checking)return;
    clearResults();setBusy(send?'send':'preview');
    try{
      if(send){const result=await ordersApi.send(targetId,order);setSubmission(result);setPreview({targetId,endpoint:result.endpoint,payload:result.payload});setTab('response');}
      else setPreview(await ordersApi.preview(targetId,order));
    }catch(e){setError(e instanceof Error?e.message:'Request failed');}finally{setBusy(null);}
  }
  async function verifyOrder(){
    if(!submission||checking)return;
    setChecking(true);setVerification(null);setError(null);
    try{setVerification(await ordersApi.verify(targetId,submission.mailNo));}
    catch(e){setError(e instanceof Error?e.message:'Database verification failed');}
    finally{setChecking(false);}
  }
  const target=targets.find(item=>item.id===targetId);
  const content=tab==='request'?(preview?JSON.stringify(preview.payload,null,2):''):(submission?submission.response.error??JSON.stringify(submission.response.body,null,2):'');
  const accepted=submission?.response.executed&&(submission.response.statusCode??0)>=200&&(submission.response.statusCode??0)<300;
  return <div className="order-workspace">
    <div className="order-breadcrumb">Testing <span>/</span> Orders</div>
    <header className="order-header"><div><div className="order-title"><h1>New test order</h1><span className="order-badge">Draft</span></div><p>Prepare an order and test your integration.</p></div><div className="order-actions">
      <button className="order-button" onClick={generate} disabled={!!busy||checking}><RefreshCw size={14} className={busy==='generate'?'animate-spin':''}/>Generate data</button>
      <button className="order-button order-primary" type="submit" form="order-form" value="send" disabled={!!busy||checking||!order||!target?.available}>{busy==='send'?'Sending…':'Send order'}<ArrowUpRight size={15}/></button>
    </div></header>
    <div className="order-target"><label htmlFor="order-target">Integration</label><select id="order-target" value={targetId} disabled={!!busy||checking} onChange={e=>{setTargetId(e.target.value);clearResults();}}>{targets.map(item=><option key={item.id} value={item.id} disabled={!item.available}>{item.name}{!item.available?' (verification required)':''}</option>)}</select><span>{target?.format} format</span></div>
    {error&&<div role="alert" className="order-error">{error}</div>}
    <div className="order-columns"><form id="order-form" className="order-editor" onSubmit={e=>{e.preventDefault();void run(((e.nativeEvent as SubmitEvent).submitter as HTMLButtonElement|null)?.value==='send');}}><fieldset disabled={!!busy||checking}>
      {order?<OrderForm order={order} onChange={next=>{setOrder(next);clearResults();}}/>:<div className="order-loading" role="status">{busy?'Preparing order…':'Generate data to start a new order.'}</div>}
    </fieldset><footer className="order-form-footer">Changes apply to this request only.<span>{order?.items.length??0} items</span></footer></form>
    <aside className="order-inspector"><div className="order-tabs" role="tablist" aria-label="Request inspector">{(['request','response'] as const).map(value=><button key={value} type="button" role="tab" aria-selected={tab===value} aria-controls="order-inspector-panel" id={`order-${value}-tab`} className={tab===value?'active':''} onClick={()=>{setTab(value);setCopied(false);}}>{value==='request'?'Request':'Response'}{value==='response'&&submission&&<span className={accepted?'order-dot success':'order-dot failure'}/>}</button>)}<button type="button" className="order-copy" aria-label={copied?'Copied':'Copy JSON'} disabled={!content} onClick={async()=>{try{await navigator.clipboard.writeText(content);setCopied(true);}catch{setError('Could not copy. Select the request text to copy it manually.');}}}>{copied?<Check size={14}/>:<Copy size={14}/>}</button></div>
      <div className="order-endpoint"><span>POST</span><code>{preview?.endpoint??target?.endpoint??'Loading endpoint…'}</code></div>
      <div id="order-inspector-panel" role="tabpanel" aria-labelledby={`order-${tab}-tab`}>
        {tab==='response'&&submission&&<div className="order-response-meta"><strong className={accepted?'order-success':'order-failure'}>{accepted?'Accepted':'Failed'} · HTTP {submission.response.statusCode??'—'}</strong><span>{submission.response.durationMs} ms</span></div>}
        {tab==='response'&&verification&&<div className={`order-verification ${verification.status==='FOUND'?'found':verification.status==='NOT_FOUND'?'missing':verification.status==='ERROR'?'failed':'neutral'}`} role="status">
          <div className="order-verification-title"><Database size={15}/><strong>{verification.status==='FOUND'?'Found in database':verification.status==='NOT_FOUND'?'Not found yet':verification.status==='NOT_CONFIGURED'?'Database lookup not configured':verification.status==='UNSUPPORTED'?'Lookup not supported for this target':'Could not verify'}</strong></div>
          <p>{verification.message}</p><span>Tracking number: {verification.mailNo} · Checked {new Date(verification.checkedAt).toLocaleTimeString()}</span>
        </div>}
        {content?<div className="order-code"><pre>{content.split('\n').map((line,i)=><span className="order-code-line" key={i}><span className="order-line-number" aria-hidden="true">{i+1}</span><span>{line||' '}</span>{'\n'}</span>)}</pre></div>:<div className="order-empty"><span className="order-braces">{'{ }'}</span><h3>{tab==='request'?'Preview your request':'No response yet'}</h3><p>{tab==='request'?'Build a preview to inspect the payload for the selected integration.':'Send the order to see the HTTP status, response body and duration.'}</p></div>}
      </div>
      <div className="order-inspector-footer">{tab==='request'?<button className="order-button" type="submit" form="order-form" value="preview" disabled={!!busy||!order||!target?.available}>{busy==='preview'?'Building…':'Build request preview'}</button>:submission?<button className="order-button" type="button" onClick={()=>void verifyOrder()} disabled={checking}><Database size={14}/>{checking?'Checking database…':'Check database'}</button>:<p>Send an order before checking whether it reached the platform database.</p>}</div>
    </aside></div>
  </div>;
}
