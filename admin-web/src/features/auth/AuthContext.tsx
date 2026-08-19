import {createContext,useCallback,useContext,useEffect,useMemo,useState,type ReactNode} from 'react';
import {api,setAccessToken,setSessionExpiredHandler} from '../../lib/api';

export type Role='ADMIN'|'STAFF'|'CUSTOMER';
export type User={id:string;fullName:string;email:string;roles:Role[]};
type AuthResponse={accessToken:string;expiresIn:number;user:User};
type AuthValue={user:User|null;loading:boolean;login:(email:string,password:string)=>Promise<void>;logout:()=>Promise<void>};
const AuthContext=createContext<AuthValue|null>(null);

export function AuthProvider({children}:{children:ReactNode}){const[user,setUser]=useState<User|null>(null);const[loading,setLoading]=useState(true);
 const restore=useCallback(async()=>{try{const result=await api<AuthResponse>('/auth/refresh',{method:'POST'});setAccessToken(result.accessToken);setUser(result.user)}catch{setAccessToken(null);setUser(null)}finally{setLoading(false)}},[]);
 useEffect(()=>{void restore()},[restore]);
 useEffect(()=>{setSessionExpiredHandler(()=>{setAccessToken(null);setUser(null)});return()=>setSessionExpiredHandler(()=>{})},[]);
 useEffect(()=>{if(!user)return;const timer=window.setInterval(()=>{void api<AuthResponse>('/auth/refresh',{method:'POST'}).then(result=>{setAccessToken(result.accessToken);setUser(result.user)}).catch(()=>{setAccessToken(null);setUser(null)})},10*60*1000);return()=>window.clearInterval(timer)},[user]);
 const login=async(email:string,password:string)=>{const result=await api<AuthResponse>('/auth/login',{method:'POST',headers:{'X-Client-Type':'browser'},body:JSON.stringify({email,password})});if(!result.user.roles.some(role=>role==='ADMIN'||role==='STAFF')){await api('/auth/logout',{method:'POST'});throw new Error('Only administrator and staff accounts can access this workspace.')}setAccessToken(result.accessToken);setUser(result.user)};
 const logout=async()=>{try{await api('/auth/logout',{method:'POST'})}finally{setAccessToken(null);setUser(null)}};
 const value=useMemo(()=>({user,loading,login,logout}),[user,loading]);return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>}
// Context hooks intentionally live beside their provider so there is one auth boundary.
// eslint-disable-next-line react-refresh/only-export-components
export function useAuth(){const value=useContext(AuthContext);if(!value)throw new Error('useAuth must be inside AuthProvider');return value}
