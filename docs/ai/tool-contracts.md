# Assistant Tool Contracts

Allow-listed tools:

- `searchServices(query)`
- `findAvailableSlots(serviceId, dateRange, staffId?, timezone)`
- `listMyAppointments(status?, dateRange?)`
- `prepareBooking(serviceId, staffId, startTime, note?)`
- `prepareReschedule(appointmentId, startTime)`
- `prepareCancellation(appointmentId, reason?)`
- `confirmPendingAction(pendingActionId)`

Every tool derives the customer from the authenticated principal. Prepare calls
return short-lived actions. Confirmation reauthorizes ownership and revalidates
availability. Results are typed and errors expose sanitized, stable codes.

