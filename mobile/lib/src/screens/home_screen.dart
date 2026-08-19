import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../design.dart';
import '../models.dart';
import '../state.dart';

class HomeScreen extends StatelessWidget {
  const HomeScreen({super.key});
  @override
  Widget build(BuildContext context) {
    final booking = context.watch<BookingController>();
    final name = context
            .watch<SessionController>()
            .session
            ?.user
            .name
            .split(' ')
            .first ??
        'there';
    return RefreshIndicator(
        onRefresh: booking.load,
        child: CustomScrollView(slivers: [
          SliverPadding(
              padding: const EdgeInsets.fromLTRB(
                  AppSpace.lg, AppSpace.lg, AppSpace.lg, 0),
              sliver: SliverToBoxAdapter(
                  child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                    const BrandMark(),
                    const SizedBox(height: 32),
                    Text('Good day, $name',
                        style: Theme.of(context).textTheme.headlineLarge),
                    const SizedBox(height: 8),
                    Text('Let’s find time for what matters.',
                        style: Theme.of(context).textTheme.bodyLarge),
                    const SizedBox(height: 24),
                    Card(
                        color: AppColors.primary,
                        child: Padding(
                            padding: const EdgeInsets.all(AppSpace.lg),
                            child: Row(children: [
                              const Expanded(
                                  child: Column(
                                      crossAxisAlignment:
                                          CrossAxisAlignment.start,
                                      children: [
                                    Text('Book with confidence',
                                        style: TextStyle(
                                            color: Colors.white,
                                            fontSize: 20,
                                            fontWeight: FontWeight.w700)),
                                    SizedBox(height: 8),
                                    Text(
                                        'Live availability, thoughtful reminders, no phone calls.',
                                        style: TextStyle(
                                            color: Color(0xFFD9EEEB),
                                            height: 1.4))
                                  ])),
                              const SizedBox(width: 14),
                              Icon(Icons.event_available_rounded,
                                  size: 52, color: AppColors.accent)
                            ]))),
                    const SizedBox(height: 28),
                    const PageHeader('Services',
                        subtitle: 'Choose the care that fits today.'),
                    const SizedBox(height: 14),
                  ]))),
          if (booking.status == AsyncStatus.loading)
            const SliverFillRemaining(
                child: Center(child: CircularProgressIndicator()))
          else if (booking.status == AsyncStatus.error)
            SliverFillRemaining(
                child: AppStateView(
                    icon: Icons.cloud_off_outlined,
                    title: 'Couldn’t load services',
                    message: booking.error ?? 'Check your connection.',
                    action: ElevatedButton(
                        onPressed: booking.load,
                        child: const Text('Try again'))))
          else if (booking.services.isEmpty)
            const SliverFillRemaining(
                child: AppStateView(
                    icon: Icons.search_off_rounded,
                    title: 'No services yet',
                    message:
                        'New services will appear here when they become available.'))
          else
            SliverPadding(
                padding: const EdgeInsets.fromLTRB(
                    AppSpace.lg, 0, AppSpace.lg, AppSpace.xl),
                sliver: SliverList.separated(
                    itemCount: booking.services.length,
                    separatorBuilder: (_, __) => const SizedBox(height: 12),
                    itemBuilder: (context, index) =>
                        ServiceCard(service: booking.services[index]))),
        ]));
  }
}

class ServiceCard extends StatelessWidget {
  const ServiceCard({super.key, required this.service});
  final ServiceOffering service;
  @override
  Widget build(BuildContext context) => Card(
      child: InkWell(
          borderRadius: BorderRadius.circular(20),
          onTap: () async {
            await context.read<BookingController>().selectService(service);
            if (context.mounted) {
              Navigator.push(
                  context,
                  MaterialPageRoute(
                      builder: (_) => BookingScreen(service: service)));
            }
          },
          child: Padding(
              padding: const EdgeInsets.all(20),
              child: Row(children: [
                Container(
                    width: 48,
                    height: 48,
                    decoration: const BoxDecoration(
                        color: AppColors.primarySoft,
                        borderRadius: BorderRadius.all(Radius.circular(14))),
                    child: const Icon(Icons.favorite_border_rounded,
                        color: AppColors.primary)),
                const SizedBox(width: 16),
                Expanded(
                    child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                      Text(service.name,
                          style: Theme.of(context).textTheme.titleLarge),
                      const SizedBox(height: 5),
                      Text(service.description),
                      const SizedBox(height: 10),
                      Text(
                          '${service.durationMinutes} min  •  ${service.currency} ${(service.priceMinor / 100).toStringAsFixed(0)}',
                          style: const TextStyle(
                              color: AppColors.primary,
                              fontWeight: FontWeight.w700))
                    ])),
                const Icon(Icons.arrow_forward_ios_rounded,
                    size: 16, color: AppColors.muted),
              ]))));
}

