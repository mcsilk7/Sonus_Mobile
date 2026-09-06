# Plan Naprawy Modułów i Konfiguracji Gradle

Ten plan ma na celu usunięcie błędów wstrzykiwania zależności (Koin), oczyszczenie manifestu aplikacji z nieistniejących serwisów oraz rozwiązanie problemów z konfiguracją Gradle, w tym błędu brakującego skryptu `/tmp/ijMapper1.gradle`.

## User Review Required

> [!IMPORTANT]
> Zmiany w `DI.android.kt` i `DI.desktop.kt` usuwają nadmiarowe definicje `AudioPlayer` i `SessionRepository`. Upewnij się, że nowa forma wstrzykiwania `getToken` przez lambdę jest zgodna z Twoimi oczekiwaniami.

> [!WARNING]
> Usunięcie deklaracji serwisów `PlaybackService` i `VpnMonitorService` z `AndroidManifest.xml` jest konieczne, ponieważ pliki te nie istnieją w projekcie.

## Proposed Changes

### [Component] Shared Module (DI Cleanup)

Wyczyszczenie duplikatów w modułach platformowych Koin.

#### [MODIFY] [DI.android.kt](file:///home/mcsilk/AndroidStudioProjects/Sonus/shared/src/androidMain/kotlin/com/example/sonus/DI.android.kt)
- Usunięcie duplikatów `AudioPlayer` i `SessionRepository`.
- Pozostawienie wersji z lambdą `getToken`.

#### [MODIFY] [DI.desktop.kt](file:///home/mcsilk/AndroidStudioProjects/Sonus/shared/src/desktopMain/kotlin/com/example/sonus/DI.desktop.kt)
- Usunięcie duplikatów i niepoprawnej definicji `AudioPlayer(get(), get())`.
- Pozostawienie poprawnej wersji z lambdą.

---

### [Component] App Module (Manifest Cleanup)

Synchronizacja manifestu z rzeczywistym stanem plików.

#### [MODIFY] [AndroidManifest.xml](file:///home/mcsilk/AndroidStudioProjects/Sonus/app/src/main/AndroidManifest.xml)
- Usunięcie deklaracji `<service android:name=".PlaybackService" ... />`.
- Usunięcie deklaracji `<service android:name=".network.VpnMonitorService" ... />`.

---

### [Component] Desktop Module (Gradle Fix)

Naprawa błędu "Task not found" dla `desktopRuntimeClasspath`.

#### [MODIFY] [build.gradle.kts](file:///home/mcsilk/AndroidStudioProjects/Sonus/desktop/build.gradle.kts)
- Usunięcie testowego zadania `printDeps`, które odwołuje się do konfiguracji bezpośrednio, co może powodować błędy przy próbie uruchomienia przez IDE.

---

### [Component] Gradle Environment (Script Fix)

Rozwiązanie problemu `/tmp/ijMapper1.gradle`.

> [!NOTE]
> Błąd ten wynika z przestarzałej pamięci podręcznej IDE. Zalecane jest wykonanie pełnego czyszczenia.

## Verification Plan

### Automated Tests
- Uruchomienie `gradle_sync` w celu odświeżenia projektu.
- Wykonanie `./gradlew assemble` w celu weryfikacji kompilacji wszystkich modułów.

### Manual Verification
- Sprawdzenie, czy błąd `/tmp/ijMapper1.gradle` nadal występuje podczas synchronizacji w IDE.
- Uruchomienie wersji desktopowej `:desktop:run`.
