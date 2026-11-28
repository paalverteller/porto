import type { ErrorReason, Locale } from "@/lib/porto/types";

const en = {
  app_name: "Porto",
  home_greeting: "What shall we read today?",
  home_search_hint: "Search files",
  home_open_file: "Open file",
  home_empty_title: "Nothing here yet. Open your first file",
  home_empty_formats: "Supported: TXT, LOG, MD, JSON, XML, CSV, TSV, PDF, FB2, EPUB",
  home_recent: "Recent",
  opening: "Opening…",
  search_none: "Nothing found",
  search_count: "{n} of {total}",
  search_prev: "Previous match",
  search_next: "Next match",
  search_clear: "Clear search",
  card_pin: "Pin",
  card_unpin: "Unpin",
  card_remove: "Remove from history",
  card_menu: "File actions",
  card_open: "{name}, {format}, {size}, {percent} percent read",
  viewer_back: "Back",
  viewer_search: "Search in document",
  viewer_appearance: "Appearance",
  viewer_listen: "Listen",
  viewer_overflow: "More",
  progress_percent: "{n}%",
  preview_truncated: "Preview window is truncated. The rest of this file is not shown.",
  listen_title: "Read aloud",
  listen_body:
    "We are considering this feature. It isn't available yet. Your tap is saved only on this phone.",
  listen_ok: "Got it",
  listen_never: "Don't show again",
  hint_title: "Open files in Porto right away?",
  hint_body: "In the app picker, tap Porto, then Always.",
  hint_how: "Show me how",
  hint_later: "Not now",
  help_title: "Default app for files",
  help_steps:
    "1. Open a file from a messenger. 2. In the picker, tap Porto. 3. Tap Always. If the picker doesn't appear, open your phone's default-apps settings (the path depends on your phone).",
  help_web_note:
    "On a phone, Porto can be chosen in the system picker. This browser preview cannot change the phone's default apps.",
  about_statement:
    "Porto has no network access. There are no ads, and technically there can't be.",
  about_check_title: "How to check",
  about_check_steps:
    "1. Open Porto's App info in your phone settings. 2. Tap Permissions. 3. Open the menu and choose All permissions. There should be no internet access in the list. Names vary by phone.",
  about_stores_title: "What Porto stores",
  about_stores_body:
    "History and reading positions stay on this phone. Copies of files from messengers are kept up to 14 days after last open, and unfinished ones while you keep reading them.",
  about_web_note:
    "This browser preview stores files only in this browser's storage and makes no network requests for your documents.",
  report_title: "Beta report",
  report_intro:
    "The report is a file. You decide where to send it. The contents and names of your files are never included.",
  report_preview: "What will be sent",
  report_share: "Share report",
  report_q1: "Where do you open files from?",
  report_q2: "Did you pick Always for Porto?",
  report_q3: "Which format is missing?",
  report_q3_hint: "For example, DOCX",
  report_prompt_title: "Help improve Porto",
  report_prompt_body: "Send a report: a file that never includes your files' contents.",
  report_prompt_action: "Prepare report",
  report_prompt_dismiss: "Not now",
  err_unsupported: "Porto can't open this format",
  err_corrupted: "The file is damaged or unreadable",
  err_too_large: "The file is too large",
  err_storage: "Not enough storage on this phone",
  err_zip_bomb: "The file did not pass the safety check",
  err_generic: "Couldn't open the file",
  settings_title: "Settings",
  settings_appearance: "Appearance",
  settings_storage: "Storage",
  settings_beta: "Beta and feedback",
  settings_privacy: "Privacy",
  settings_default: "Default app for files",
  settings_clear: "Clear copies",
  settings_clear_body:
    "Unpinned files will be deleted from this browser. Pinned files stay, with their places.",
  settings_clear_confirm: "Delete unpinned",
  settings_cancel: "Cancel",
  settings_language: "Language",
  settings_theme: "Theme",
  theme_system: "System",
  theme_light: "Light",
  theme_dark: "Dark",
  storage_copies: "Copies on this device",
  sample_open: "Open a sample",
  when_today: "today",
  when_yesterday: "yesterday",
  when_days: "{n} days ago",
  appearance_text_size: "Text size",
  appearance_line_height: "Line spacing",
  appearance_font: "Font",
  appearance_inter: "Inter",
  appearance_mono: "Monospace",
  appearance_reset: "Reset",
  appearance_preview: "A quiet carriage, a window, and one page.",
  source_telegram: "Telegram",
  source_whatsapp: "WhatsApp",
  source_max: "MAX",
  source_email: "Email",
  source_files: "Files",
  source_other: "Other",
  always_yes: "Yes",
  always_no: "No",
  always_unknown: "Don't know",
  close: "Close",
  copy_action: "Copy",
  copied: "Copied",
  lang_ru: "RU",
  lang_en: "EN",
} as const;

