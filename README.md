# Matteövning

Android-app för att öva aritmetik. Välj antal uppgifter (5–50), svårighetsgrad (Lätt/Medel/Svår) och räknesätt (+ − × ÷).

## Bygga debug-APK

**Android Studio:** Öppna mappen → vänta på Gradle-synk → *Build › Build App Bundle(s) / APK(s) › Build APK(s)*.

**Kommandorad** (kräver JDK 17+ och Android SDK, t.ex. via `ANDROID_HOME` eller `local.properties` med `sdk.dir=...`):

```bash
./gradlew assembleDebug        # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # kör JUnit-testerna
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Struktur

- `quiz/` – ren Java-logik utan Android-beroenden (generator, session, inställningar), täckt av JUnit-tester
- `MainActivity` – inställningar (sparas mellan körningar)
- `QuizActivity` – en uppgift i taget med direkt återkoppling, klarar skärmrotation
- `ResultActivity` – resultat och lista över felaktiga svar

## Svårighetsgrader

| | + / − | × | ÷ (alltid jämn) |
|---|---|---|---|
| Lätt | 1–10, aldrig negativt | 1–5 × 1–10 | divisor 1–5, kvot 1–10 |
| Medel | 10–99, aldrig negativt | 2–12 × 2–12 | divisor 2–12, kvot 2–12 |
| Svår | 100–999, negativa svar möjliga | 11–99 × 2–19 | divisor 3–19, kvot 11–50 |

Gränserna ändras i `QuestionGenerator`.

## Automatisk build (GitHub Actions)

Varje push till `main` kör testerna, bygger APK:n och lägger den på releasen **latest**:
`https://github.com/<användare>/<repo>/releases/latest/download/app-debug.apk`

`app/debug.keystore` är en vanlig debug-nyckel (lösenord `android`). Den ligger i repot så att varje build signeras likadant och kan installeras som uppdatering.
