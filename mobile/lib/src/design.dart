import 'package:flutter/material.dart';

abstract final class AppColors {
  static const ink = Color(0xFF17212B);
  static const muted = Color(0xFF66727F);
  static const primary = Color(0xFF176B63);
  static const primarySoft = Color(0xFFE1F2EF);
  static const accent = Color(0xFFD69B52);
  static const canvas = Color(0xFFF6F7F4);
  static const surface = Colors.white;
  static const danger = Color(0xFFB43C46);
}

abstract final class AppSpace {
  static const xs = 4.0;
  static const sm = 8.0;
  static const md = 16.0;
  static const lg = 24.0;
  static const xl = 32.0;
}

ThemeData buildTheme() {
  final scheme = ColorScheme.fromSeed(
      seedColor: AppColors.primary,
      brightness: Brightness.light,
      surface: AppColors.surface,
      error: AppColors.danger);
  final base = ThemeData(
      useMaterial3: true,
      colorScheme: scheme,
      scaffoldBackgroundColor: AppColors.canvas);
  return base.copyWith(
    textTheme: base.textTheme.copyWith(
      headlineLarge: const TextStyle(
          fontSize: 34,
          fontWeight: FontWeight.w700,
          height: 1.1,
          color: AppColors.ink),
      headlineSmall: const TextStyle(
          fontSize: 24, fontWeight: FontWeight.w700, color: AppColors.ink),
      titleLarge: const TextStyle(
          fontSize: 19, fontWeight: FontWeight.w700, color: AppColors.ink),
      bodyLarge:
          const TextStyle(fontSize: 16, height: 1.5, color: AppColors.ink),
      bodyMedium:
          const TextStyle(fontSize: 14, height: 1.45, color: AppColors.muted),
    ),
    cardTheme: const CardThemeData(
        color: AppColors.surface,
        elevation: 0,
        margin: EdgeInsets.zero,
        shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.all(Radius.circular(20)),
            side: BorderSide(color: Color(0xFFE4E8E5)))),
    inputDecorationTheme: const InputDecorationTheme(
        filled: true,
        fillColor: AppColors.surface,
        border: OutlineInputBorder(
            borderRadius: BorderRadius.all(Radius.circular(14)),
            borderSide: BorderSide(color: Color(0xFFDDE3DF))),
        enabledBorder: OutlineInputBorder(
            borderRadius: BorderRadius.all(Radius.circular(14)),
            borderSide: BorderSide(color: Color(0xFFDDE3DF))),
        contentPadding: EdgeInsets.symmetric(horizontal: 16, vertical: 16)),
    elevatedButtonTheme: ElevatedButtonThemeData(
        style: ElevatedButton.styleFrom(
            backgroundColor: AppColors.primary,
            foregroundColor: Colors.white,
            minimumSize: const Size.fromHeight(52),
            shape:
                RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
            textStyle: const TextStyle(fontWeight: FontWeight.w700))),
    navigationBarTheme: const NavigationBarThemeData(
        backgroundColor: Colors.white,
        indicatorColor: AppColors.primarySoft,
        labelTextStyle:
            WidgetStatePropertyAll(TextStyle(fontWeight: FontWeight.w600))),
  );
}

class BrandMark extends StatelessWidget {
  const BrandMark({super.key, this.compact = false});
  final bool compact;
  @override
  Widget build(BuildContext context) =>
      Row(mainAxisSize: MainAxisSize.min, children: [
        const DecoratedBox(
            decoration: BoxDecoration(
                color: AppColors.primary,
                borderRadius: BorderRadius.all(Radius.circular(12))),
            child: Padding(
                padding: EdgeInsets.all(9),
                child: Icon(Icons.calendar_month_rounded,
                    color: Colors.white, size: 22))),
        if (!compact) ...[
          const SizedBox(width: 10),
          Text('Serene', style: Theme.of(context).textTheme.titleLarge)
        ],
      ]);
}

class PageHeader extends StatelessWidget {
  const PageHeader(this.title, {super.key, this.subtitle, this.trailing});
  final String title;
  final String? subtitle;
  final Widget? trailing;
  @override
  Widget build(BuildContext context) =>
      Row(crossAxisAlignment: CrossAxisAlignment.start, children: [
        Expanded(
            child:
                Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          Text(title, style: Theme.of(context).textTheme.headlineSmall),
          if (subtitle != null) ...[
            const SizedBox(height: 4),
            Text(subtitle!, style: Theme.of(context).textTheme.bodyMedium)
          ]
        ])),
        if (trailing != null) trailing!
      ]);
}

class AppStateView extends StatelessWidget {
  const AppStateView(
      {super.key,
      required this.icon,
      required this.title,
      required this.message,
      this.action});
  final IconData icon;
  final String title;
  final String message;
  final Widget? action;
  @override
  Widget build(BuildContext context) => Center(
      child: Padding(
          padding: const EdgeInsets.all(AppSpace.xl),
          child: Column(mainAxisSize: MainAxisSize.min, children: [
            Icon(icon, size: 46, color: AppColors.primary),
            const SizedBox(height: AppSpace.md),
            Text(title, style: Theme.of(context).textTheme.titleLarge),
            const SizedBox(height: AppSpace.sm),
            Text(message, textAlign: TextAlign.center),
            if (action != null) ...[
              const SizedBox(height: AppSpace.lg),
              action!
            ]
          ])));
}
