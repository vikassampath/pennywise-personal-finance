import { useState } from 'react'
import { useBudgetAlerts,useMarkBudgetAlertRead } from '../hooks/useBudgetAlerts'

export function BudgetAlertsPage(){
  const [unreadOnly,setUnreadOnly]=useState(false)
  const alerts=useBudgetAlerts(unreadOnly)
  const markRead=useMarkBudgetAlertRead()
  return <section><div className="flex items-center justify-between"><h1 className="text-2xl font-semibold">Budget alerts</h1><label className="text-sm"><input type="checkbox" checked={unreadOnly} onChange={event=>setUnreadOnly(event.target.checked)} className="mr-2"/>Unread only</label></div>
    {alerts.isLoading&&<p className="mt-6 text-slate-400">Loading alerts...</p>}
    {alerts.isError&&<p className="mt-6 text-red-400">Unable to load alerts.</p>}
    {alerts.data&&alerts.data.content.length===0&&!alerts.isLoading&&<p className="mt-6 rounded border border-slate-800 p-6 text-slate-400">No budget alerts.</p>}
    {alerts.data?.content.map(alert=><article key={alert.id} className="mt-4 rounded-xl border border-slate-800 bg-slate-900 p-4"><div className="flex items-start justify-between"><div><p className={alert.alertType==='EXCEEDED_100'?'font-semibold text-red-400':'font-semibold text-amber-400'}>{alert.alertType==='EXCEEDED_100'?'Budget exceeded':'80% budget warning'}</p><p className="mt-2 text-sm text-slate-300">{alert.message}</p><p className="mt-2 text-xs text-slate-500">{alert.createdAt}</p></div>{!alert.read&&<button className="text-sm text-emerald-400" onClick={()=>markRead.mutate(alert.id)}>Mark read</button>}</div></article>)}
  </section>
}
