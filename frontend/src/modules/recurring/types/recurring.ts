export type RecurringFrequency = 'DAILY'|'WEEKLY'|'MONTHLY'|'YEARLY'
export type RecurringType = 'INCOME'|'EXPENSE'
export type RecurringTransaction = { id:string; title:string; description:string|null; amount:string; type:RecurringType; categoryId:string; categoryName:string; frequency:RecurringFrequency; interval:number; startDate:string; nextExecutionDate:string; endDate:string|null; active:boolean }
export type RecurringInput = { title:string; description?:string; amount:string; type:RecurringType; categoryId:string; frequency:RecurringFrequency; interval:number; startDate:string; endDate?:string }