class BookingScreen extends StatelessWidget {
  const BookingScreen({super.key, required this.service});
  final ServiceOffering service;
  @override
  Widget build(BuildContext context) {
    final booking = context.watch<BookingController>();
    return Scaffold(
        appBar: AppBar(title: const Text('Select a time')),
        body: ListView(padding: const EdgeInsets.all(AppSpace.lg), children: [
          PageHeader(service.name,
              subtitle:
                  '${service.durationMinutes} minutes with a trusted specialist'),
          const SizedBox(height: 24),
          Text('Tomorrow', style: Theme.of(context).textTheme.titleLarge),
          const SizedBox(height: 12),
          if (booking.slotsStatus == AsyncStatus.loading)
            const Center(
                child: Padding(
                    padding: EdgeInsets.all(AppSpace.xl),
                    child: CircularProgressIndicator()))
          else if (booking.slotsStatus == AsyncStatus.error)
            AppStateView(
                icon: Icons.cloud_off_outlined,
                title: 'Couldn’t load times',
                message: booking.error ?? 'Check your connection.',
                action: ElevatedButton(
                    onPressed: () => booking.selectService(service),
                    child: const Text('Try again')))
          else if (booking.slots.isEmpty)
            const AppStateView(
                icon: Icons.event_busy_outlined,
                title: 'No times available',
                message: 'Try another service or check back soon.')
          else
            ...booking.slots.map((slot) => Padding(
                padding: const EdgeInsets.only(bottom: 10),
                child: Card(
                    child: ListTile(
                        contentPadding: const EdgeInsets.symmetric(
                            horizontal: 18, vertical: 8),
                        leading: const CircleAvatar(
                            backgroundColor: AppColors.primarySoft,
                            child:
                                Icon(Icons.schedule, color: AppColors.primary)),
                        title: Text(_time(slot.start),
                            style:
                                const TextStyle(fontWeight: FontWeight.w700)),
                        subtitle: Text(slot.staffName),
                        trailing: const Icon(Icons.chevron_right),
                        onTap: () => _confirm(context, booking, slot))))),
        ]));
  }

  static String _time(DateTime value) {
    final hour = value.hour % 12 == 0 ? 12 : value.hour % 12;
    return '$hour:${value.minute.toString().padLeft(2, '0')} ${value.hour >= 12 ? 'PM' : 'AM'}';
  }

  void _confirm(
          BuildContext context, BookingController booking, TimeSlot slot) =>
      showModalBottomSheet<void>(
          context: context,
          showDragHandle: true,
          builder: (sheetContext) => Padding(
              padding: const EdgeInsets.fromLTRB(24, 8, 24, 32),
              child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Text('Confirm appointment',
                        style: Theme.of(context).textTheme.headlineSmall),
                    const SizedBox(height: 12),
                    Text(
                        '${service.name}\n${slot.staffName} • ${_time(slot.start)}'),
                    const SizedBox(height: 24),
                    ElevatedButton(
                        onPressed: () async {
                          final ok = await booking.book(slot);
                          if (!sheetContext.mounted) return;
                          Navigator.pop(sheetContext);
                          if (!context.mounted) return;
                          if (ok) {
                            Navigator.pop(context);
                            ScaffoldMessenger.of(context).showSnackBar(
                                const SnackBar(
                                    content: Text('Appointment confirmed.')));
                          } else {
                            ScaffoldMessenger.of(context).showSnackBar(SnackBar(
                                content:
                                    Text(booking.error ?? 'Booking failed.')));
                          }
                        },
                        child: const Text('Confirm booking')),
                    TextButton(
                        onPressed: () => Navigator.pop(sheetContext),
                        child: const Text('Not yet'))
                  ])));
}
