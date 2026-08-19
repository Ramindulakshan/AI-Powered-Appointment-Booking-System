import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../design.dart';
import '../state.dart';

class ProfileScreen extends StatelessWidget {
  const ProfileScreen({super.key});
  @override
  Widget build(BuildContext context) {
    final user = context.watch<SessionController>().session!.user;
    return ListView(padding: const EdgeInsets.all(AppSpace.lg), children: [
      const PageHeader('Profile', subtitle: 'Your account and preferences.'),
      const SizedBox(height: 24),
      Card(
          child: Padding(
              padding: const EdgeInsets.all(20),
              child: Row(children: [
                CircleAvatar(
                    radius: 30,
                    backgroundColor: AppColors.primarySoft,
                    child: Text(user.name.isEmpty ? 'A' : user.name[0],
                        style: const TextStyle(
                            fontSize: 22,
                            fontWeight: FontWeight.w700,
                            color: AppColors.primary))),
                const SizedBox(width: 16),
                Expanded(
                    child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                      Text(user.name,
                          style: Theme.of(context).textTheme.titleLarge),
                      Text(user.email)
                    ]))
              ]))),
      const SizedBox(height: 20),
      Card(
          child: Column(children: const [
        ListTile(
            leading: Icon(Icons.notifications_none),
            title: Text('Reminders'),
            subtitle: Text('Email and appointment updates'),
            trailing: Icon(Icons.chevron_right)),
        Divider(height: 1),
        ListTile(
            leading: Icon(Icons.language),
            title: Text('Time zone'),
            subtitle: Text('Device time zone'),
            trailing: Icon(Icons.chevron_right)),
        Divider(height: 1),
        ListTile(
            leading: Icon(Icons.shield_outlined),
            title: Text('Privacy & security'),
            trailing: Icon(Icons.chevron_right))
      ])),
      const SizedBox(height: 20),
      OutlinedButton.icon(
          onPressed: () => _logout(context),
          style: OutlinedButton.styleFrom(
              foregroundColor: AppColors.danger,
              minimumSize: const Size.fromHeight(52),
              shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(14))),
          icon: const Icon(Icons.logout),
          label: const Text('Sign out')),
    ]);
  }

  void _logout(BuildContext context) => showDialog<void>(
      context: context,
      builder: (dialogContext) => AlertDialog(
              title: const Text('Sign out?'),
              content: const Text(
                  'You’ll need to sign in again to manage appointments.'),
              actions: [
                TextButton(
                    onPressed: () => Navigator.pop(dialogContext),
                    child: const Text('Stay signed in')),
                FilledButton(
                    onPressed: () {
                      Navigator.pop(dialogContext);
                      context.read<SessionController>().logout();
                    },
                    child: const Text('Sign out'))
              ]));
}
