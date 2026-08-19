import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import 'src/app.dart';
import 'src/data.dart';
import 'src/state.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  final api = AppointmentApi.fromEnvironment();
  runApp(
    MultiProvider(
      providers: [
        Provider<AppointmentRepository>(
          create: (_) => AppointmentRepository(api),
        ),
        ChangeNotifierProvider(
          create: (context) => SessionController(
            context.read<AppointmentRepository>(),
            const SecureSessionStore(),
          )..restore(),
        ),
        ChangeNotifierProvider(
          create: (context) => BookingController(
            context.read<AppointmentRepository>(),
          ),
        ),
      ],
      child: const AppointmentApp(),
    ),
  );
}
