import {AlertCircle,Inbox,LoaderCircle} from 'lucide-react'; import type {ReactNode} from 'react';
export function LoadingState({label='Loading'}:{label?:string}){return <div className="state" role="status"><LoaderCircle className="spin"/><strong>{label}</strong></div>}
export function EmptyState({title,description,action}:{title:string;description:string;action?:ReactNode}){return <div className="state"><Inbox/><strong>{title}</strong><span>{description}</span>{action}</div>}
export function ErrorState({message,retry}:{message:string;retry?:()=>void}){return <div className="state error-state" role="alert"><AlertCircle/><strong>We couldn’t load this view</strong><span>{message}</span>{retry&&<button className="button secondary" onClick={retry}>Try again</button>}</div>}
