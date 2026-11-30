import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/services/onboarding_storage.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

class OnBoardingScreen extends ConsumerStatefulWidget {
  const OnBoardingScreen({required this.onCompleted, super.key});

  final VoidCallback onCompleted;

  @override
  ConsumerState<OnBoardingScreen> createState() => _OnBoardingScreenState();
}

class _OnBoardingScreenState extends ConsumerState<OnBoardingScreen> {
  static const _pageCount = 3;

  final _pageController = PageController();
  int _currentPage = 0;

  @override
  void dispose() {
    _pageController.dispose();
    super.dispose();
  }

  Future<void> _complete() async {
    await ref.read(onboardingStorageProvider).completeOnboarding();
    if (mounted) widget.onCompleted();
  }

  void _goToNextPage() {
    if (_currentPage == _pageCount - 1) {
      _complete();
      return;
    }

    _pageController.nextPage(
      duration: const Duration(milliseconds: 350),
      curve: Curves.easeInOut,
    );
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final isDark = theme.brightness == Brightness.dark;
    final backgroundColor = isDark
        ? theme.scaffoldBackgroundColor
        : Colors.white;

    final slides = [
      (
        title: l10n.onboardingSlide1Title,
        tag: l10n.onboardingSlide1Tag,
        body: l10n.onboardingSlide1Body,
        card: const _Slide1Illustration(),
      ),
      (
        title: l10n.onboardingSlide2Title,
        tag: l10n.onboardingSlide2Tag,
        body: l10n.onboardingSlide2Body,
        card: const _Slide2Illustration(),
      ),
      (
        title: l10n.onboardingSlide3Title,
        tag: l10n.onboardingSlide3Tag,
        body: l10n.onboardingSlide3Body,
        card: const _Slide3Illustration(),
      ),
    ];

    final isLastPage = _currentPage == _pageCount - 1;

    return Scaffold(
      backgroundColor: backgroundColor,
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 520),
            child: Column(
              children: [
                Padding(
                  padding: const EdgeInsets.fromLTRB(20, 12, 20, 4),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      ClipRRect(
                        borderRadius: BorderRadius.circular(8),
                        child: Image.asset(
                          'assets/images/anywhere_with_you.jpeg',
                          width: 36,
                          height: 36,
                          fit: BoxFit.contain,
                        ),
                      ),
                      Visibility(
                        visible: !isLastPage,
                        maintainSize: true,
                        maintainAnimation: true,
                        maintainState: true,
                        child: TextButton(
                          onPressed: _complete,
                          style: TextButton.styleFrom(
                            foregroundColor: colors.secondaryText,
                            textStyle: const TextStyle(
                              fontSize: 15,
                              fontWeight: FontWeight.w500,
                            ),
                          ),
                          child: Text(l10n.skip),
                        ),
                      ),
                    ],
                  ),
                ),
                Expanded(
                  child: PageView.builder(
                    controller: _pageController,
                    itemCount: _pageCount,
                    onPageChanged: (page) {
                      setState(() => _currentPage = page);
                    },
                    itemBuilder: (context, index) {
                      final slide = slides[index];
                      return Padding(
                        padding: const EdgeInsets.symmetric(horizontal: 24),
                        child: Column(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            Expanded(
                              flex: 6,
                              child: Center(
                                child: _IllustrationCard(child: slide.card),
                              ),
                            ),
                            const SizedBox(height: 24),
                            Text(
                              slide.title,
                              textAlign: TextAlign.center,
                              style: theme.textTheme.headlineSmall?.copyWith(
                                fontSize: 24,
                                fontWeight: FontWeight.w700,
                                color: colors.primaryText,
                              ),
                            ),
                            const SizedBox(height: 8),
                            Text(
                              slide.tag,
                              textAlign: TextAlign.center,
                              style: theme.textTheme.bodySmall?.copyWith(
                                fontSize: 13,
                                fontWeight: FontWeight.w600,
                                color: colors.secondary,
                              ),
                            ),
                            const SizedBox(height: 10),
                            Text(
                              slide.body,
                              textAlign: TextAlign.center,
                              style: theme.textTheme.bodyMedium?.copyWith(
                                fontSize: 14,
                                height: 1.5,
                                color: colors.secondaryText,
                              ),
                            ),
                            const SizedBox(height: 16),
                          ],
                        ),
                      );
                    },
                  ),
                ),
                Padding(
                  padding: const EdgeInsets.fromLTRB(24, 8, 24, 24),
                  child: Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Row(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: List.generate(
                          _pageCount,
                          (index) => AnimatedContainer(
                            duration: const Duration(milliseconds: 250),
                            margin: const EdgeInsets.symmetric(horizontal: 4),
                            height: 7,
                            width: index == _currentPage ? 24 : 7,
                            decoration: BoxDecoration(
                              color: index == _currentPage
                                  ? colors.accent
                                  : colors.inputBorder,
                              borderRadius: BorderRadius.circular(999),
                            ),
                          ),
                        ),
                      ),
                      const SizedBox(height: 20),
                      SizedBox(
                        width: double.infinity,
                        height: 54,
                        child: FilledButton(
                          onPressed: _goToNextPage,
                          style: FilledButton.styleFrom(
                            backgroundColor: isLastPage
                                ? colors.accent
                                : theme.colorScheme.primary,
                            foregroundColor: isLastPage
                                ? colors.onAccent
                                : theme.colorScheme.onPrimary,
                            shape: RoundedRectangleBorder(
                              borderRadius: BorderRadius.circular(16),
                            ),
                            textStyle: const TextStyle(
                              fontSize: 16,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                          child: isLastPage
                              ? Text(l10n.getStarted)
                              : Row(
                                  mainAxisSize: MainAxisSize.min,
                                  children: [
                                    Text(l10n.next),
                                    const SizedBox(width: 6),
                                    const Icon(Icons.chevron_right, size: 22),
                                  ],
                                ),
                        ),
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class _IllustrationCard extends StatelessWidget {
  const _IllustrationCard({required this.child});

  final Widget child;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final isDark = theme.brightness == Brightness.dark;

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: colors.surface,
        borderRadius: BorderRadius.circular(24),
        border: Border.all(
          color: colors.inputBorder.withValues(alpha: isDark ? 0.8 : 0.6),
        ),
        boxShadow: isDark
            ? null
            : const [
                BoxShadow(
                  color: Color(0x0D000000),
                  blurRadius: 16,
                  offset: Offset(0, 4),
                ),
              ],
      ),
      child: child,
    );
  }
}

class _Slide1Illustration extends StatelessWidget {
  const _Slide1Illustration();

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final isDark = theme.brightness == Brightness.dark;

    return AspectRatio(
      aspectRatio: 1.25,
      child: ClipRRect(
        borderRadius: BorderRadius.circular(18),
        child: Container(
          color: colors.surfaceVariant,
          child: Stack(
            children: [
              Positioned.fill(
                child: CustomPaint(
                  painter: _MapGridPainter(
                    gridColor: colors.inputBorder.withValues(
                      alpha: isDark ? 0.55 : 0.9,
                    ),
                    routeColor: theme.colorScheme.primary,
                    drawRoute: true,
                  ),
                ),
              ),
              PositionedDirectional(
                top: 28,
                start: 0,
                end: 0,
                child: Center(
                  child: Container(
                    width: 34,
                    height: 34,
                    decoration: BoxDecoration(
                      color: colors.accent,
                      shape: BoxShape.circle,
                      boxShadow: const [
                        BoxShadow(
                          color: Color(0x26000000),
                          blurRadius: 8,
                          offset: Offset(0, 3),
                        ),
                      ],
                    ),
                    child: Icon(
                      Icons.location_on,
                      color: colors.onAccent,
                      size: 18,
                    ),
                  ),
                ),
              ),
              PositionedDirectional(
                top: 12,
                end: 12,
                child: _FloatingPill(
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Icon(Icons.search, size: 16, color: colors.accent),
                      const SizedBox(width: 6),
                      Text(
                        l10n.whereTo,
                        style: TextStyle(
                          fontSize: 12,
                          fontWeight: FontWeight.w600,
                          color: colors.primaryText,
                        ),
                      ),
                    ],
                  ),
                ),
              ),
              PositionedDirectional(
                bottom: 12,
                start: 12,
                child: _FloatingPill(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 10,
                    vertical: 7,
                  ),
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      _TransitBadge(
                        icon: Icons.directions_bus,
                        color: colors.success,
                      ),
                      const SizedBox(width: 8),
                      _TransitBadge(
                        icon: Icons.airport_shuttle,
                        color: colors.accent,
                      ),
                      const SizedBox(width: 8),
                      _TransitBadge(
                        icon: Icons.directions_bus_filled,
                        color: colors.info,
                      ),
                    ],
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _Slide2Illustration extends StatelessWidget {
  const _Slide2Illustration();

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;

    return Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        _FareGestureRow(
          icon: Icons.pan_tool_outlined,
          iconColor: colors.success,
          iconBg: colors.successContainer,
          showCameraBadge: true,
          title: l10n.microbus,
          subtitle: l10n.microbusGesture,
          fare: '7',
        ),
        const SizedBox(height: 10),
        _FareGestureRow(
          icon: Icons.front_hand_outlined,
          iconColor: colors.accent,
          iconBg: colors.warningContainer,
          title: l10n.minivan,
          subtitle: l10n.minivanGesture,
          fare: '5',
        ),
        const SizedBox(height: 10),
        _FareGestureRow(
          icon: Icons.waving_hand_outlined,
          iconColor: colors.info,
          iconBg: colors.infoContainer,
          title: l10n.bus,
          subtitle: l10n.busGesture,
          fare: '6',
        ),
      ],
    );
  }
}

class _FareGestureRow extends StatelessWidget {
  const _FareGestureRow({
    required this.icon,
    required this.iconColor,
    required this.iconBg,
    required this.title,
    required this.subtitle,
    required this.fare,
    this.showCameraBadge = false,
  });

  final IconData icon;
  final Color iconColor;
  final Color iconBg;
  final String title;
  final String subtitle;
  final String fare;
  final bool showCameraBadge;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;

    return Container(
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: colors.surfaceVariant,
        borderRadius: BorderRadius.circular(16),
      ),
      child: Row(
        children: [
          Stack(
            clipBehavior: Clip.none,
            children: [
              Container(
                width: 44,
                height: 44,
                decoration: BoxDecoration(
                  color: iconBg,
                  borderRadius: BorderRadius.circular(12),
                ),
                child: Icon(icon, color: iconColor, size: 22),
              ),
              if (showCameraBadge)
                PositionedDirectional(
                  bottom: -3,
                  end: -3,
                  child: Container(
                    width: 18,
                    height: 18,
                    decoration: BoxDecoration(
                      color: colors.surface,
                      shape: BoxShape.circle,
                      border: Border.all(color: colors.inputBorder),
                    ),
                    child: Icon(
                      Icons.photo_camera_outlined,
                      size: 10,
                      color: iconColor,
                    ),
                  ),
                ),
            ],
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  title,
                  textAlign: TextAlign.start,
                  style: theme.textTheme.titleSmall?.copyWith(
                    fontWeight: FontWeight.w700,
                    color: colors.primaryText,
                  ),
                ),
                const SizedBox(height: 2),
                Text(
                  subtitle,
                  textAlign: TextAlign.start,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: theme.textTheme.bodySmall?.copyWith(
                    fontSize: 12,
                    color: colors.secondaryText,
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(width: 8),
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 8),
            decoration: BoxDecoration(
              color: colors.surface,
              borderRadius: BorderRadius.circular(12),
            ),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  fare,
                  style: TextStyle(
                    fontSize: 14,
                    fontWeight: FontWeight.w700,
                    color: colors.accent,
                    height: 1.1,
                  ),
                ),
                Text(
                  l10n.egpCurrency,
                  style: TextStyle(
                    fontSize: 10,
                    fontWeight: FontWeight.w500,
                    color: colors.secondaryText,
                    height: 1.1,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _Slide3Illustration extends StatelessWidget {
  const _Slide3Illustration();

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final isDark = theme.brightness == Brightness.dark;

    return AspectRatio(
      aspectRatio: 1.25,
      child: ClipRRect(
        borderRadius: BorderRadius.circular(18),
        child: Container(
          color: colors.surfaceVariant,
          child: Stack(
            children: [
              Positioned.fill(
                child: CustomPaint(
                  painter: _MapGridPainter(
                    gridColor: colors.inputBorder.withValues(
                      alpha: isDark ? 0.55 : 0.9,
                    ),
                    routeColor: theme.colorScheme.primary,
                    drawRoute: false,
                  ),
                ),
              ),
              PositionedDirectional(
                top: 28,
                start: 38,
                child: _TransitPin(
                  icon: Icons.directions_bus,
                  color: colors.success,
                ),
              ),
              PositionedDirectional(
                top: 46,
                end: 42,
                child: _TransitPin(
                  icon: Icons.directions_bus_filled,
                  color: colors.info,
                ),
              ),
              PositionedDirectional(
                bottom: 72,
                start: 0,
                end: 0,
                child: Center(
                  child: _TransitPin(
                    icon: Icons.airport_shuttle,
                    color: colors.accent,
                  ),
                ),
              ),
              PositionedDirectional(
                bottom: 14,
                start: 16,
                end: 16,
                child: Center(
                  child: _FloatingPill(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 14,
                      vertical: 8,
                    ),
                    child: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Container(
                          width: 24,
                          height: 24,
                          decoration: BoxDecoration(
                            color: colors.accent,
                            shape: BoxShape.circle,
                          ),
                          child: Icon(
                            Icons.add,
                            size: 16,
                            color: colors.onAccent,
                          ),
                        ),
                        const SizedBox(width: 8),
                        Flexible(
                          child: Text(
                            l10n.routesAddedBadge,
                            overflow: TextOverflow.ellipsis,
                            style: TextStyle(
                              fontSize: 12,
                              fontWeight: FontWeight.w700,
                              color: colors.primaryText,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _FloatingPill extends StatelessWidget {
  const _FloatingPill({
    required this.child,
    this.padding = const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
  });

  final Widget child;
  final EdgeInsetsGeometry padding;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final isDark = theme.brightness == Brightness.dark;

    return Container(
      padding: padding,
      decoration: BoxDecoration(
        color: colors.surface,
        borderRadius: BorderRadius.circular(999),
        border: Border.all(
          color: colors.inputBorder.withValues(alpha: isDark ? 0.8 : 0.4),
        ),
        boxShadow: isDark
            ? null
            : const [
                BoxShadow(
                  color: Color(0x12000000),
                  blurRadius: 10,
                  offset: Offset(0, 3),
                ),
              ],
      ),
      child: child,
    );
  }
}

class _TransitBadge extends StatelessWidget {
  const _TransitBadge({required this.icon, required this.color});

  final IconData icon;
  final Color color;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: 28,
      height: 28,
      decoration: BoxDecoration(
        color: color,
        shape: BoxShape.circle,
      ),
      child: Icon(icon, size: 15, color: Colors.white),
    );
  }
}

class _TransitPin extends StatelessWidget {
  const _TransitPin({required this.icon, required this.color});

  final IconData icon;
  final Color color;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: 40,
      height: 40,
      decoration: BoxDecoration(
        color: color,
        shape: BoxShape.circle,
        border: Border.all(color: Colors.white, width: 2.5),
        boxShadow: const [
          BoxShadow(
            color: Color(0x24000000),
            blurRadius: 8,
            offset: Offset(0, 3),
          ),
        ],
      ),
      child: Icon(icon, size: 20, color: Colors.white),
    );
  }
}

class _MapGridPainter extends CustomPainter {
  const _MapGridPainter({
    required this.gridColor,
    required this.routeColor,
    required this.drawRoute,
  });

  final Color gridColor;
  final Color routeColor;
  final bool drawRoute;

  @override
  void paint(Canvas canvas, Size size) {
    final gridPaint = Paint()
      ..color = gridColor
      ..strokeWidth = 1.2
      ..style = PaintingStyle.stroke;

    for (var i = 1; i <= 4; i++) {
      final y = size.height * (i / 5);
      canvas.drawLine(Offset(0, y), Offset(size.width, y), gridPaint);
      final x = size.width * (i / 5);
      canvas.drawLine(Offset(x, 0), Offset(x, size.height), gridPaint);
    }

    // Diagonal arterial road hint
    canvas.drawLine(
      Offset(0, size.height * 0.72),
      Offset(size.width, size.height * 0.28),
      gridPaint..strokeWidth = 2,
    );

    if (drawRoute) {
      final routePaint = Paint()
        ..color = routeColor
        ..strokeWidth = 4
        ..strokeCap = StrokeCap.round
        ..style = PaintingStyle.stroke;

      final path = Path()
        ..moveTo(size.width * 0.24, size.height * 0.78)
        ..cubicTo(
          size.width * 0.42,
          size.height * 0.70,
          size.width * 0.36,
          size.height * 0.44,
          size.width * 0.50,
          size.height * 0.24,
        );
      canvas.drawPath(path, routePaint);
    }
  }

  @override
  bool shouldRepaint(covariant _MapGridPainter oldDelegate) {
    return oldDelegate.gridColor != gridColor ||
        oldDelegate.routeColor != routeColor ||
        oldDelegate.drawRoute != drawRoute;
  }
}
