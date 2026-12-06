# Matokeo Shule — rekodi na uchambuzi wa matokeo (Shule za Msingi Tanzania)

App ya Android (Kotlin + Jetpack Compose) inayofanya kazi bila intaneti. Data zote zinahifadhiwa ndani ya simu.

## Inachofanya
- Kusajili wanafunzi (Darasa la I–VII), jina na jinsia (ME/KE). Unaweza kubandika majina mengi kwa mpigo.
- Kuunda mitihani (jina, darasa, muhula, mwaka).
- Kuweka alama (0–100) kwa kila somo, kila mwanafunzi.
- Uchambuzi wa kiotomatiki:
  - jumla, wastani, daraja (A–E) na nafasi ya kila mwanafunzi
  - wastani wa darasa, asilimia ya ufaulu, wastani wa wavulana na wasichana
  - wastani, juu/chini, ufaulu na mgawanyo wa daraja kwa kila somo
  - orodha ya wanaohitaji msaada wa ziada
- Kutuma matokeo kama CSV (WhatsApp, barua pepe, Drive; hufunguka Excel).

## Madaraja yaliyotumika (asilimia)
A 81–100, B 61–80, C 41–60, D 21–40, E 0–20. Ufaulu = wastani wa 41 au zaidi.
Badilisha kwenye `Analysis.kt` ikiwa shule yako inatumia vigezo tofauti.
Masomo yako kwenye `SUBJECTS` ndani ya `Analysis.kt`.

## Jinsi ya kupata APK

### Njia 1 — GitHub (haihitaji kompyuta)
1. Fungua akaunti ya GitHub, tengeneza repository mpya.
2. Pakia mafaili yote ya folda hii (ikiwemo `.github/workflows/build-apk.yml`).
3. Nenda **Actions → Build APK → Run workflow**.
4. Ikimaliza (dakika 3–6), fungua run hiyo na upakue **MatokeoShule-apk** (ndani yake kuna `app-debug.apk`).
5. Kwenye simu: ruhusu "Install unknown apps", kisha sakinisha APK.

### Njia 2 — Android Studio
1. Fungua folda hii kwa Android Studio (Hedgehog au mpya zaidi), subiri Gradle sync.
2. **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
3. APK iko `app/build/outputs/apk/debug/app-debug.apk`.

Kwa Google Play utahitaji kutengeneza release APK/AAB iliyosainiwa (signed) na kubadilisha ikoni.
