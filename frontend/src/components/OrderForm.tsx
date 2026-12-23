import type { ReactNode } from 'react';
import { Plus, Trash2 } from 'lucide-react';
import type { TestOrder } from '../types';
function Field({ label, children }: { label: string; children: ReactNode }) { return <label className="order-field"><span>{label}</span>{children}</label>; }
export default function OrderForm({ order, onChange }: { order: TestOrder; onChange: (order: TestOrder) => void }) {
  const buyer = (key: keyof TestOrder['buyer'], value: string) => onChange({ ...order, buyer: { ...order.buyer, [key]: value } });
  const address = (key: keyof TestOrder['address'], value: string) => onChange({ ...order, address: { ...order.address, [key]: value } });
  const item = (index: number, changes: Partial<TestOrder['items'][number]>) => onChange({ ...order, items: order.items.map((entry, i) => i === index ? { ...entry, ...changes } : entry) });
  return <>
    <section className="order-section"><h2>Order details</h2><p>Identifiers and delivery preferences</p><div className="order-fields">
      <Field label="Tracking number"><input value={order.mailNo} required onChange={e => onChange({ ...order, mailNo: e.target.value })} /></Field>
      <Field label="Order ID"><input value={order.orderId} inputMode="numeric" pattern="[0-9]{1,18}" required onChange={e => onChange({ ...order, orderId: e.target.value })} /></Field>
      <Field label="Delivery method"><select value={order.deliveryType} onChange={e => onChange({ ...order, deliveryType: e.target.value as TestOrder['deliveryType'] })}><option value="STATION">Station pickup</option><option value="DOOR">Home delivery</option></select></Field>
      <Field label="Transport"><select value={order.transportMethod} onChange={e => onChange({ ...order, transportMethod: e.target.value as TestOrder['transportMethod'] })}><option value="AIR">Air</option><option value="AUTO">Ground</option></select></Field>
      <Field label="Pickup station"><input value={order.stationCode} disabled={order.deliveryType !== 'STATION'} required={order.deliveryType === 'STATION'} onChange={e => onChange({ ...order, stationCode: e.target.value })} /></Field>
      <Field label="Weight, kg"><input type="number" min="0.001" step="0.001" value={order.weightKg} required onChange={e => onChange({ ...order, weightKg: e.target.valueAsNumber || 0 })} /></Field>
    </div></section>
    <section className="order-section"><h2>Recipient</h2><p>Customer and contact information</p><div className="order-fields">
      <Field label="Full name"><input value={order.buyer.name} required onChange={e => buyer('name', e.target.value)} /></Field>
      <Field label="Phone number"><input type="tel" value={order.buyer.phone} required onChange={e => buyer('phone', e.target.value)} /></Field>
      <Field label="Buyer ID"><input value={order.buyer.id} required onChange={e => buyer('id', e.target.value)} /></Field>
    </div></section>
    <section className="order-section"><h2>Shipping address</h2><p>Destination for this test order</p><div className="order-fields">
      <Field label="Country"><select value={order.address.country} onChange={e => address('country', e.target.value)}>{['KZ','UZ','TJ','KG'].map((code,i) => <option key={code} value={code}>{['Kazakhstan','Uzbekistan','Tajikistan','Kyrgyzstan'][i]}</option>)}</select></Field>
      {([['province','Province / State'],['city','City'],['district','District'],['street','Street'],['home','House / Apartment'],['postCode','Postal code']] as const).map(([key,label]) => <Field key={key} label={label}><input value={order.address[key]} required={!['district','postCode'].includes(key)} onChange={e => address(key,e.target.value)} /></Field>)}
    </div></section>
    <section className="order-section"><div className="order-section-head"><div><h2>Products <span className="order-count">{order.items.length}</span></h2><p>Items included in the request</p></div><button type="button" className="order-button" onClick={() => onChange({ ...order, items: [...order.items, { sku: `TEST-${crypto.randomUUID().slice(0,8).toUpperCase()}`, name:'Test product', category:'Electronics', quantity:1, price:1000, currency:'KZT' }] })}><Plus size={13}/>Add product</button></div>
      <div className="order-table-scroll"><table className="order-products"><thead><tr><th>Product / Category</th><th>SKU</th><th>Qty</th><th>Price</th><th>Currency</th><th><span className="sr-only">Actions</span></th></tr></thead><tbody>{order.items.map((product,index) => <tr key={index}>
        <td><input aria-label={`Product name ${index+1}`} value={product.name} required onChange={e=>item(index,{name:e.target.value})}/><input className="order-category" aria-label={`Category ${index+1}`} value={product.category} required onChange={e=>item(index,{category:e.target.value})}/></td>
        <td><input aria-label={`SKU ${index+1}`} value={product.sku} required onChange={e=>item(index,{sku:e.target.value})}/></td>
        <td><input aria-label={`Quantity ${index+1}`} type="number" min="1" step="1" value={product.quantity} required onChange={e=>item(index,{quantity:e.target.valueAsNumber||0})}/></td>
        <td><input aria-label={`Price ${index+1}`} type="number" min="0" step="0.01" value={product.price} required onChange={e=>item(index,{price:e.target.valueAsNumber||0})}/></td>
        <td><select aria-label={`Currency ${index+1}`} value={product.currency} onChange={e=>item(index,{currency:e.target.value})}>{['KZT','USD','CNY','UZS','KGS','TJS'].map(code=><option key={code}>{code}</option>)}</select></td>
        <td><button type="button" className="order-remove" aria-label={`Remove item ${index+1}`} disabled={order.items.length===1} onClick={()=>onChange({...order,items:order.items.filter((_,i)=>i!==index)})}><Trash2 size={14}/></button></td>
      </tr>)}</tbody></table></div>
    </section>
  </>;
}
