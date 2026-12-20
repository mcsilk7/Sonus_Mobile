# Szczegółowa Analiza Funkcjonalności i Designu Aplikacji Sonus

Niniejsza notatka zawiera kompleksowy opis wszystkich funkcji, mechanizmów oraz warstwy wizualnej zaimplementowanej w aplikacji mobilnej Sonus. Została przygotowana jako fundament do budowy klienta desktopowego.

## 1. System Autoryzacji i Użytkownika
Aplikacja posiada pełny moduł zarządzania sesją użytkownika:
- **Logowanie**: Obsługa endpointu `/authenticate` z wykorzystaniem `LoginRequest` (username, password).
- **Rejestracja**: Możliwość założenia konta przez `/api/user/register`.
- **Zarządzanie Sesją**:
    - Przechowywanie tokena JWT w `SessionManager`.
    - Automatyczne dodawanie tokena do nagłówków zapytań przez `AuthInterceptor`.
    - Profil użytkownika z obsługą awatarów (`UserAvatarHelper`).

## 2. Zarządzanie Mediami (Muzyka, Albumy, Playlisty)
Rdzeń aplikacji stanowi obsługa biblioteki muzycznej pobieranej z zewnętrznego API:

### Utwory (Songs)
- **Streaming**: Odtwarzanie audio bezpośrednio z serwera (`/api/songs/{id}/stream`).
- **Ulubione**: System oznaczania utworów jako ulubione z synchronizacją dwukierunkową (`FavoriteApi`).
- **Metadane**: Wyświetlanie tytułu, artysty, czasu trwania oraz okładki.

### Albumy (Albums)
- **Biblioteka albumów**: Przeglądanie zapisanych albumów użytkownika.
- **Szczegóły albumu**: Lista wszystkich utworów wchodzących w skład albumu.
- **Dodawanie/Usuwanie**: Zarządzanie obecnością albumu w prywatnej bibliotece.

### Playlisty (Playlists)
- **Tworzenie i przeglądanie**: Lista playlist użytkownika wraz z opisami i liczbą utworów.
- **Podgląd**: Wyświetlanie miniaturek okładek z pierwszych 4 utworów na liście playlist.
- **Szczegóły**: Pełna lista utworów w playliście.

## 3. Odtwarzacz Audio (Playback Engine)
Mechanizm odtwarzania oparty na `MediaPlayer` z rozbudowaną logiką stanu (`PlayerState`):
- **Tryby odtwarzania**: Play, Pause, Skip Next/Previous, Seek (przewijanie).
- **Kolejka (Queue)**:
    - Logika "Consume": Odtworzony utwór jest usuwany z kolejki (można to zmienić w wersji desktopowej na tradycyjną kolejkę).
    - Shuffle (Losowanie) i Repeat (Powtarzanie).
    - Reorganizacja kolejki metodą Drag & Drop (`SongTouchHelper`).
- **Odtwarzanie w tle**: Usługa `PlaybackService` z powiadomieniem typu "Media Style".
- **Mini Player**: Skrócona wersja odtwarzacza widoczna w całej aplikacji.

## 4. Tryb Offline i Pamięć Podręczna
Aplikacja jest przystosowana do pracy w trudnych warunkach sieciowych:
- **Pobieranie**: `DownloadManager` umożliwia zapisywanie plików audio na dysku urządzenia.
- **Baza danych (Room)**: Lokalny cache utworów, albumów i playlist (`SonusDatabase`).
- **Synchronizacja**:
    - Wykorzystanie nagłówka `If-Modified-Since` do optymalizacji transferu danych.
    - `SyncWorker`: Tłowe odświeżanie danych.
    - Kolejka akcji offline (`SyncAction`): Zapamiętywanie polubień utworów wykonanych bez internetu i wysyłanie ich po odzyskaniu połączenia.

## 5. Wyszukiwanie
- Dynamiczne wyszukiwanie utworów i albumów (`SearchApi`).
- **Historia wyszukiwania**: Zapamiętywanie ostatnich zapytań użytkownika (`SearchHistoryManager`).

## 6. Integracja VPN (Unikalna Cecha)
Sonus posiada wbudowaną obsługę sieci VPN, co pozwala na bezpieczny dostęp do serwera muzycznego:
- **Technologia**: WireGuard (`WireGuardManager`).
- **Split Tunneling**: Przekierowywany jest tylko ruch do podsieci serwera (10.0.0.0/24), co nie obciąża ogólnego połączenia internetowego.
- **Monitorowanie**: Automatyczne zarządzanie stanem tunelu.

## 7. Interfejs i UX
- **Dynamiczne motywy**: Obsługa trybów kolorystycznych (`ThemeHelper`).
- **Smooth Loading**: Wykorzystanie `BlurHash` do wyświetlania estetycznych placeholderów przed załadowaniem właściwej okładki.
- **Sortowanie**: Możliwość sortowania list po tytule, artyście lub czasie trwania.
- **Paginacja**: Płynne ładowanie długich list (np. ulubionych) za pomocą Paging 3.

