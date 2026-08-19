import 'package:appointment_booking/src/app.dart';
import 'package:appointment_booking/src/data.dart';
import 'package:appointment_booking/src/models.dart';
import 'package:appointment_booking/src/state.dart';
import 'package:flutter/material.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:provider/provider.dart';

class AuthRepository extends AppointmentRepository {
  AuthRepository() : super(AppointmentApi('http://localhost'));
  @override
  Future<AuthSession> login(String email, String password) async => AuthSession(
      accessToken: 'access',
      refreshToken: 'refresh',
      user: UserProfile(id: '1', name: 'Alex Morgan', email: email));
  @override
  Future<List<ServiceOffering>> services() async => [];
  @override
  Future<List<CustomerAppointment>> appointments() async => [];
}

void main() {
  setUp(() => FlutterSecureStorage.setMockInitialValues({}));
  testWidgets('valid login opens guarded customer shell', (tester) async {
    final repository = AuthRepository();
    await tester.pumpWidget(MultiProvider(providers: [
      Provider<AppointmentRepository>.value(value: repository),
      ChangeNotifierProvider(
          create: (_) =>
              SessionController(repository, const SecureSessionStore())
                ..restore()),
      ChangeNotifierProvider(create: (_) => BookingController(repository))
    ], child: const AppointmentApp()));
    await tester.pumpAndSettle();
    await tester.enterText(
        find.byKey(const Key('login-email')), 'alex@example.com');
    await tester.enterText(
        find.byKey(const Key('login-password')), 'password123');
    await tester.tap(find.byKey(const Key('login-submit')));
    await tester.pumpAndSettle();
    expect(find.textContaining('Good day'), findsOneWidget);
  });
  testWidgets('invalid email is rejected at boundary', (tester) async {
    final repository = AuthRepository();
    await tester.pumpWidget(MultiProvider(providers: [
      Provider<AppointmentRepository>.value(value: repository),
      ChangeNotifierProvider(
          create: (_) =>
              SessionController(repository, const SecureSessionStore())
                ..restore()),
      ChangeNotifierProvider(create: (_) => BookingController(repository))
    ], child: const AppointmentApp()));
    await tester.pumpAndSettle();
    await tester.enterText(find.byKey(const Key('login-email')), 'invalid');
    await tester.tap(find.byKey(const Key('login-submit')));
    await tester.pump();
    expect(find.text('Enter a valid email.'), findsOneWidget);
  });
}
