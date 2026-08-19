import {Routes,Route} from 'react-router-dom';
import {Layout} from '../components/Layout';
import {LoginPage} from '../features/auth/LoginPage';
import {ForgotPasswordPage} from '../features/auth/ForgotPasswordPage';
import {ResetPasswordPage} from '../features/auth/ResetPasswordPage';
import {ActivateAccountPage} from '../features/auth/ActivateAccountPage';
import {ProtectedRoute} from '../features/auth/ProtectedRoute';
import {Dashboard} from '../pages/Dashboard';
import {ResourcePage} from '../pages/ResourcePage';
import {Insights,Integrations,NotFound,Unauthorized} from '../pages/SpecialPages';
import {CreateCustomerPage,CreateServicePage,CreateStaffPage} from '../pages/CreatePages';

export function App(){return <Routes>
 <Route path="/login" element={<LoginPage/>}/><Route path="/forgot-password" element={<ForgotPasswordPage/>}/><Route path="/reset-password" element={<ResetPasswordPage/>}/><Route path="/activate" element={<ActivateAccountPage/>}/><Route path="/unauthorized" element={<Unauthorized/>}/>
 <Route element={<ProtectedRoute roles={['ADMIN','STAFF']}/>}> <Route element={<Layout/>}>
  <Route index element={<Dashboard/>}/>
  <Route path="appointments" element={<ResourcePage title="Appointments" description="Review and manage every customer visit." path="/admin/appointments" columns={[{key:'id',label:'Reference'},{key:'customerId',label:'Customer'},{key:'serviceId',label:'Service'},{key:'startTime',label:'Date & time'},{key:'status',label:'Status'}]}/>}/>
  <Route path="services" element={<ResourcePage title="Services" description="Define the experiences customers can book." path="/admin/services" createPath="/services/new" columns={[{key:'name',label:'Service'},{key:'durationMinutes',label:'Duration (min)'},{key:'priceMinor',label:'Minor-unit price'},{key:'active',label:'Active'}]}/>}/>
  <Route path="staff" element={<ResourcePage title="Staff" description="Manage providers, specialties, and access." path="/admin/staff" createPath="/staff/new" columns={[{key:'displayName',label:'Team member'},{key:'serviceIds',label:'Services'},{key:'zoneId',label:'Time zone'},{key:'active',label:'Active'}]}/>}/>
  <Route path="customers" element={<ResourcePage title="Customers" description="View relationships and appointment history." path="/admin/customers" createPath="/customers/new" columns={[{key:'fullName',label:'Customer'},{key:'email',label:'Email'},{key:'appointmentCount',label:'Appointments'},{key:'active',label:'Active'}]}/>}/>
  <Route element={<ProtectedRoute roles={['ADMIN']}/>}><Route path="services/new" element={<CreateServicePage/>}/><Route path="staff/new" element={<CreateStaffPage/>}/><Route path="customers/new" element={<CreateCustomerPage/>}/></Route>
  <Route path="availability" element={<ResourcePage title="Availability" description="Coordinate working hours, breaks, and exceptions." path="/admin/availability" columns={[{key:'staffName',label:'Provider'},{key:'date',label:'Date'},{key:'hours',label:'Hours'},{key:'status',label:'Status'}]} action="Add exception"/>}/>
  <Route path="audit" element={<ResourcePage title="Audit history" description="A traceable record of important system actions." path="/admin/audit" columns={[{key:'occurredAt',label:'Time'},{key:'actorId',label:'Actor'},{key:'action',label:'Action'},{key:'targetId',label:'Target'}]} action="Export log"/>}/>
  <Route path="insights" element={<Insights/>}/><Route path="integrations" element={<Integrations/>}/>
  <Route path="settings" element={<ResourcePage title="Settings" description="Configure your workspace and preferences." path="/admin/settings" columns={[]}/>}/>
 </Route></Route><Route path="*" element={<NotFound/>}/>
 </Routes>}
