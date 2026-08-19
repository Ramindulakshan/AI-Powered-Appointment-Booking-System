import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../data.dart';
import '../design.dart';
import '../models.dart';
import '../state.dart';

class LoginScreen extends StatefulWidget {
  const LoginScreen({super.key});
  @override
  State<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends State<LoginScreen> {
  final formKey = GlobalKey<FormState>();
  final email = TextEditingController();
  final password = TextEditingController();
  bool hidden = true;
  @override
  void dispose() {
    email.dispose();
    password.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final session = context.watch<SessionController>();
    return Scaffold(
        body: SafeArea(
            child: Center(
                child: SingleChildScrollView(
                    padding: const EdgeInsets.all(AppSpace.lg),
                    child: ConstrainedBox(
                        constraints: const BoxConstraints(maxWidth: 460),
                        child: Column(
                            crossAxisAlignment: CrossAxisAlignment.stretch,
                            children: [
                              const BrandMark(),
                              const SizedBox(height: 48),
                              Text('Care, right on time.',
                                  style: Theme.of(context)
                                      .textTheme
                                      .headlineLarge),
                              const SizedBox(height: 10),
                              Text(
                                  'Sign in to book appointments and keep your care plan moving.',
                                  style: Theme.of(context).textTheme.bodyLarge),
                              const SizedBox(height: 32),
                              Form(
                                  key: formKey,
                                  child: Column(children: [
                                    TextFormField(
                                        key: const Key('login-email'),
                                        controller: email,
                                        keyboardType:
                                            TextInputType.emailAddress,
                                        autofillHints: const [
                                          AutofillHints.email
                                        ],
                                        decoration: const InputDecoration(
                                            labelText: 'Email address',
                                            prefixIcon:
                                                Icon(Icons.mail_outline)),
                                        validator: (value) =>
                                            value != null && value.contains('@')
                                                ? null
                                                : 'Enter a valid email.'),
                                    const SizedBox(height: 14),
                                    TextFormField(
                                        key: const Key('login-password'),
                                        controller: password,
                                        obscureText: hidden,
                                        autofillHints: const [
                                          AutofillHints.password
                                        ],
                                        decoration: InputDecoration(
                                            labelText: 'Password',
                                            prefixIcon:
                                                const Icon(Icons.lock_outline),
                                            suffixIcon: IconButton(
                                                onPressed: () => setState(
                                                    () => hidden = !hidden),
                                                icon: Icon(hidden
                                                    ? Icons.visibility_outlined
                                                    : Icons
                                                        .visibility_off_outlined))),
                                        validator: (value) => (value?.length ??
                                                    0) >=
                                                10
                                            ? null
                                            : 'Use at least 10 characters.'),
                                  ])),
                              Align(
                                  alignment: Alignment.centerRight,
                                  child: TextButton(
                                      onPressed: () => Navigator.of(context)
                                          .push(MaterialPageRoute(
                                              builder: (_) =>
                                                  const ForgotPasswordScreen())),
                                      child: const Text('Forgot password?'))),
                              if (session.error != null)
                                Padding(
                                    padding: const EdgeInsets.only(bottom: 12),
                                    child: Text(session.error!,
                                        style: TextStyle(
                                            color: Theme.of(context)
                                                .colorScheme
                                                .error))),
                              ElevatedButton(
                                  key: const Key('login-submit'),
                                  onPressed:
                                      session.status == AsyncStatus.loading
                                          ? null
                                          : () {
                                              if (formKey.currentState!
                                                  .validate()) {
                                                session.login(
                                                    email.text, password.text);
                                              }
                                            },
                                  child: session.status == AsyncStatus.loading
                                      ? const SizedBox.square(
                                          dimension: 20,
                                          child: CircularProgressIndicator(
                                              strokeWidth: 2,
                                              color: Colors.white))
                                      : const Text('Sign in')),
                              const SizedBox(height: 12),
                              OutlinedButton(
                                  onPressed: () => Navigator.of(context).push(
                                      MaterialPageRoute(
                                          builder: (_) =>
                                              const RegisterScreen())),
                                  style: OutlinedButton.styleFrom(
                                      minimumSize: const Size.fromHeight(52),
                                      shape: RoundedRectangleBorder(
                                          borderRadius:
                                              BorderRadius.circular(14))),
                                  child: const Text('Create an account')),
                              const SizedBox(height: 28),
                              const Text(
                                  'Your session is stored securely on this device.',
                                  textAlign: TextAlign.center,
                                  style: TextStyle(color: AppColors.muted)),
                            ]))))));
  }
}

class RegisterScreen extends StatefulWidget {
  const RegisterScreen({super.key});
  @override
  State<RegisterScreen> createState() => _RegisterScreenState();
}

class _RegisterScreenState extends State<RegisterScreen> {
  final key = GlobalKey<FormState>();
  final name = TextEditingController();
  final email = TextEditingController();
  final password = TextEditingController();
  @override
  void dispose() {
    name.dispose();
    email.dispose();
    password.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => Scaffold(
      appBar: AppBar(),
      body: SingleChildScrollView(
          padding: const EdgeInsets.all(AppSpace.lg),
          child: Form(
              key: key,
              child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Text('Create your account',
                        style: Theme.of(context).textTheme.headlineLarge),
                    const SizedBox(height: 8),
                    const Text('A few details and you’ll be ready to book.'),
                    const SizedBox(height: 30),
                    TextFormField(
                        controller: name,
                        decoration:
                            const InputDecoration(labelText: 'Full name'),
                        validator: (v) => (v?.trim().length ?? 0) > 1
                            ? null
                            : 'Enter your name.'),
                    const SizedBox(height: 14),
                    TextFormField(
                        controller: email,
                        keyboardType: TextInputType.emailAddress,
                        decoration: const InputDecoration(labelText: 'Email'),
                        validator: (v) => v?.contains('@') == true
                            ? null
                            : 'Enter a valid email.'),
                    const SizedBox(height: 14),
                    TextFormField(
                        controller: password,
                        obscureText: true,
                        decoration: const InputDecoration(
                            labelText: 'Password',
                            helperText: 'At least 10 characters'),
                        validator: (v) => (v?.length ?? 0) >= 10
                            ? null
                            : 'Use at least 10 characters.'),
                    const SizedBox(height: 24),
                    ElevatedButton(
                        onPressed: () async {
                          if (key.currentState!.validate() &&
                              await context.read<SessionController>().register(
                                  name.text, email.text, password.text) &&
                              context.mounted) {
                            Navigator.pop(context);
                          }
                        },
                        child: const Text('Create account'))
                  ]))));
}

