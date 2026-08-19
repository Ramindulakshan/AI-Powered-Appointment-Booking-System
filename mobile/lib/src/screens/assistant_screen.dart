import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../data.dart';
import '../design.dart';
import '../models.dart';
import '../state.dart';

class AssistantScreen extends StatefulWidget {
  const AssistantScreen({super.key});
  @override
  State<AssistantScreen> createState() => _AssistantScreenState();
}

class _AssistantScreenState extends State<AssistantScreen> {
  final input = TextEditingController();
  final messages = <AssistantMessage>[
    const AssistantMessage(
        text:
            'Hi — choose a service on Home, then I can check tomorrow’s live availability and prepare a booking for confirmation.',
        fromCustomer: false)
  ];
  List<TimeSlot> options = [];
  bool thinking = false;
  @override
  void dispose() {
    input.dispose();
    super.dispose();
  }

  Future<void> send() async {
    final text = input.text.trim();
    if (text.isEmpty) return;
    setState(() {
      messages.add(AssistantMessage(text: text, fromCustomer: true));
      input.clear();
      thinking = true;
      options = [];
    });
    await _request(text);
  }

  Future<void> _request(String text, {DateTime? selected}) async {
    try {
      final booking = context.read<BookingController>();
      final response = await context
          .read<AppointmentRepository>()
          .assistantChat(text,
              serviceId: booking.selectedService?.id,
              selectedStartTime: selected);
      if (!mounted) return;
      final raw = response['options'] as List<dynamic>? ?? const [];
      setState(() {
        options = raw
            .map((item) => TimeSlot.fromJson(item as Map<String, dynamic>))
            .toList();
        messages.add(AssistantMessage(
            text: response['message'] as String? ??
                'I could not prepare a response.',
            fromCustomer: false,
            requiresConfirmation:
                response['requiresConfirmation'] as bool? ?? false,
            pendingActionId: response['pendingActionId'] as String?));
      });
    } catch (e) {
      if (!mounted) return;
      setState(() => messages.add(const AssistantMessage(
          text: 'I couldn’t reach the booking service. Please try again.',
          fromCustomer: false)));
    } finally {
      if (mounted) setState(() => thinking = false);
    }
  }

  Future<void> choose(TimeSlot slot) async {
    setState(() {
      thinking = true;
      options = [];
    });
    await _request('Prepare this appointment for my confirmation.',
        selected: slot.start);
  }

  Future<void> confirm(AssistantMessage message) async {
    final id = message.pendingActionId;
    if (id == null) return;
    setState(() => thinking = true);
    try {
      final appointment =
          await context.read<AppointmentRepository>().confirmAssistant(id);
      if (!mounted) return;
      context.read<BookingController>().addAppointment(appointment);
      setState(() => messages.add(const AssistantMessage(
          text: 'Confirmed. Your appointment is now in Your visits.',
          fromCustomer: false)));
    } catch (e) {
      if (mounted) {
        setState(() => messages
            .add(AssistantMessage(text: e.toString(), fromCustomer: false)));
      }
    } finally {
      if (mounted) setState(() => thinking = false);
    }
  }

  @override
  Widget build(BuildContext context) => Column(children: [
        const Padding(
            padding: EdgeInsets.fromLTRB(24, 24, 24, 14),
            child: PageHeader('Care assistant',
                subtitle: 'Grounded suggestions. You stay in control.')),
        Expanded(
            child: ListView(
                padding:
                    const EdgeInsets.symmetric(horizontal: 18, vertical: 10),
                children: [
              ...messages.map((message) => Align(
                  alignment: message.fromCustomer
                      ? Alignment.centerRight
                      : Alignment.centerLeft,
                  child: Container(
                      margin: const EdgeInsets.only(bottom: 12),
                      padding: const EdgeInsets.all(15),
                      constraints: const BoxConstraints(maxWidth: 330),
                      decoration: BoxDecoration(
                          color: message.fromCustomer
                              ? AppColors.primary
                              : Colors.white,
                          borderRadius: BorderRadius.circular(18),
                          border: message.fromCustomer
                              ? null
                              : Border.all(color: const Color(0xFFE4E8E5))),
                      child: Column(
                          crossAxisAlignment: CrossAxisAlignment.stretch,
                          children: [
                            Text(message.text,
                                style: TextStyle(
                                    color: message.fromCustomer
                                        ? Colors.white
                                        : AppColors.ink,
                                    height: 1.45)),
                            if (message.requiresConfirmation) ...[
                              const SizedBox(height: 12),
                              FilledButton(
                                  onPressed:
                                      thinking ? null : () => confirm(message),
                                  child: const Text('Confirm booking'))
                            ]
                          ])))),
              if (options.isNotEmpty) ...[
                const Padding(
                    padding: EdgeInsets.only(bottom: 8),
                    child: Text('Live options',
                        style: TextStyle(fontWeight: FontWeight.w700))),
                ...options.map((slot) => Card(
                    child: ListTile(
                        title: Text(
                            '${slot.start.day}/${slot.start.month} at ${slot.start.hour.toString().padLeft(2, '0')}:${slot.start.minute.toString().padLeft(2, '0')}'),
                        subtitle: Text(slot.staffName),
                        onTap: thinking ? null : () => choose(slot),
                        trailing: const Icon(Icons.chevron_right))))
              ],
              if (thinking)
                const Align(
                    alignment: Alignment.centerLeft,
                    child: Padding(
                        padding: EdgeInsets.all(12),
                        child: CircularProgressIndicator(strokeWidth: 2)))
            ])),
        SafeArea(
            top: false,
            child: Padding(
                padding: const EdgeInsets.fromLTRB(16, 8, 16, 14),
                child: Row(children: [
                  Expanded(
                      child: TextField(
                          controller: input,
                          textInputAction: TextInputAction.send,
                          onSubmitted: (_) => send(),
                          decoration: const InputDecoration(
                              hintText: 'Ask about an appointment…'))),
                  const SizedBox(width: 8),
                  IconButton.filled(
                      onPressed: thinking ? null : send,
                      icon: const Icon(Icons.arrow_upward_rounded),
                      tooltip: 'Send')
                ]))),
      ]);
}
