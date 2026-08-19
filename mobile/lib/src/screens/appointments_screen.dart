import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../design.dart';
import '../models.dart';
import '../state.dart';

class AppointmentsScreen extends StatelessWidget {
  const AppointmentsScreen({super.key});
  @override
  Widget build(BuildContext context) {
    final booking = context.watch<BookingController>();
    return CustomScrollView(slivers: [
      const SliverPadding(
          padding: EdgeInsets.fromLTRB(24, 24, 24, 18),
          sliver: SliverToBoxAdapter(
              child: PageHeader('Your visits',
                  subtitle: 'Upcoming plans and care history.'))),
      if (booking.status == AsyncStatus.loading)
        const SliverFillRemaining(
            child: Center(child: CircularProgressIndicator()))
      else if (booking.status == AsyncStatus.error)
        SliverFillRemaining(
            child: AppStateView(
                icon: Icons.cloud_off_outlined,
                title: 'Couldn’t load appointments',
                message: booking.error ?? 'Check your connection.',
                action: ElevatedButton(
                    onPressed: booking.load, child: const Text('Try again'))))
      else if (booking.appointments.isEmpty)
        const SliverFillRemaining(
            child: AppStateView(
                icon: Icons.calendar_today_outlined,
                title: 'Nothing booked yet',
                message:
                    'Choose a service from Home to reserve your first visit.'))
      else
        SliverPadding(
            padding: const EdgeInsets.fromLTRB(24, 0, 24, 32),
            sliver: SliverList.separated(
                itemCount: booking.appointments.length,
                separatorBuilder: (_, __) => const SizedBox(height: 12),
                itemBuilder: (context, index) =>
                    AppointmentCard(appointment: booking.appointments[index]))),
    ]);
  }
}

class AppointmentCard extends StatelessWidget {
  const AppointmentCard({super.key, required this.appointment});
  final CustomerAppointment appointment;
  @override
  Widget build(BuildContext context) {
    final active = appointment.status == AppointmentStatus.confirmed;
    return Card(
        child: Padding(
            padding: const EdgeInsets.all(20),
            child:
                Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
              Row(children: [
                Expanded(
                    child: Text(appointment.serviceName,
                        style: Theme.of(context).textTheme.titleLarge)),
                Container(
                    padding:
                        const EdgeInsets.symmetric(horizontal: 10, vertical: 5),
                    decoration: BoxDecoration(
                        color: active
                            ? AppColors.primarySoft
                            : const Color(0xFFEEF0EF),
                        borderRadius: BorderRadius.circular(20)),
                    child: Text(appointment.status.name,
                        style: TextStyle(
                            color: active ? AppColors.primary : AppColors.muted,
                            fontWeight: FontWeight.w700)))
              ]),
              const SizedBox(height: 10),
              Text('${appointment.staffName}\n${_date(appointment.start)}',
                  style: Theme.of(context).textTheme.bodyMedium),
              if (active) ...[
                const SizedBox(height: 14),
                const Divider(),
                Row(children: [
                  TextButton.icon(
                      onPressed: () => _reschedule(context),
                      icon: const Icon(Icons.edit_calendar_outlined),
                      label: const Text('Reschedule')),
                  const Spacer(),
                  TextButton(
                      onPressed: () => _cancel(context),
                      child: const Text('Cancel',
                          style: TextStyle(color: AppColors.danger)))
                ])
              ],
            ])));
  }

  String _date(DateTime d) =>
      '${d.day}/${d.month}/${d.year} at ${d.hour.toString().padLeft(2, '0')}:${d.minute.toString().padLeft(2, '0')}';
  Future<void> _reschedule(BuildContext context) async {
    final booking = context.read<BookingController>();
    ServiceOffering? service;
    for (final item in booking.services) {
      if (item.id == appointment.serviceId) {
        service = item;
        break;
      }
    }
    if (service == null) {
      ScaffoldMessenger.of(context).showSnackBar(const SnackBar(
          content: Text('This service is no longer available.')));
      return;
    }
    await booking.selectService(service);
    if (context.mounted) {
      Navigator.push(
          context,
          MaterialPageRoute(
              builder: (_) => RescheduleScreen(appointment: appointment)));
    }
  }

  void _cancel(BuildContext context) => showDialog<void>(
      context: context,
      builder: (dialogContext) => AlertDialog(
              title: const Text('Cancel this appointment?'),
              content: const Text(
                  'This will release the time for another customer.'),
              actions: [
                TextButton(
                    onPressed: () => Navigator.pop(dialogContext),
                    child: const Text('Keep it')),
                FilledButton(
                    onPressed: () async {
                      final booking = context.read<BookingController>();
                      final ok = await booking.cancel(appointment);
                      if (dialogContext.mounted) Navigator.pop(dialogContext);
                      if (context.mounted && !ok) {
                        ScaffoldMessenger.of(context).showSnackBar(SnackBar(
                            content:
                                Text(booking.error ?? 'Could not cancel.')));
                      }
                    },
                    style: FilledButton.styleFrom(
                        backgroundColor: AppColors.danger),
                    child: const Text('Cancel appointment'))
              ]));
}

