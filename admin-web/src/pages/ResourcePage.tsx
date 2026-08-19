import {useId,useState} from 'react';
import {Plus,Search,SlidersHorizontal} from 'lucide-react';
import {Link} from 'react-router-dom';
import {PageHeading} from './Dashboard';
import {useResource} from '../lib/useResource';
import {EmptyState,ErrorState,LoadingState} from '../components/States';
import {useAuth} from '../features/auth/AuthContext';

type Cell=string|number|boolean|string[]|undefined;
type Row=Record<string,Cell>;
type Props={title:string;description:string;path:string;columns:{key:string;label:string}[];action?:string;createPath?:string};

export function ResourcePage({title,description,path,columns,action=`Add ${title.replace(/s$/,'')}`,createPath}:Props){
 const tableId=useId();const[query,setQuery]=useState('');
 const{user}=useAuth();const canCreate=user?.roles.includes('ADMIN')&&createPath;
 const{data,isLoading,error,refetch}=useResource<{items?:Row[];content?:Row[]}|Row[]>(title,path);
 const rows=Array.isArray(data)?data:data?.items??data?.content??[];
 const visible=rows.filter(row=>Object.values(row).some(value=>String(value??'').toLowerCase().includes(query.toLowerCase())));
 return <><PageHeading title={title} description={description} action={canCreate?<Link className="button primary" to={createPath}><Plus/>{action}</Link>:undefined}/><section className="panel" aria-labelledby={tableId}><div className="toolbar"><label className="search"><Search/><input value={query} onChange={event=>setQuery(event.target.value)} aria-label={`Search ${title}`} placeholder={`Search ${title.toLowerCase()}…`}/></label><button className="button secondary" disabled title="Advanced filters are coming soon"><SlidersHorizontal/>Filter</button></div>{isLoading?<LoadingState/>:error?<ErrorState message={(error as Error).message} retry={()=>void refetch()}/>:rows.length===0?<EmptyState title={`No ${title.toLowerCase()} yet`} description="Create your first record to get started." action={canCreate?<Link className="button primary" to={createPath}><Plus/>{action}</Link>:undefined}/>:visible.length===0?<EmptyState title="No matching results" description="Try a different search."/>:<div className="table-wrap"><table><caption id={tableId}>{title}</caption><thead><tr>{columns.map(column=><th key={column.key}>{column.label}</th>)}</tr></thead><tbody>{visible.map((row,index)=><tr key={String(row.id??index)}>{columns.map(column=><td key={column.key}>{column.key==='status'||column.key==='active'?<span className={`badge ${String(row[column.key]).toLowerCase()}`}>{String(row[column.key])}</span>:Array.isArray(row[column.key])?(row[column.key] as string[]).join(', '):String(row[column.key]??'—')}</td>)}</tr>)}</tbody></table></div>}</section></>;
}