export type MsgKey = keyof typeof en;

const ru: Record<MsgKey, string> = {
  app_name: "Порто",
  home_greeting: "Что почитаем сегодня?",
  home_search_hint: "Поиск по файлам",
  home_open_file: "Открыть файл",
  home_empty_title: "Пока пусто. Откройте первый файл",
  home_empty_formats: "Поддерживаются: TXT, LOG, MD, JSON, XML, CSV, TSV, PDF, FB2, EPUB",
  home_recent: "Недавние",
  opening: "Открываем…",
  search_none: "Ничего не найдено",
  search_count: "{n} из {total}",
  search_prev: "Предыдущее совпадение",
  search_next: "Следующее совпадение",
  search_clear: "Очистить поиск",
  card_pin: "Закрепить",
  card_unpin: "Открепить",
  card_remove: "Удалить из истории",
  card_menu: "Действия с файлом",
  card_open: "{name}, {format}, {size}, прочитано {percent} процентов",
  viewer_back: "Назад",
  viewer_search: "Поиск в документе",
  viewer_appearance: "Оформление",
  viewer_listen: "Слушать",
  viewer_overflow: "Ещё",
  progress_percent: "{n}%",
  preview_truncated: "Окно предпросмотра обрезано. Остальная часть файла не показана.",
  listen_title: "Чтение вслух",
  listen_body:
    "Мы раздумываем над этой функцией. Сейчас её нет. Ваше нажатие сохранено только на этом телефоне.",
  listen_ok: "Понятно",
  listen_never: "Больше не показывать",
  hint_title: "Открывать файлы в Порто сразу?",
  hint_body: "В окне выбора приложения нажмите «Порто», затем «Всегда».",
  hint_how: "Показать как",
  hint_later: "Не сейчас",
  help_title: "Файлы по умолчанию",
  help_steps:
    "1. Откройте файл из мессенджера. 2. В окне выбора нажмите «Порто». 3. Нажмите «Всегда». Если окно не появляется, откройте настройки приложений по умолчанию (путь зависит от телефона).",
  help_web_note:
    "На телефоне Порто можно выбрать в системном окне. Этот просмотр в браузере не меняет приложения по умолчанию на телефоне.",
  about_statement: "Порто не имеет доступа в сеть. Рекламы нет и технически быть не может.",
  about_check_title: "Как проверить",
  about_check_steps:
    "1. Откройте «О приложении» для Порто в настройках телефона. 2. Выберите «Разрешения». 3. В меню откройте «Все разрешения». В списке не должно быть доступа в интернет. Названия пунктов зависят от телефона.",
  about_stores_title: "Что хранит Порто",
  about_stores_body:
    "История и места чтения остаются на этом телефоне. Копии файлов из мессенджеров хранятся до 14 дней с последнего открытия, а недочитанные — пока вы их читаете.",
  about_web_note:
    "Этот просмотр в браузере хранит файлы только в хранилище этого браузера и не делает сетевых запросов к вашим документам.",
  report_title: "Отчёт беты",
  report_intro:
    "Отчёт — это файл. Вы сами решаете, куда его отправить. Содержимое и названия ваших файлов в него не попадают.",
  report_preview: "Что будет отправлено",
  report_share: "Поделиться отчётом",
  report_q1: "Откуда вы открываете файлы?",
  report_q2: "Вы выбрали «Всегда» для Порто?",
  report_q3: "Какого формата не хватает?",
  report_q3_hint: "Например, DOCX",
  report_prompt_title: "Помогите улучшить Порто",
  report_prompt_body: "Отправьте отчёт: это файл без содержимого ваших файлов.",
  report_prompt_action: "Подготовить отчёт",
  report_prompt_dismiss: "Не сейчас",
  err_unsupported: "Этот формат Порто не открывает",
  err_corrupted: "Файл повреждён или не читается",
  err_too_large: "Файл слишком большой",
  err_storage: "Не хватает места на телефоне",
  err_zip_bomb: "Файл не прошёл проверку безопасности",
  err_generic: "Не удалось открыть файл",
  settings_title: "Настройки",
  settings_appearance: "Оформление",
  settings_storage: "Хранилище",
  settings_beta: "Бета и обратная связь",
  settings_privacy: "Конфиденциальность",
  settings_default: "Файлы по умолчанию",
  settings_clear: "Очистить копии",
  settings_clear_body:
    "Незакреплённые файлы будут удалены из этого браузера. Закреплённые останутся вместе с местом чтения.",
  settings_clear_confirm: "Удалить незакреплённые",
  settings_cancel: "Отмена",
  settings_language: "Язык",
  settings_theme: "Тема",
  theme_system: "Системная",
  theme_light: "Светлая",
  theme_dark: "Тёмная",
  storage_copies: "Копии на этом устройстве",
  sample_open: "Открыть пример",
  when_today: "сегодня",
  when_yesterday: "вчера",
  when_days: "{n} дн. назад",
  appearance_text_size: "Размер текста",
  appearance_line_height: "Интервал",
  appearance_font: "Шрифт",
  appearance_inter: "Inter",
  appearance_mono: "Моноширинный",
  appearance_reset: "Сбросить",
  appearance_preview: "Тихий вагон, окно и одна страница.",
  source_telegram: "Telegram",
  source_whatsapp: "WhatsApp",
  source_max: "MAX",
  source_email: "Email",
  source_files: "Files",
  source_other: "Другое",
  always_yes: "Да",
  always_no: "Нет",
  always_unknown: "Не знаю",
  close: "Закрыть",
  copy_action: "Копировать",
  copied: "Скопировано",
  lang_ru: "RU",
  lang_en: "EN",
};

export type TFunc = (key: MsgKey, vars?: Record<string, string | number>) => string;

export function detectLocale(): Locale {
  if (typeof navigator === "undefined") return "en";
  return navigator.language.toLowerCase().startsWith("ru") ? "ru" : "en";
}

export function translate(
  locale: Locale,
  key: MsgKey,
  vars?: Record<string, string | number>,
): string {
  let s: string = locale === "ru" ? ru[key] : en[key];
  if (vars) {
    for (const [name, value] of Object.entries(vars)) {
      s = s.split(`{${name}}`).join(String(value));
    }
  }
  return s;
}

export function errorMessageKey(reason: ErrorReason): MsgKey {
  switch (reason) {
    case "unsupported":
      return "err_unsupported";
    case "corrupted":
      return "err_corrupted";
    case "too_large":
      return "err_too_large";
    case "storage":
      return "err_storage";
    case "zip_bomb":
      return "err_zip_bomb";
    default:
      return "err_generic";
  }
}

export function numberedSteps(text: string): string[] {
  return text
    .split(/\s(?=\d+\.\s)/)
    .map((part) => part.replace(/^\d+\.\s*/, "").trim())
    .filter(Boolean);
}