class RescheduleScreen extends StatelessWidget {
  const RescheduleScreen({super.key, required this.appointment});
  final CustomerAppointment appointment;
  @override
  Widget build(BuildContext context) {
    final booking = context.watch<BookingController>();
    final options = booking.slots
        .where((slot) => slot.staffId == appointment.staffId)
        .toList();
    return Scaffold(
        appBar: AppBar(title: const Text('Choose a new time')),
        body: ListView(padding: const EdgeInsets.all(AppSpace.lg), children: [
          const PageHeader('Reschedule appointment',
              subtitle:
                  'Your current appointment stays reserved until you confirm a new time.'),
          const SizedBox(height: AppSpace.lg),
          if (booking.slotsStatus == AsyncStatus.loading)
            const Center(child: CircularProgressIndicator())
          else if (booking.slotsStatus == AsyncStatus.error)
            AppStateView(
                icon: Icons.cloud_off_outlined,
                title: 'Couldn’t load times',
                message: booking.error ?? 'Try again.')
          else if (options.isEmpty)
            const AppStateView(
                icon: Icons.event_busy_outlined,
                title: 'No alternative times',
                message: 'No times are currently available with this provider.')
          else
            ...options.map((slot) => Card(
                child: ListTile(
                    title: Text(_date(slot.start)),
                    subtitle: Text(slot.staffName),
                    trailing: const Icon(Icons.chevron_right),
                    onTap: () => _confirm(context, booking, slot))))
        ]));
  }

  String _date(DateTime d) =>
      '${d.day}/${d.month}/${d.year} at ${d.hour.toString().padLeft(2, '0')}:${d.minute.toString().padLeft(2, '0')}';
  void _confirm(
          BuildContext context, BookingController booking, TimeSlot slot) =>
      showDialog<void>(
          context: context,
          builder: (dialogContext) => AlertDialog(
                  title: const Text('Confirm new time?'),
                  content: Text(_date(slot.start)),
                  actions: [
                    TextButton(
                        onPressed: () => Navigator.pop(dialogContext),
                        child: const Text('Not yet')),
                    FilledButton(
                        onPressed: () async {
                          final ok = await booking.rescheduleAt(
                              appointment, slot.start);
                          if (dialogContext.mounted) {
                            Navigator.pop(dialogContext);
                          }
                          if (!context.mounted) return;
                          if (ok) {
                            Navigator.pop(context);
                            ScaffoldMessenger.of(context).showSnackBar(
                                const SnackBar(
                                    content: Text('Appointment rescheduled.')));
                          } else {
                            ScaffoldMessenger.of(context).showSnackBar(SnackBar(
                                content: Text(
                                    booking.error ?? 'Could not reschedule.')));
                          }
                        },
                        child: const Text('Confirm change'))
                  ]));
}
