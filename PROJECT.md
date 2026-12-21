# sensor-core — kunlik faollik monitori (handoff hujjati)

> **Agent uchun:** bu fayl loyihani davom ettirish uchun yozilgan. Avval to'liq o'qing, keyin
> "Ish tartibi" bo'limidagi qoidalarga amal qiling. Foydalanuvchi bilan **o'zbek tilida** gaplashing.
> Oxirgi yangilanish: 2026-12-21.

## 1. Maqsad

Foydalanuvchi kun davomida Mac'da nima qilayotganini kuzatadigan shaxsiy tizim. Kun oxirida u ikki savolga javob berishi kerak:

1. **Qaysi ishlarni qildim?** Qaysi loyiha, qaysi task, qancha vaqt.
2. **Nimalarga ko'p chalg'idim?** Qaysi saytlar yoki ilovalar, qachon va qancha vaqt.

Asosiy cheklovlar:
- **Faqat matn yoziladi, skrinshot olinmaydi.** Bu bank ishxonasidagi kompyuter, maxfiylik muhim.
- **Arzon bo'lishi kerak.** Foydalanuvchida $5 lik Anthropic API key bor va u faqat davriy agent uchun ishlatiladi.
- Bu **o'qish loyihasi** ham (AH101: Java'da agent harness kursi). Shu sabab kodni foydalanuvchining o'zi yozadi (4-bo'limga qarang).

## 2. Arxitektura (kelishilgan)

```
[1] Sensor (AI yo'q, har 15 s)      ──► ~/.screenlog/YYYY-MM-DD.jsonl
    ilova, oyna sarlavhasi, brauzer URL, idle vaqti

[2] Snapshot skript (AI yo'q, 30 daq) ──► o'sha papkaga
    git branch, git diff --stat, oxirgi terminal buyruqlari
    (Redmine task raqami branch nomidan olinadi, Redmine token yo'q)

[3] Haiku agent (har 30 daqiqa)     ──► ~/.screenlog/notes.md
    model: claude-haiku-5-5, foydalanuvchining $5 key'i
    oxirgi 30 daqiqalik xom logni o'qib, qisqa izoh yozadi
    taxminiy narx: ~$0.035/kun, ya'ni key 5–6 oyga yetadi

[4] Kechki tahlil (Claude Code, obuna ichida, API pulisiz)
    xom log + notes.md ──► reports/YYYY-MM-DD.md
    Bu hisobotlar keyinchalik mustaqil tahlil agenti uchun eval data bo'ladi.

[5] Keyinroq: 2-sensor, foydalanuvchining Android ilovasi (telefon screen time).
    JSON'ni API'ga yuboradi, agent Mac va telefon ma'lumotlarini birga tahlil qiladi.
```

Nega shunday qilingan:
- Sensor va snapshot "ahmoq" va bepul: ular faqat fakt yig'adi.
- AI faqat siqish va izohlash uchun ishlatiladi. Bu hierarchical summarization: xom log → 30 daqiqalik izoh → kunlik hisobot.
- Eng qimmat tahlil (kunlik hisobot) obuna ichida qilinadi.

## 3. Hozirgi holat

**Loyiha papkasi:** `sensor-core/`. Bu IntelliJ loyihasi, Maven ishlatilmaydi va git hali init qilinmagan.

