const BASE_URL=(import.meta.env.VITE_API_BASE_URL as string|undefined)?.replace(/\/$/,'')??'http://localhost:8080/api/v1';
export class ApiError extends Error{constructor(public status:number,message:string,public code='UNKNOWN',public fieldErrors:Record<string,string>={}){super(message)}}
let accessToken:string|null=null;
let refreshPromise:Promise<string|null>|null=null;
let sessionExpired:()=>void=()=>{};
export const setAccessToken=(token:string|null)=>{accessToken=token};
export const setSessionExpiredHandler=(handler:()=>void)=>{sessionExpired=handler};

async function problem(response:Response){let value={message:'Something went wrong',code:'UNKNOWN',fieldErrors:{}} as {message:string;code:string;fieldErrors:Record<string,string>};try{const body=await response.json() as Partial<typeof value>;value={message:body.message??value.message,code:body.code??value.code,fieldErrors:body.fieldErrors??{}}}catch{/* empty response */}return value}
async function renew(){if(refreshPromise)return refreshPromise;refreshPromise=fetch(`${BASE_URL}/auth/refresh`,{method:'POST',credentials:'include',headers:{'Content-Type':'application/json'}}).then(async response=>{if(!response.ok){const value=await problem(response);throw new ApiError(response.status,value.message,value.code,value.fieldErrors)}const body=await response.json() as {accessToken:string};accessToken=body.accessToken;return body.accessToken}).catch(()=>{accessToken=null;sessionExpired();return null}).finally(()=>{refreshPromise=null});return refreshPromise}

export async function api<T>(path:string,init:RequestInit={},allowRefresh=true):Promise<T>{const response=await fetch(`${BASE_URL}${path}`,{...init,credentials:'include',headers:{'Content-Type':'application/json',...(accessToken?{Authorization:`Bearer ${accessToken}`} :{}),...init.headers}});if(response.status===401&&allowRefresh&&!path.startsWith('/auth/')){const token=await renew();if(token)return api<T>(path,init,false)}if(!response.ok){const value=await problem(response);throw new ApiError(response.status,value.message,value.code,value.fieldErrors)}if(response.status===204)return undefined as T;return response.json() as Promise<T>}
