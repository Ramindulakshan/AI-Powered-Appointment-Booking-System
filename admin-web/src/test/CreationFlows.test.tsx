import {cleanup,fireEvent,render,screen} from '@testing-library/react';
import type {ReactNode} from 'react';
import {QueryClient,QueryClientProvider} from '@tanstack/react-query';
import {MemoryRouter} from 'react-router-dom';
import {afterEach,describe,expect,it,vi} from 'vitest';
import {CreateCustomerPage,CreateServicePage,CreateStaffPage} from '../pages/CreatePages';

function renderPage(node:ReactNode){const client=new QueryClient({defaultOptions:{queries:{retry:false},mutations:{retry:false}}});return render(<QueryClientProvider client={client}><MemoryRouter>{node}</MemoryRouter></QueryClientProvider>)}
function json(body:unknown,status=200){return new Response(JSON.stringify(body),{status,headers:{'Content-Type':'application/json'}})}
afterEach(()=>{cleanup();vi.unstubAllGlobals()});

describe('administrative creation workflows',()=>{
 it('creates a service with integer minor-unit money and an idempotency key',async()=>{const fetchMock=vi.fn().mockResolvedValue(json({id:'service-1',name:'Consultation'} ,201));vi.stubGlobal('fetch',fetchMock);renderPage(<CreateServicePage/>);fireEvent.change(screen.getByLabelText('Service name'),{target:{value:'Consultation'}});fireEvent.change(screen.getByLabelText(/^Price/),{target:{value:'12.50'}});fireEvent.click(screen.getByRole('button',{name:'Create service'}));await screen.findByText('Consultation was created');const[,init]=fetchMock.mock.calls[0] as [string,RequestInit];expect(JSON.parse(String(init.body))).toMatchObject({name:'Consultation',priceMinor:1250,currency:'LKR'});expect((init.headers as Record<string,string>)['Idempotency-Key']).toBeTruthy()});

 it('announces field-level customer validation returned by the API',async()=>{vi.stubGlobal('fetch',vi.fn().mockResolvedValue(json({code:'VALIDATION_FAILED',message:'Request validation failed',fieldErrors:{email:'must be a well-formed email address'}},400)));renderPage(<CreateCustomerPage/>);fireEvent.change(screen.getByLabelText('Full name'),{target:{value:'A Customer'}});fireEvent.change(screen.getByLabelText('Email address'),{target:{value:'customer@example.com'}});fireEvent.click(screen.getByRole('button',{name:'Create customer'}));const alert=await screen.findByRole('alert');expect(alert).toHaveTextContent('Request validation failed');expect(alert).toHaveTextContent('email: must be a well-formed email address')});

 it('creates staff with selected services, time zone, and weekly schedule',async()=>{const fetchMock=vi.fn().mockResolvedValueOnce(json({content:[{id:'service-1',name:'Consultation'}]})).mockResolvedValueOnce(json({id:'staff-1',displayName:'Dr Sam',invitationStatus:'NOT_CONFIGURED'},201));vi.stubGlobal('fetch',fetchMock);renderPage(<CreateStaffPage/>);await screen.findByText('Consultation');fireEvent.change(screen.getByLabelText('Full name'),{target:{value:'Dr Sam'}});fireEvent.change(screen.getByLabelText('Email address'),{target:{value:'sam@example.com'}});fireEvent.click(screen.getByLabelText('Consultation'));fireEvent.click(screen.getByRole('button',{name:'Create staff member'}));await screen.findByText('Dr Sam was created');const[,init]=fetchMock.mock.calls[1] as [string,RequestInit];const body=JSON.parse(String(init.body));expect(body).toMatchObject({email:'sam@example.com',serviceIds:['service-1'],zoneId:expect.any(String)});expect(body.weeklySchedule.MONDAY).toEqual([{start:'09:00',end:'17:00'}])});
});
