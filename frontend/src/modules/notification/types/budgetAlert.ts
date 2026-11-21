export type BudgetAlert = { id:string; budgetId:string; alertType:'WARNING_80'|'EXCEEDED_100'; message:string; read:boolean; createdAt:string }
export type BudgetAlertPage = { content:BudgetAlert[]; totalElements:number; totalPages:number; number:number; size:number }
