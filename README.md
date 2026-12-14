# Matteövning

Android-app för att öva aritmetik. Välj antal uppgifter (5–50), nivå (Lätt/Medel/Svår) och räknesätt (+ − × ÷ potenser). Appen tar tid på varje svar och tar fram uppgifter du svarat fel på eller varit långsam på oftare (Leitner-repetition).

## Bygga debug-APK

**Android Studio:** Öppna mappen → vänta på Gradle-synk → *Build › Build App Bundle(s) / APK(s) › Build APK(s)*.

**Kommandorad** (kräver JDK 17+ och Android SDK, t.ex. via `ANDROID_HOME` eller `local.properties` med `sdk.dir=...`):

```bash
./gradlew assembleDebug        # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # kör JUnit-testerna
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Struktur

- `quiz/` – ren Java-logik utan Android-beroenden: generator, session, progression (`Progress`, `FactStats`), lagringsformat (`ProgressCodec`), sifferinmatning (`AnswerInput`). Täckt av JUnit-tester
- `ProgressRepository` – sparar progressionen atomiskt i `progress.txt`
- `MainActivity` – inställningar (sparas mellan körningar)
- `QuizActivity` – en uppgift i taget, egen sifferpanel, tidtagning som pausas i bakgrunden, klarar rotation
- `ResultActivity` – resultat och lista över felaktiga svar

## Progression

Varje uppgift (t.ex. 7 × 8) har en "box" 0–5. Rätt och snabbt → upp en box. Fel → tillbaka till 0. Rätt men långsamt → stannar.
Box 0 = "att öva på". Upp till 40 % av ett pass hämtas från uppgifter som är svaga eller dags att repetera
(box 1: efter 1 dag, 2: 3 dagar, 3: 7, 4: 14, 5: 30). Gränser för "snabbt" finns i `Difficulty.fastMillis`.

## Licens för typsnitt

Nunito används under SIL Open Font License 1.1, se `NUNITO-OFL.txt`.