| Fayl | Holat |
|---|---|
| `src/Sensor.java` | `runCommand(String...)` (ProcessBuilder, 2 s timeout, exit code tekshiruvi, stderr'ni `System.err` ga chiqaradi) va uchta metod bor: `getFrontmostApp()`, `getWindowTitle()`, `getIdleSeconds()` |
| `src/Main.java` | Java 25+ implicit `void main()`. Bir marta `app \| title \| idle` qatorini chiqaradi |

**Bosqichlar:**
- ✅ 1-bosqich: Java'dan old plandagi ilovani olish.
- 🟡 2-bosqich (hozir shu yerda):
  - ✅ `runCommand` ajratildi;
  - ✅ window title olinadi;
  - ✅ idle vaqti olinadi (`sh -c "ioreg -c IOHIDSystem | awk ..."`, nanosekund ÷ 10⁹);
  - ⬜ oynasi yo'q ilova (masalan Finder, oynasiz holat): `getWindowTitle()` xato beradi yoki `null` qaytaradi, buni chiroyli ishlash kerak;
  - ⬜ idle testi: `main` da `Thread.sleep(5000)` qo'yib, tegmasdan ~5 chiqishini tekshirish.
- ⬜ 3-bosqich: har 15 s takrorlanadigan sikl (`ScheduledExecutorService`).
- ⬜ 4-bosqich: `~/.screenlog/YYYY-MM-DD.jsonl` ga yozish. Har qator bitta JSON obyekt (`ts`, `app`, `title`, `idle`). Kutubxonasiz qo'lda escape qilinadi: `"`, `\`, yangi qator.
- ⬜ 5-bosqich:
  - brauzer URL (faqat old planda Chrome bo'lsa so'raladi! Aks holda `tell application "Google Chrome"` Chrome'ni o'zi ochib yuboradi);
  - maxfiy sarlavhalar filtri (bank, parol, shaxsiy chat va hokazo);
  - launchd LaunchAgent orqali avtomatik ishga tushirish, `jpackage` + `codesign -s -` bilan `.app` qilish.
- ⬜ Keyin: snapshot skript, Haiku agent (bu qismda Maven va Anthropic Java SDK kerak bo'ladi), kechki tahlil jarayoni.

## 4. Ish tartibi (agent uchun MUHIM)

- **Kodni foydalanuvchi o'zi yozadi.** Siz quyidagilarni qilasiz:
  - bosqichni tushuntirasiz: nima kerak, qaysi API, nima uchun;
  - kichik vazifa berasiz;
  - foydalanuvchi yozgan kodni review qilasiz.
- Tayyor yechimni faqat foydalanuvchi aniq so'rasa yozing yoki tahrirlang. Masalan, "mayda izohlarni o'zing to'g'rila" desa.
- Review'da xatoning **sababini** tushuntiring, faqat tuzatishni bermang.
- Misolda qisqartma (`...`) yozsangiz, bu qisqartma ekanini aniq ayting. Foydalanuvchi uni bir marta so'zma-so'z ko'chirib olgan.
- **API key'ni hech qachon so'ramang va kodga yozdirmang.** U `ANTHROPIC_API_KEY` env o'zgaruvchisida yoki Keychain'da turadi.

## 5. Texnik eslatmalar (allaqachon o'rganilgan)

- **Java versiyasi:** kod Java 25+ ni talab qiladi (implicit `main`, `inputReader()`/`errorReader()`). Ishxona Mac'ida tizimdagi `java` 8 edi, shuning uchun JDK 26 bilan ishga tushirilgan:
  ```bash
  cd src && "$(/usr/libexec/java_home -v 26)/bin/java" Main.java
  ```
- **`waitFor` / o'qish tartibi:** chiqish kichik bo'lgani uchun avval `waitFor(timeout)`, keyin o'qiladi. Agar avval `readLine` qilinsa, u bloklanadi va timeout ishlamay qoladi.
- **Tirnoqlar:**
  - `runCommand("osascript","-e","...")` da shell yo'q, argumentlarni Java o'zi bo'lib beradi. Shu sabab `'` tirnoq **kerak emas**.
  - `runCommand("sh","-c","...")` da satrni shell bo'laklaydi. Shu sabab awk dasturi atrofidagi `'...'` **kerak**.
- **AppleScript'ni zsh'da to'g'ridan-to'g'ri yozib bo'lmaydi.** Faqat `osascript -e '...'` orqali ishlaydi, aks holda zsh qavslarni glob deb tushunadi.
- **macOS ruxsatlari (TCC):**
  - Automation (System Events uchun) va Accessibility (oyna sarlavhasi uchun) kerak.
  - Ruxsat uni so'ragan **mas'ul jarayonga** beriladi. Bu Terminal, IntelliJ (macOS uni `idea` deb ko'rsatadi) yoki launchd ostidagi `java` bo'lishi mumkin.
  - Fon rejimida barqaror ishlash uchun keyinchalik `jpackage` bilan imzolangan `.app` qilinadi va `Info.plist` ga `NSAppleEventsUsageDescription` qo'shiladi.
- **Narx (2026-11 holati):** Haiku 5.5 $0.10 / $0.50 (1M token, kirish / chiqish).

## 6. Keyingi qadam (shu yerdan boshlang)

1. Foydalanuvchidan oxirgi kodni ko'rsatishni so'rang yoki `src/` ni o'qing.
2. 2-bosqichni yoping. Oynasiz holatni ishlash kerak, buning ikki yo'li bor:
   - AppleScript'da `if (count of windows ...) > 0` tekshiruvi;
   - Java'da `null` ni `""` ga aylantirish.

   Variantlarni tushuntirib, tanlovni foydalanuvchiga qoldiring. Keyin idle testini o'tkazing.
3. 3-bosqich: `ScheduledExecutorService.scheduleAtFixedRate`. Bitta `Sample` record (`ts, app, title, idle`) tavsiya qilinadi.
4. 4-bosqich: JSONL yozish.

Ochiq savollar:
- Sensor qaysi kompyuterda ishlaydi: ishxona Mac'idami yoki shaxsiy kompyuterdami? Ruxsatlar har mashinada alohida beriladi.
- Loyihani git'ga olish kerakmi? Hozir u git repo emas.
