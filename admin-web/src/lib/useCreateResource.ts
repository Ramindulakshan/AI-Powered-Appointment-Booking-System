import {useRef} from 'react';
import {useMutation,useQueryClient} from '@tanstack/react-query';
import {api} from './api';

export function useCreateResource<TResponse,TRequest>(path:string,queryKey:string){
 const client=useQueryClient();
 const idempotencyKey=useRef(globalThis.crypto?.randomUUID?.()??`${Date.now()}-${Math.random()}`);
 return useMutation({
  mutationFn:(request:TRequest)=>api<TResponse>(path,{method:'POST',headers:{'Idempotency-Key':idempotencyKey.current},body:JSON.stringify(request)}),
  onSuccess:async()=>{await client.invalidateQueries({queryKey:[queryKey]})},
 });
}
