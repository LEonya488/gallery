# MedGemma Local для Android

Модификация Google AI Edge Gallery для локального запуска MedGemma 2 E4B. Идентификатор приложения `org.medgemma.local`, Android 12+ (API 31), ARM64. Исходная база Gallery — `01a195434dec0687c1345b8ddaa6abee264f9d28`. Движок — официальный Android AAR LiteRT-LM 0.20.1 из Google Maven.

## Установка

1. Откройте [Actions → MedGemma Local APK](https://github.com/LEonya488/gallery/actions/workflows/build_android.yaml), выберите успешный запуск и скачайте артефакт **MedGemma-Local**. Для скачивания артефактов GitHub может потребоваться вход. Распакуйте ZIP.
2. Проверьте APK по соседнему файлу `MedGemma-Local.apk.sha256`. На Linux выполните `sha256sum -c MedGemma-Local.apk.sha256`, на Windows — `Get-FileHash .\MedGemma-Local.apk -Algorithm SHA256`.
3. Установите `MedGemma-Local.apk` через системный установщик или `adb install MedGemma-Local.apk`. Оригинальная Gallery может быть установлена одновременно. Каждый чистый runner создаёт собственный ключ debug. При несовпадении подписи обновление поверх старой сборки невозможно. Удаление прежней **MedGemma Local** удалит её историю и импортированные данные.

## Импорт и первый запуск на POCO F6 Pro

1. Отдельно скачайте переносимый файл **medgemma-2-e4b-it.litertlm** из [официальной карточки](https://huggingface.co/litert-community/medgemma-2-e4b-it-litert-lm), приняв условия HAI-DEF. На 5 декабря 2026 года его размер составляет **4 692 606 976 байт**. Вариант Google Tensor G6 предназначен для другого ускорителя. Сохраните файл во внутренней памяти телефона и оставьте место для второй полной копии и кеша.
2. Включите авиарежим, убедитесь, что Wi-Fi отключён, и откройте **MedGemma Local**. В менеджере моделей нажмите **+**, выберите локальный файл, затем **Import**. Сохраните исходное имя файла, чтобы приложение применило профиль MedGemma. Для первого запуска оставьте CPU, контекст 4096 и отключённые **Support image** и **Support audio**.
3. Откройте **AI Chat**, выберите импортированную модель и отправьте «Назови три цвета». Дождитесь текстового ответа. Закройте приложение, запустите снова в авиарежиме и повторите без повторного импорта.
4. Отдельно проверьте изображение и звук: при импорте включите соответствующую возможность, используйте небольшую тестовую картинку и короткий WAV (16 кГц, mono, PCM 16-bit). И текст, и включённые энкодеры профиля используют CPU. Поддержка Adreno 740 этой сборкой на физическом POCO не проверена. Остальные модели используют настройки Gallery.
5. Если процесс завершается или инициализация не удаётся, закройте другие приложения, уменьшите контекст и сначала проверьте только текст. При ошибке весов сверьте размер и контрольную сумму скачанного файла с издателем, затем импортируйте его заново. Повреждение при передаче с сохранением длины требует проверки хеша. Диагностика профиля доступна через `adb logcat -s MedGemmaLocal`. Для отчёта достаточно версии Android, режима, этапа и результата на синтетическом примере.

## Сборка и проверки

В Actions кнопка **Run workflow** запускает сборку из выбранной ветки. Локально потребуются JDK 21, Android SDK Platform `platforms;android-37.0` и Build Tools 36.0.0. Из каталога `Android/src` выполните:

```sh
./gradlew :app:verifyLiteRtRuntime :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest
```

Workflow проверяет координаты разрешённой зависимости, подпись, идентификатор приложения, отсутствие разрешения INTERNET, наличие ARM64 ELF и побайтное совпадение JNI с разрешённым AAR. Он публикует APK и SHA-256. Модульные тесты охватывают границу 4 ГиБ, отмену, короткий файл, размер, неизвестный провайдеру, и выбор профиля. Инструментальный benchmark Gallery требует устройства и весов, поэтому CI компилирует его отдельно. Результат сборки и проверка APK сами по себе не подтверждают инференс на телефоне.

## Офлайн-режим и лицензии

Прямой доступ приложения в интернет отключён в итоговом манифесте. Облачное резервное копирование и сбор Firebase Analytics отключены. Каталог для загрузки, сетевые MCP и другие сетевые функции Gallery в этой сборке ограничены. Обычный AI Chat с локальным файлом выполняет инференс на устройстве. История чатов сохраняется локально средствами Gallery. Для проверки используйте обычный AI Chat без внешних инструментов и системную клавиатуру с подходящими вам настройками конфиденциальности.

[Исходный код Gallery](https://github.com/google-ai-edge/gallery) распространяется по [Apache 2.0](LICENSE). Условия модели отдельные: [HAI-DEF](https://developers.google.com/health-ai-developer-foundations/terms). Веса поставляются пользователем. Модель предназначена для исследований и разработки; клиническое применение требует отдельной валидации. [Документация модели](https://developers.google.com/edge/litert-lm/models/medgemma-2) · [Релиз LiteRT-LM](https://github.com/google-ai-edge/LiteRT-LM/releases/tag/v0.20.1) · [Issue Gallery #1622](https://github.com/google-ai-edge/gallery/issues/1622).

---

# Google AI Edge Gallery ✨

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![GitHub release (latest by date)](https://img.shields.io/github/v/release/google-ai-edge/gallery)](https://github.com/google-ai-edge/gallery/releases)

**Explore, Experience, and Evaluate the Future of On-Device Generative AI with Google AI Edge.**

AI Edge Gallery is the premier destination for running the world's most powerful open-source Large Language Models (LLMs) on your mobile device. Experience high-performance Generative AI directly on your hardware—fully offline, private, and lightning-fast.

**Now Featuring: [XR Language Teacher](https://developers.googleblog.com/on-device-speech-recognition-and-text-to-speech-in-google-ai-edge-gallery/)**

The latest version brings official support for the newly released EmbeddingGemma 2 model. With this release, we bring cutting edge, multimodal semantic search running 100% on your device. Try out these new capabilities in our new features Instant Media Search and Video Moment Finder.


| **Install the app today from Google Play** | **Install the app today from App Store** | **Download for macOS** |
| :--- | :--- | :--- |
| <a href='https://play.google.com/store/apps/details?id=com.google.ai.edge.gallery'><img alt='Get it on Google Play' height="120" src='https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png'/></a> | <a href="https://apps.apple.com/us/app/google-ai-edge-gallery/id6749645337?itscg=30200&itsct=apps_box_badge&mttnsubad=6749645337" style="display: inline-block;"> <img src="https://toolbox.marketingtools.apple.com/api/v2/badges/download-on-the-app-store/black/en-us?releaseDate=1771977600" alt="Download on the App Store" style="width: 244px; height: 88px; vertical-align: middle; object-fit: contain;" /></a> | <a href="https://dl.google.com/google-ai-edge-gallery/macos/dmg/GoogleAIEdgeGallery-0.1.0.dmg"><img alt='Download for macOS' width="257" height="97" src="https://github.com/user-attachments/assets/29c70795-93b3-4e8b-8752-0cad4e413182" /></a> |

For users without Google Play access, install the apk from the [**latest release**](https://github.com/google-ai-edge/gallery/releases/latest/)


## App Preview

<img width="480" alt="01" src="https://github.com/user-attachments/assets/a270ffe9-c557-4f7d-8af1-209868a5cc95" />
<img width="480" alt="02" src="https://github.com/user-attachments/assets/9480e21a-3545-41b3-945a-29fdf9be3b8d" />
<img width="480" alt="03" src="https://github.com/user-attachments/assets/d82796c0-4072-4a99-bbe9-bbf3a9e314ff" />
<img width="480" alt="04" src="https://github.com/user-attachments/assets/2bd59bc5-4b20-4f7a-b44f-6fc3cd217d22" />
<img width="480" alt="05" src="https://github.com/user-attachments/assets/ebff12e8-60d5-4efa-96dd-2eaa5f5457c4" />
<img width="480" alt="06" src="https://github.com/user-attachments/assets/c4891c86-e114-44cf-be99-5f948fc77bc3" />
<img width="480" alt="07" src="https://github.com/user-attachments/assets/7f690bba-fcf9-4926-9142-c4176dc04672" />
<img width="480" alt="08" src="https://github.com/user-attachments/assets/31f1d25f-f1ec-41bf-bb39-1c5f9a36223d" />

## ✨ Core Features

* **Agent Skills**: Transform your LLM from a conversationalist into a proactive assistant. Use the Agent Skills tile to augment model capabilities with tools like Wikipedia for fact-grounding, interactive maps, and rich visual summary cards. You can even load modular skills from a URL or browse community contributions on GitHub Discussions.

* **AI Chat with ASR & TTS**: Talk to your model instead of typing. Tap the mic button to dictate your message with on-device speech recognition, and tap the speaker on any reply (or turn on auto-play) to hear it read aloud. Choose your speech recognition and text-to-speech engines, voices, and languages in the chat's Audio settings.

* **XR Language Teacher**: Learn a new language from the world around you. Point your camera at an object and ask about it by image, voice, or text. Your AI teacher answers in the language you're learning, reads the answer aloud, and turns key words into vocabulary cards you can save and study later. Use it on your phone, or hands-free with supported Android XR glasses.

* **Instant Media Search**: Explore your photo library (or built-in sample media) with fast, search-as-you-type natural language queries and image-to-image similarity matching—with zero cloud roundtrips.

* **Video Moment Finder**: Pinpoint exact moments inside videos using natural language descriptions. Jump straight to highlighted timestamps on an interactive timeline, trim clips, and save or export your favorite moments

* **Ask Image**: Use multimodal power to identify objects, solve visual puzzles, or get detailed descriptions using your device’s camera or photo gallery.

* **Audio Scribe**: Transcribe and translate voice recordings into text in real-time using high-efficiency on-device language models.

* **Prompt Lab**: A dedicated workspace to test different prompts and single-turn use cases with granular control over model parameters like temperature and top-k.

* **Mobile Actions**: Unlock offline device controls and automated tasks powered entirely by a finetune of FunctionGemma 270m.

* **Tiny Garden**: A fun, experimental mini-game that uses natural language to plant and harvest a virtual garden using a finetune of FunctionGemma 270m.

* **Model Management & Benchmark**: Gallery is a flexible sandbox for a wide variety of open-source models. Easily download models from the list or load your own custom models. Manage your model library effortlessly and run benchmark tests to understand exactly how each model performs on your specific hardware.

* **100% On-Device Privacy**: All model inferences happen directly on your device hardware. No internet is required, ensuring total privacy for your prompts, images, and sensitive data.

## 🏁 Get Started in Minutes!

1. **Check OS Requirement**: Android 12 and up, and iOS 17 and up.
2.  **Download the App:**
    - Install the app from [Google Play](https://play.google.com/store/apps/details?id=com.google.ai.edge.gallery) or [App Store](https://apps.apple.com/us/app/google-ai-edge-gallery/id6749645337).
    - For users without Google Play access: install the apk from the [**latest release**](https://github.com/google-ai-edge/gallery/releases/latest/)
3.  **Install & Explore:** For detailed installation instructions (including for corporate devices) and a full user guide, head over to our [**Project Wiki**](https://github.com/google-ai-edge/gallery/wiki)!

## 🛠️ Technology Highlights

*   **Google AI Edge:** Core APIs and tools for on-device ML.
*   **LiteRT:** Lightweight runtime for optimized model execution.
*   **Hugging Face Integration:** For model discovery and download.

## ⌨️ Development

Check out the [development notes](DEVELOPMENT.md) for instructions about how to build the app locally.

## 🤝 Feedback

This is an **experimental Beta release**, and your input is crucial!

*   🐞 **Found a bug?** [Report it here!](https://github.com/google-ai-edge/gallery/issues/new?assignees=&labels=bug&template=bug_report.md&title=%5BBUG%5D)
*   💡 **Have an idea?** [Suggest a feature!](https://github.com/google-ai-edge/gallery/issues/new?assignees=&labels=enhancement&template=feature_request.md&title=%5BFEATURE%5D)

## 📄 License

Licensed under the Apache License, Version 2.0. See the [LICENSE](LICENSE) file for details.

## 🔗 Useful Links

*   [**Project Wiki (Detailed Guides)**](https://github.com/google-ai-edge/gallery/wiki)
*   [Hugging Face LiteRT Community](https://huggingface.co/litert-community)
*   [LiteRT-LM](https://github.com/google-ai-edge/LiteRT-LM)
*   [Google AI Edge Documentation](https://ai.google.dev/edge)