## 8. Inne Funkcje
- **Ostatnio odtwarzane**: Sekcja z niedawno słuchanymi utworami (`RecentlyPlayedManager`).
- **Aktualizacje**: Wbudowany system sprawdzania dostępności nowej wersji aplikacji przez GitHub API (`UpdateManager`).
- **Vpn Monitor**: Usługa dbająca o rozłączenie VPN po zamknięciu aplikacji.

## 9. Design i Stylistyka (UI/UX)
Aplikacja posiada bardzo charakterystyczny, dopracowany wygląd w stylu "Retro Studio / Industrial".

### Główne Motywy
- **Retro Studio (Domyślny)**: Ciemnobrązowe tło (`#14120F`), bursztynowe akcenty (`#E8A13A`), jasnokremowy tekst.
- **Industrial Dark**: Głęboki granat/czerń (`#030C13`) z szarymi i stalowymi akcentami.
- **Typografia**: Powszechne użycie czcionek o stałej szerokości (**Monospace**), co nadaje aplikacji terminalowy, techniczny charakter.

### Unikalne Elementy Wizualne
- **RetroReelView**: Animowany mechanizm szpulowy (reel-to-reel) w odtwarzaczu. Szpule obracają się podczas grania, a ilość "taśmy" na każdej z nich zmienia się wraz z postępem utworu.
- **NoiseOverlayView**: Subtelna nakładka symulująca szum starego ekranu (flicker) oraz poziome linie skanowania (scanlines).
- **Styl "Rack Unit"**: Przyciski i kontrolki są zgrupowane w panele przypominające profesjonalny sprzęt studyjny montowany w szafach rack.
- **Wskaźniki LED**: Funkcje takie jak Shuffle czy Repeat posiadają małe prostokątne paski (wskaźniki), które "zapalają się" (zmieniają kolor na bursztynowy), gdy funkcja jest aktywna.
- **BlurHash**: Estetyczne, rozmyte tła generowane z okładek, wyświetlane jako placeholder podczas ładowania grafiki.

### Układ i Nawigacja
- **Bottom Navigation**: Główne sekcje (Home, Search, Library, Profile) dostępne z dolnego paska.
- **Mini Player**: Zawsze widoczny na dole ekranu, pozwalający na szybką kontrolę muzyki bez przerywania przeglądania.
- **Kwadratowe formy**: Okładki albumów i utworów są zawsze idealnymi kwadratami z wyraźnymi obramowaniami (`studio_line`).

## 10. Główne Widoki (Ekrany)
Aplikacja składa się z następujących kluczowych widoków, które muszą zostać odtworzone w kliencie desktopowym:

1.  **Splash Screen** (`SplashFragment`): Ekran startowy z logotypem i inicjalizacją połączenia (VPN).
2.  **Autoryzacja**:
    -   **Logowanie** (`LoginFragment`): Formularz uwierzytelniania.
    -   **Rejestracja** (`RegisterFragment`): Tworzenie nowego konta.
3.  **Dashboard (Home)** (`HomeFragment`):
    -   Sekcja "Tape Reels" (animowane szpulki reprezentujące albumy/playlisty).
    -   "Terminal Log" (lista ostatniej aktywności w stylu tekstowym).
    -   Karty skrótów do ulubionych i biblioteki.
4.  **Wyszukiwarka** (`SearchFragment`): Interfejs wyszukiwania utworów/albumów z historią zapytań.
5.  **Biblioteka** (`LibraryFragment`): Przegląd zapisanych playlist, albumów oraz pobranych utworów (zakładki).
6.  **Ulubione Utwory** (`FavoriteFragment`): Pełna lista polubionych piosenek z możliwością sortowania.
7.  **Szczegóły Albumu/Playlisty** (`AlbumDetailFragment` / `PlaylistDetailFragment`): Lista utworów w danym kontenerze z nagłówkiem (okładka + opis).
8.  **Odtwarzacz Full-Screen** (`PlayerFragment`): Główny widok odtwarzania z animacją `RetroReelView` i pełnym sterowaniem.
9.  **Profil Użytkownika** (`ProfileFragment`): Informacje o użytkowniku, statystyki słuchania i opcje edycji profilu.
10. **Ustawienia** (`SettingsFragment`): Konfiguracja aplikacji, zmiana motywu (Retro Studio / Industrial) oraz zarządzanie VPN.

## Wytyczne dla Klienta Desktopowego
1. **API**: Wykorzystać te same endpointy co aplikacja mobilna (bazując na interfejsach Retrofit).
2. **Baza Danych**: Zaimplementować podobny mechanizm cache'owania (np. SQLite/Room dla desktopu), aby umożliwić pracę offline.
3. **Audio**: Można rozważyć biblioteki takie jak ExoPlayer (przez Compose Desktop) lub natywne rozwiązania systemowe, zachowując logikę `PlayerState`.
4. **VPN**: Należy zaimplementować klienta WireGuard, aby zachować spójność dostępu do zasobów.
5. **Design**: Konieczne jest przeniesienie stylistyki Retro Studio – użycie tych samych kolorów HEX, czcionek Monospace oraz odtworzenie animacji szpul (`RetroReelView`) w Compose Desktop.
6. **Kolejka**: Warto rozważyć bardziej tradycyjną kolejkę (bez "konsumowania" utworów), chyba że użytkownik preferuje obecny styl.