class ForgotPasswordScreen extends StatefulWidget {
  const ForgotPasswordScreen({super.key});
  @override
  State<ForgotPasswordScreen> createState() => _ForgotPasswordScreenState();
}

class _ForgotPasswordScreenState extends State<ForgotPasswordScreen> {
  final email = TextEditingController();
  bool sent = false;
  @override
  void dispose() {
    email.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => Scaffold(
      appBar: AppBar(),
      body: Padding(
          padding: const EdgeInsets.all(AppSpace.lg),
          child: sent
              ? AppStateView(
                  icon: Icons.mark_email_read_outlined,
                  title: 'Check your inbox',
                  message:
                      'If that account exists, password reset instructions are on their way.',
                  action: ElevatedButton(
                      onPressed: () => Navigator.push(
                          context,
                          MaterialPageRoute(
                              builder: (_) => const ResetPasswordScreen())),
                      child: const Text('Enter reset token')))
              : Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                      Text('Reset your password',
                          style: Theme.of(context).textTheme.headlineLarge),
                      const SizedBox(height: 12),
                      const Text(
                          'We’ll send a secure reset link to your email address.'),
                      const SizedBox(height: 28),
                      TextField(
                          controller: email,
                          keyboardType: TextInputType.emailAddress,
                          decoration: const InputDecoration(
                              labelText: 'Email address')),
                      const SizedBox(height: 20),
                      ElevatedButton(
                          onPressed: () async {
                            try {
                              await context
                                  .read<AppointmentRepository>()
                                  .requestPasswordReset(email.text);
                              setState(() => sent = true);
                            } catch (e) {
                              if (context.mounted) {
                                ScaffoldMessenger.of(context).showSnackBar(
                                    SnackBar(content: Text(e.toString())));
                              }
                            }
                          },
                          child: const Text('Send reset link'))
                    ])));
}

class ResetPasswordScreen extends StatefulWidget {
  const ResetPasswordScreen({super.key});
  @override
  State<ResetPasswordScreen> createState() => _ResetPasswordScreenState();
}

class _ResetPasswordScreenState extends State<ResetPasswordScreen> {
  final formKey = GlobalKey<FormState>();
  final token = TextEditingController();
  final password = TextEditingController();
  bool busy = false;
  @override
  void dispose() {
    token.dispose();
    password.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => Scaffold(
      appBar: AppBar(),
      body: SafeArea(
          child: SingleChildScrollView(
              padding: const EdgeInsets.all(AppSpace.lg),
              child: Center(
                  child: ConstrainedBox(
                      constraints: const BoxConstraints(maxWidth: 460),
                      child: Form(
                          key: formKey,
                          child: Column(
                              crossAxisAlignment: CrossAxisAlignment.stretch,
                              children: [
                                Text('Choose a new password',
                                    style: Theme.of(context)
                                        .textTheme
                                        .headlineLarge),
                                const SizedBox(height: 24),
                                TextFormField(
                                    controller: token,
                                    decoration: const InputDecoration(
                                        labelText: 'Reset token'),
                                    validator: (value) =>
                                        value?.trim().isNotEmpty == true
                                            ? null
                                            : 'Enter the reset token.'),
                                const SizedBox(height: 14),
                                TextFormField(
                                    controller: password,
                                    obscureText: true,
                                    decoration: const InputDecoration(
                                        labelText: 'New password'),
                                    validator: (value) =>
                                        (value?.length ?? 0) >= 10
                                            ? null
                                            : 'Use at least 10 characters.'),
                                const SizedBox(height: 24),
                                ElevatedButton(
                                    onPressed: busy
                                        ? null
                                        : () async {
                                            if (!formKey.currentState!
                                                .validate()) {
                                              return;
                                            }
                                            setState(() => busy = true);
                                            try {
                                              await context
                                                  .read<AppointmentRepository>()
                                                  .resetPassword(token.text,
                                                      password.text);
                                              if (context.mounted) {
                                                Navigator.popUntil(context,
                                                    (route) => route.isFirst);
                                                ScaffoldMessenger.of(context)
                                                    .showSnackBar(const SnackBar(
                                                        content: Text(
                                                            'Password updated. Sign in with your new password.')));
                                              }
                                            } catch (error) {
                                              if (context.mounted) {
                                                ScaffoldMessenger.of(context)
                                                    .showSnackBar(SnackBar(
                                                        content: Text(
                                                            error.toString())));
                                              }
                                            } finally {
                                              if (mounted) {
                                                setState(() => busy = false);
                                              }
                                            }
                                          },
                                    child: Text(
                                        busy ? 'Updating…' : 'Update password'))
                              ])))))));
}
