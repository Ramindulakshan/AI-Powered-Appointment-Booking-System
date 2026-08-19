import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import 'design.dart';
import 'models.dart';
import 'screens/auth_screens.dart';
import 'screens/customer_shell.dart';
import 'state.dart';

class AppointmentApp extends StatelessWidget {
  const AppointmentApp({super.key});
  @override
  Widget build(BuildContext context) => MaterialApp(
        title: 'Serene Appointments',
        debugShowCheckedModeBanner: false,
        theme: buildTheme(),
        home: Consumer<SessionController>(builder: (context, session, _) {
          if (session.status == AsyncStatus.loading) {
            return const _LaunchScreen();
          }
          return session.session == null
              ? const LoginScreen()
              : const CustomerShell();
        }),
      );
}

class _LaunchScreen extends StatelessWidget {
  const _LaunchScreen();
  @override
  Widget build(BuildContext context) => const Scaffold(
          body: Center(
              child: Column(mainAxisSize: MainAxisSize.min, children: [
        BrandMark(),
        SizedBox(height: 28),
        CircularProgressIndicator()
      ])));
}
