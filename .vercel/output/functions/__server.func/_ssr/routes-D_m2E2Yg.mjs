import { i as __toESM } from "../_runtime.mjs";
import { K as require_react, b as require_jsx_runtime } from "../_libs/@tanstack/react-router+[...].mjs";
import { _ as ChevronLeft, a as Settings, b as ArrowLeft, c as Pin, d as FileJson, f as FileCode, g as ChevronRight, h as CircleAlert, i as Table, l as FolderOpen, m as Copy, n as Volume2, o as Search, p as EllipsisVertical, s as ScrollText, t as X, u as FileText, v as Check, x as ALargeSmall, y as BookOpen } from "../_libs/lucide-react.mjs";
import { t as require_lib } from "../_libs/jszip+[...].mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/routes-D_m2E2Yg.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
var import_lib = /* @__PURE__ */ __toESM(require_lib());
var en = {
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
	listen_body: "We are considering this feature. It isn't available yet. Your tap is saved only on this phone.",
	listen_ok: "Got it",
	listen_never: "Don't show again",
	hint_title: "Open files in Porto right away?",
	hint_body: "In the app picker, tap Porto, then Always.",
	hint_how: "Show me how",
	hint_later: "Not now",
	help_title: "Default app for files",
	help_steps: "1. Open a file from a messenger. 2. In the picker, tap Porto. 3. Tap Always. If the picker doesn't appear, open your phone's default-apps settings (the path depends on your phone).",
	help_web_note: "On a phone, Porto can be chosen in the system picker. This browser preview cannot change the phone's default apps.",
	about_statement: "Porto has no network access. There are no ads, and technically there can't be.",
	about_check_title: "How to check",
	about_check_steps: "1. Open Porto's App info in your phone settings. 2. Tap Permissions. 3. Open the menu and choose All permissions. There should be no internet access in the list. Names vary by phone.",
	about_stores_title: "What Porto stores",
	about_stores_body: "History and reading positions stay on this phone. Copies of files from messengers are kept up to 14 days after last open, and unfinished ones while you keep reading them.",
	about_web_note: "This browser preview stores files only in this browser's storage and makes no network requests for your documents.",
	report_title: "Beta report",
	report_intro: "The report is a file. You decide where to send it. The contents and names of your files are never included.",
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
	settings_clear_body: "Unpinned files will be deleted from this browser. Pinned files stay, with their places.",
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
	lang_en: "EN"
};
var ru = {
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
	listen_body: "Мы раздумываем над этой функцией. Сейчас её нет. Ваше нажатие сохранено только на этом телефоне.",
	listen_ok: "Понятно",
	listen_never: "Больше не показывать",
	hint_title: "Открывать файлы в Порто сразу?",
	hint_body: "В окне выбора приложения нажмите «Порто», затем «Всегда».",
	hint_how: "Показать как",
	hint_later: "Не сейчас",
	help_title: "Файлы по умолчанию",
	help_steps: "1. Откройте файл из мессенджера. 2. В окне выбора нажмите «Порто». 3. Нажмите «Всегда». Если окно не появляется, откройте настройки приложений по умолчанию (путь зависит от телефона).",
	help_web_note: "На телефоне Порто можно выбрать в системном окне. Этот просмотр в браузере не меняет приложения по умолчанию на телефоне.",
	about_statement: "Порто не имеет доступа в сеть. Рекламы нет и технически быть не может.",
	about_check_title: "Как проверить",
	about_check_steps: "1. Откройте «О приложении» для Порто в настройках телефона. 2. Выберите «Разрешения». 3. В меню откройте «Все разрешения». В списке не должно быть доступа в интернет. Названия пунктов зависят от телефона.",
	about_stores_title: "Что хранит Порто",
	about_stores_body: "История и места чтения остаются на этом телефоне. Копии файлов из мессенджеров хранятся до 14 дней с последнего открытия, а недочитанные — пока вы их читаете.",
	about_web_note: "Этот просмотр в браузере хранит файлы только в хранилище этого браузера и не делает сетевых запросов к вашим документам.",
	report_title: "Отчёт беты",
	report_intro: "Отчёт — это файл. Вы сами решаете, куда его отправить. Содержимое и названия ваших файлов в него не попадают.",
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
	settings_clear_body: "Незакреплённые файлы будут удалены из этого браузера. Закреплённые останутся вместе с местом чтения.",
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
	lang_en: "EN"
};
function detectLocale() {
	if (typeof navigator === "undefined") return "en";
	return navigator.language.toLowerCase().startsWith("ru") ? "ru" : "en";
}
function translate(locale, key, vars) {
	let s = locale === "ru" ? ru[key] : en[key];
	if (vars) for (const [name, value] of Object.entries(vars)) s = s.split(`{${name}}`).join(String(value));
	return s;
}
function errorMessageKey(reason) {
	switch (reason) {
		case "unsupported": return "err_unsupported";
		case "corrupted": return "err_corrupted";
		case "too_large": return "err_too_large";
		case "storage": return "err_storage";
		case "zip_bomb": return "err_zip_bomb";
		default: return "err_generic";
	}
}
function numberedSteps(text) {
	return text.split(/\s(?=\d+\.\s)/).map((part) => part.replace(/^\d+\.\s*/, "").trim()).filter(Boolean);
}
var FORMAT_IDS = [
	"txt",
	"log",
	"json",
	"xml",
	"csv",
	"tsv",
	"md",
	"pdf",
	"fb2",
	"epub",
	"unsupported"
];
var TEXT_PREVIEW_CHARS = 2e6;
var TTL_MS = 12096e5;
function emptyOpens() {
	return {
		txt: 0,
		log: 0,
		json: 0,
		xml: 0,
		csv: 0,
		tsv: 0,
		md: 0,
		pdf: 0,
		fb2: 0,
		epub: 0,
		unsupported: 0
	};
}
var EXTENSIONS = {
	txt: "txt",
	log: "log",
	json: "json",
	xml: "xml",
	csv: "csv",
	tsv: "tsv",
	md: "md",
	markdown: "md",
	pdf: "pdf",
	fb2: "fb2",
	epub: "epub",
	docx: "unsupported",
	xlsx: "unsupported",
	pptx: "unsupported",
	rtf: "unsupported",
	djvu: "unsupported",
	djv: "unsupported",
	vcf: "unsupported",
	vcard: "unsupported",
	odt: "unsupported",
	ics: "unsupported"
};
var PLAIN = /* @__PURE__ */ new Set([
	"txt",
	"log",
	"json",
	"xml",
	"csv",
	"tsv"
]);
var MONO_DEFAULT = /* @__PURE__ */ new Set([
	"log",
	"json",
	"xml",
	"csv",
	"tsv"
]);
var LISTEN = /* @__PURE__ */ new Set([
	"txt",
	"md",
	"fb2",
	"epub",
	"log",
	"json",
	"xml",
	"csv",
	"tsv"
]);
var FILE_ACCEPT = [
	".txt",
	".log",
	".json",
	".xml",
	".csv",
	".tsv",
	".md",
	".markdown",
	".pdf",
	".fb2",
	".epub",
	".docx",
	".xlsx",
	".pptx",
	".rtf",
	".djvu",
	".djv",
	".vcf",
	".vcard",
	"text/plain",
	"text/markdown",
	"text/csv",
	"application/pdf",
	"application/epub+zip",
	"application/json",
	"application/xml",
	"text/xml"
].join(",");
function extensionOf(name) {
	const base = name.split(/[/\\]/).pop() ?? name;
	const dot = base.lastIndexOf(".");
	if (dot <= 0) return "";
	return base.slice(dot + 1).toLowerCase();
}
function isPlainText(format) {
	return PLAIN.has(format);
}
function isListenFormat(format) {
	return LISTEN.has(format);
}
function prefersMono(format, override) {
	if (!PLAIN.has(format)) return false;
	if (override === null) return MONO_DEFAULT.has(format);
	return override;
}
function latin1Head(bytes, count) {
	const n = Math.min(bytes.length, count);
	let out = "";
	for (let i = 0; i < n; i += 1) out += String.fromCharCode(bytes[i] ?? 0);
	return out;
}
function looksBinary(bytes) {
	const n = Math.min(bytes.length, 1024);
	if (n === 0) return false;
	let weird = 0;
	for (let i = 0; i < n; i += 1) {
		const c = bytes[i] ?? 0;
		if (c === 0) return true;
		if (c < 9 || c > 13 && c < 32) weird += 1;
	}
	return weird / n > .1;
}
function sniffMagic(bytes) {
	const head = latin1Head(bytes, 4096);
	const trimmed = head.trimStart();
	if (head.startsWith("%PDF")) return "pdf";
	if (trimmed.startsWith("{\\rtf")) return "unsupported";
	if (head.startsWith("AT&TFORM")) return "unsupported";
	if (trimmed.startsWith("BEGIN:VCARD")) return "unsupported";
	if (bytes.length >= 2 && bytes[0] === 80 && bytes[1] === 75) {
		const lower = head.toLowerCase();
		if (lower.includes("application/epub+zip") || lower.includes("epub")) return "epub";
		if (lower.includes("word/") || lower.includes("[content_types].xml") || lower.includes("xl/") || lower.includes("ppt/")) return "unsupported";
		return "unsupported";
	}
	if (trimmed.toLowerCase().includes("<fictionbook")) return "fb2";
	if (trimmed.startsWith("{") || trimmed.startsWith("[")) return "json";
	if (trimmed.startsWith("<")) {
		const lower = trimmed.slice(0, 200).toLowerCase();
		if (lower.startsWith("<html") || lower.includes("<html")) return "unsupported";
		return "xml";
	}
	if (looksBinary(bytes)) return "unsupported";
	return "txt";
}
function detectFormat(name, bytes) {
	const ext = extensionOf(name);
	if (ext && EXTENSIONS[ext]) return EXTENSIONS[ext];
	return sniffMagic(new Uint8Array(bytes.slice(0, Math.min(bytes.byteLength, 8192)))) ?? "unsupported";
}
function mimeFor(format, fallback) {
	if (fallback) return fallback;
	switch (format) {
		case "pdf": return "application/pdf";
		case "epub": return "application/epub+zip";
		case "json": return "application/json";
		case "xml":
		case "fb2": return "application/xml";
		case "md": return "text/markdown";
		case "csv": return "text/csv";
		case "tsv": return "text/tab-separated-values";
		default: return "text/plain";
	}
}
function decodeBytes(bytes) {
	const u8 = new Uint8Array(bytes);
	if (u8.length >= 2 && u8[0] === 255 && u8[1] === 254) return normalizeNewlines(new TextDecoder("utf-16le").decode(bytes));
	if (u8.length >= 2 && u8[0] === 254 && u8[1] === 255) return normalizeNewlines(new TextDecoder("utf-16be").decode(bytes));
	let offset = 0;
	if (u8.length >= 3 && u8[0] === 239 && u8[1] === 187 && u8[2] === 191) offset = 3;
	const head = latin1Head(u8.subarray(0, 240), 240);
	const declared = /encoding\s*=\s*["']([^"']+)["']/i.exec(head)?.[1]?.toLowerCase() ?? "";
	if (declared.includes("1251") || declared.includes("windows-1251") || declared.includes("cp1251")) return normalizeNewlines(safeDecode("windows-1251", u8.subarray(offset)));
	const utf8 = new TextDecoder("utf-8", { fatal: false }).decode(u8.subarray(offset));
	const reps = utf8.split("�").length - 1;
	if (reps >= 8 && reps / Math.max(utf8.length, 1) > .002) return normalizeNewlines(safeDecode("windows-1251", u8.subarray(offset)));
	return normalizeNewlines(utf8);
}
function safeDecode(label, bytes) {
	try {
		return new TextDecoder(label).decode(bytes);
	} catch {
		return new TextDecoder("utf-8", { fatal: false }).decode(bytes);
	}
}
function normalizeNewlines(text) {
	return text.replace(/\r\n/g, "\n").replace(/\r/g, "\n");
}
function clipText(text) {
	if (text.length <= 2e6) return {
		text,
		truncated: false
	};
	return {
		text: text.slice(0, TEXT_PREVIEW_CHARS),
		truncated: true
	};
}
function formatSize(bytes, locale) {
	const loc = locale === "ru" ? "ru-RU" : "en-US";
	const n = (value) => value.toLocaleString(loc, {
		maximumFractionDigits: 1,
		minimumFractionDigits: value >= 10 ? 0 : 1
	});
	if (bytes < 1024) return locale === "ru" ? `${bytes} Б` : `${bytes} B`;
	if (bytes < 1048576) return locale === "ru" ? `${n(bytes / 1024)} КБ` : `${n(bytes / 1024)} KB`;
	return locale === "ru" ? `${n(bytes / 1048576)} МБ` : `${n(bytes / 1048576)} MB`;
}
function formatWhen(ts, locale, now = Date.now()) {
	const start = (value) => {
		const date = new Date(value);
		date.setHours(0, 0, 0, 0);
		return date.getTime();
	};
	const diff = Math.round((start(now) - start(ts)) / 864e5);
	if (diff <= 0) return translate(locale, "when_today");
	if (diff === 1) return translate(locale, "when_yesterday");
	if (diff < 7) return translate(locale, "when_days", { n: diff });
	return new Date(ts).toLocaleDateString(locale === "ru" ? "ru-RU" : "en-US", {
		day: "numeric",
		month: "short"
	});
}
function chipLabel(format, name) {
	if (format !== "unsupported") return format.toUpperCase();
	return (extensionOf(name) || "file").toUpperCase();
}
var SURVEY_KEY = "porto-survey";
var SOURCES = [
	"telegram",
	"whatsapp",
	"max",
	"email",
	"files",
	"other"
];
function dayStamp(date = /* @__PURE__ */ new Date()) {
	return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(date.getDate()).padStart(2, "0")}`;
}
function daysSince(installDay, today) {
	const a = Date.parse(`${installDay}T00:00:00`);
	const b = Date.parse(`${today}T00:00:00`);
	if (Number.isNaN(a) || Number.isNaN(b)) return 0;
	return Math.max(0, Math.round((b - a) / 864e5));
}
function emptySurvey() {
	return {
		sources: [],
		always: null,
		missingFormat: ""
	};
}
function isSource(value) {
	return typeof value === "string" && SOURCES.some((item) => item === value);
}
function loadSurvey() {
	if (typeof localStorage === "undefined") return emptySurvey();
	try {
		const raw = localStorage.getItem(SURVEY_KEY);
		if (!raw) return emptySurvey();
		const parsed = JSON.parse(raw);
		if (!parsed || typeof parsed !== "object") return emptySurvey();
		const v = parsed;
		return {
			sources: Array.isArray(v.sources) ? v.sources.filter(isSource) : [],
			always: v.always === "yes" || v.always === "no" || v.always === "unknown" ? v.always : null,
			missingFormat: typeof v.missingFormat === "string" ? v.missingFormat.replace(/\s+/g, " ").trim().slice(0, 200) : ""
		};
	} catch {
		return emptySurvey();
	}
}
function saveSurvey(survey) {
	const clean = {
		sources: survey.sources.filter(isSource),
		always: survey.always,
		missingFormat: survey.missingFormat.replace(/\s+/g, " ").trim().slice(0, 200)
	};
	localStorage.setItem(SURVEY_KEY, JSON.stringify(clean));
}
function buildReport(metrics, locale, survey) {
	const generatedDay = dayStamp();
	const opensByFormat = { ...metrics.opens };
	for (const id of FORMAT_IDS) if (typeof opensByFormat[id] !== "number") opensByFormat[id] = 0;
	return {
		schemaVersion: 1,
		generatedDay,
		installDay: metrics.installDay,
		appVersion: "web-preview",
		locale,
		daysSinceInstall: daysSince(metrics.installDay, generatedDay),
		opensByFormat,
		listenTaps: metrics.listenTaps,
		survey: {
			sources: [...survey.sources],
			always: survey.always,
			missingFormat: survey.missingFormat.slice(0, 200)
		}
	};
}
function reportJson(report) {
	return JSON.stringify(report, null, 2);
}
function downloadReport(report) {
	const json = reportJson(report);
	const blob = new Blob([json], { type: "application/json" });
	const url = URL.createObjectURL(blob);
	const link = document.createElement("a");
	link.href = url;
	link.download = `porto-report-${report.generatedDay}.json`;
	document.body.appendChild(link);
	link.click();
	link.remove();
	URL.revokeObjectURL(url);
}
function cx(...parts) {
	return parts.filter(Boolean).join(" ");
}
function GradientSpinner({ label }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "porto-spinner",
		role: "status",
		"aria-label": label ?? "Porto"
	});
}
function ErrorPane({ title, line, actionLabel, onAction }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "flex min-h-dvh flex-col items-center justify-center gap-4 bg-bg px-6 text-center text-on",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "grid size-24 place-items-center rounded-full bg-error-container text-error",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(CircleAlert, {
					className: "size-10",
					"aria-hidden": true
				})
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h1", {
				className: "max-w-sm text-[22px] leading-7 font-medium",
				children: title
			}),
			line ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "max-w-sm text-sm leading-6 text-on-variant",
				children: line
			}) : null,
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
				type: "button",
				className: "mt-2 h-12 min-w-[120px] rounded-full bg-primary px-5 font-medium text-on-primary",
				onClick: onAction,
				children: actionLabel
			})
		]
	});
}
function Highlighted({ text, hits, start, active }) {
	if (hits.length === 0) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(import_jsx_runtime.Fragment, { children: text });
	const nodes = [];
	let cursor = 0;
	hits.forEach((hit, index) => {
		const globalIndex = start + index;
		if (hit.index > cursor) nodes.push(text.slice(cursor, hit.index));
		nodes.push(/* @__PURE__ */ (0, import_jsx_runtime.jsx)("mark", {
			"data-match": globalIndex,
			className: globalIndex === active ? "porto-hit porto-hit-active" : "porto-hit",
			children: text.slice(hit.index, hit.index + hit.length)
		}, globalIndex));
		cursor = hit.index + hit.length;
	});
	if (cursor < text.length) nodes.push(text.slice(cursor));
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(import_jsx_runtime.Fragment, { children: nodes });
}
function Sheet({ title, closeLabel, onClose, children, tall }) {
	(0, import_react.useEffect)(() => {
		const onKey = (event) => {
			if (event.key === "Escape") onClose();
		};
		window.addEventListener("keydown", onKey);
		return () => window.removeEventListener("keydown", onKey);
	}, [onClose]);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "fixed inset-0 z-40 flex items-end justify-center",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
			type: "button",
			"aria-label": closeLabel,
			className: "porto-scrim absolute inset-0",
			onClick: onClose
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			role: "dialog",
			"aria-modal": "true",
			"aria-label": title,
			className: cx("relative z-10 w-full max-w-[640px] overflow-auto rounded-t-[28px] bg-surface px-4 pt-3 pb-[max(16px,env(safe-area-inset-bottom))]", tall ? "max-h-[80dvh]" : "max-h-[46dvh]"),
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "mx-auto mb-3 h-1 w-8 rounded-full bg-on-variant/40",
				"aria-hidden": true
			}), children]
		})]
	});
}
function Segmented({ label, value, options, onChange }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		role: "radiogroup",
		"aria-label": label,
		className: "flex rounded-full bg-surface-high p-1",
		children: options.map((option) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
			type: "button",
			role: "radio",
			"aria-checked": value === option.id,
			className: cx("min-h-12 min-w-0 flex-1 rounded-full px-2 py-2 text-center text-sm leading-4 break-words", value === option.id ? "bg-bg font-medium text-on" : "text-on-variant"),
			onClick: () => onChange(option.id),
			children: option.label
		}, option.id))
	});
}
function SubScreen({ title, backLabel, onBack, children }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "min-h-dvh bg-bg text-on",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("header", {
			className: "sticky top-0 z-10 flex h-16 items-center gap-1 bg-bg px-2",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
				type: "button",
				"aria-label": backLabel,
				className: "grid size-12 shrink-0 place-items-center rounded-full",
				onClick: onBack,
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowLeft, {
					className: "size-6",
					"aria-hidden": true
				})
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h1", {
				className: "truncate text-[22px] leading-7 font-medium",
				children: title
			})]
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "mx-auto flex w-full max-w-[680px] flex-col gap-4 px-4 pb-16",
			children
		})]
	});
}
function SettingsScreen({ t, settings, locale, bytes, unpinned, onBack, onChange, onClear, onAbout, onReport, onHelp }) {
	const [confirm, setConfirm] = (0, import_react.useState)(false);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(SubScreen, {
		title: t("settings_title"),
		backLabel: t("viewer_back"),
		onBack,
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
				className: "rounded-[28px] bg-surface p-4",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
						className: "text-base font-medium",
						children: t("settings_appearance")
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mt-1 mb-3 text-sm text-on-variant",
						children: t("settings_theme")
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Segmented, {
						label: t("settings_theme"),
						value: settings.theme,
						onChange: (theme) => onChange({ theme }),
						options: [
							{
								id: "system",
								label: t("theme_system")
							},
							{
								id: "light",
								label: t("theme_light")
							},
							{
								id: "dark",
								label: t("theme_dark")
							}
						]
					})
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
				className: "rounded-[28px] bg-surface p-4",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
					className: "mb-3 text-base font-medium",
					children: t("settings_language")
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Segmented, {
					label: t("settings_language"),
					value: locale,
					onChange: (next) => onChange({
						locale: next,
						localeChosen: true
					}),
					options: [{
						id: "ru",
						label: t("lang_ru")
					}, {
						id: "en",
						label: t("lang_en")
					}]
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
				className: "rounded-[28px] bg-surface p-4",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
						className: "text-base font-medium",
						children: t("settings_storage")
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
						className: "mt-2 text-sm text-on-variant",
						children: [
							t("storage_copies"),
							" · ",
							formatSize(bytes, locale)
						]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						type: "button",
						className: "mt-3 h-12 px-1 font-medium text-error disabled:opacity-40",
						disabled: unpinned === 0,
						onClick: () => setConfirm(true),
						children: t("settings_clear")
					})
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
				type: "button",
				className: "flex min-h-14 w-full items-center justify-between rounded-[28px] bg-surface px-4 text-left",
				onClick: onReport,
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					className: "min-w-0 flex-1 pr-3 font-medium break-words",
					children: t("settings_beta")
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronRight, {
					className: "size-5 shrink-0 text-on-variant",
					"aria-hidden": true
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
				type: "button",
				className: "flex min-h-14 w-full items-center justify-between rounded-[28px] bg-surface px-4 text-left",
				onClick: onAbout,
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					className: "min-w-0 flex-1 pr-3 font-medium break-words",
					children: t("settings_privacy")
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronRight, {
					className: "size-5 shrink-0 text-on-variant",
					"aria-hidden": true
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
				type: "button",
				className: "flex min-h-14 w-full items-center justify-between rounded-[28px] bg-surface px-4 text-left",
				onClick: onHelp,
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					className: "min-w-0 flex-1 pr-3 font-medium break-words",
					children: t("settings_default")
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronRight, {
					className: "size-5 shrink-0 text-on-variant",
					"aria-hidden": true
				})]
			}),
			confirm ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "fixed inset-0 z-40 grid place-items-center px-4",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					"aria-label": t("close"),
					className: "porto-scrim absolute inset-0",
					onClick: () => setConfirm(false)
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					role: "dialog",
					"aria-modal": "true",
					"aria-label": t("settings_clear"),
					className: "relative w-full max-w-sm rounded-[28px] bg-surface p-5",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
							className: "text-lg font-medium",
							children: t("settings_clear")
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "mt-2 text-sm leading-6 text-on-variant",
							children: t("settings_clear_body")
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "mt-4 flex flex-wrap justify-end gap-2",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								className: "h-12 px-4",
								onClick: () => setConfirm(false),
								children: t("settings_cancel")
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								className: "h-12 rounded-full bg-error px-4 text-center font-medium break-words text-bg",
								onClick: () => {
									setConfirm(false);
									onClear();
								},
								children: t("settings_clear_confirm")
							})]
						})
					]
				})]
			}) : null
		]
	});
}
function AboutScreen({ t, onBack }) {
	const steps = numberedSteps(t("about_check_steps"));
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(SubScreen, {
		title: t("settings_privacy"),
		backLabel: t("viewer_back"),
		onBack,
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("section", {
				className: "rounded-[28px] bg-surface p-4",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "text-base leading-6 font-medium",
					children: t("about_statement")
				})
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
				className: "rounded-[28px] bg-surface p-4",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
						className: "text-base font-medium",
						children: t("about_check_title")
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("ol", {
						className: "mt-4 flex flex-col gap-4",
						children: steps.map((step, index) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("li", {
							className: "flex gap-3",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "grid size-10 shrink-0 place-items-center rounded-full bg-surface-high text-sm font-medium",
								children: index + 1
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "pt-2 text-sm leading-6",
								children: step
							})]
						}, step))
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mt-4 text-sm leading-6 text-on-variant",
						children: t("about_web_note")
					})
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
				className: "rounded-[28px] bg-surface p-4",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
					className: "text-base font-medium",
					children: t("about_stores_title")
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "mt-2 text-sm leading-6 text-on-variant",
					children: t("about_stores_body")
				})]
			})
		]
	});
}
function HelpScreen({ t, onBack }) {
	const steps = numberedSteps(t("help_steps"));
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SubScreen, {
		title: t("help_title"),
		backLabel: t("viewer_back"),
		onBack,
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
			className: "rounded-[28px] bg-surface p-4",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("ol", {
				className: "flex flex-col gap-4",
				children: steps.map((step, index) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("li", {
					className: "flex gap-3",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "grid size-10 shrink-0 place-items-center rounded-full bg-surface-high text-sm font-medium",
						children: index + 1
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "pt-2 text-sm leading-6",
						children: step
					})]
				}, step))
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "mt-4 text-sm leading-6 text-on-variant",
				children: t("help_web_note")
			})]
		})
	});
}
var SOURCE_KEYS = [
	{
		id: "telegram",
		key: "source_telegram"
	},
	{
		id: "whatsapp",
		key: "source_whatsapp"
	},
	{
		id: "max",
		key: "source_max"
	},
	{
		id: "email",
		key: "source_email"
	},
	{
		id: "files",
		key: "source_files"
	},
	{
		id: "other",
		key: "source_other"
	}
];
function ReportScreen({ t, locale, metrics, onBack }) {
	const [survey, setSurvey] = (0, import_react.useState)(() => loadSurvey());
	const report = (0, import_react.useMemo)(() => buildReport(metrics, locale, survey), [
		metrics,
		locale,
		survey
	]);
	const json = reportJson(report);
	function update(next) {
		const clean = {
			...next,
			missingFormat: next.missingFormat.slice(0, 200)
		};
		setSurvey(clean);
		saveSurvey(clean);
	}
	function toggleSource(id) {
		const sources = survey.sources.includes(id) ? survey.sources.filter((item) => item !== id) : [...survey.sources, id];
		update({
			...survey,
			sources
		});
	}
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(SubScreen, {
		title: t("report_title"),
		backLabel: t("viewer_back"),
		onBack,
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("section", {
				className: "rounded-[28px] bg-surface p-4",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "text-sm leading-6",
					children: t("report_intro")
				})
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
				className: "rounded-[28px] bg-surface p-4",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
					className: "text-base font-medium",
					children: t("report_q1")
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "mt-3 flex flex-wrap gap-2",
					children: SOURCE_KEYS.map((source) => {
						const on = survey.sources.includes(source.id);
						return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							"aria-pressed": on,
							className: `min-h-11 rounded-2xl px-3 text-sm ${on ? "bg-primary-container text-on-primary-container" : "bg-surface-high"}`,
							onClick: () => toggleSource(source.id),
							children: t(source.key)
						}, source.id);
					})
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
				className: "rounded-[28px] bg-surface p-4",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
					className: "mb-3 text-base font-medium",
					children: t("report_q2")
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "flex flex-wrap gap-2",
					role: "radiogroup",
					"aria-label": t("report_q2"),
					children: [
						["yes", "always_yes"],
						["no", "always_no"],
						["unknown", "always_unknown"]
					].map(([id, key]) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						type: "button",
						role: "radio",
						"aria-checked": survey.always === id,
						className: `min-h-11 rounded-2xl px-3 text-sm ${survey.always === id ? "bg-primary-container text-on-primary-container" : "bg-surface-high"}`,
						onClick: () => update({
							...survey,
							always: id
						}),
						children: t(key)
					}, id))
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
				className: "rounded-[28px] bg-surface p-4",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
						className: "text-base font-medium",
						children: t("report_q3")
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("textarea", {
						value: survey.missingFormat,
						maxLength: 200,
						rows: 3,
						placeholder: t("report_q3_hint"),
						"aria-label": t("report_q3"),
						className: "mt-3 w-full resize-none rounded-2xl bg-surface-high px-3 py-3 outline-none",
						onChange: (event) => update({
							...survey,
							missingFormat: event.target.value.slice(0, 200)
						})
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
						className: "mt-1 text-right text-[12px] text-on-variant",
						children: [survey.missingFormat.length, "/200"]
					})
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
				className: "rounded-[28px] bg-surface p-4",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
						className: "text-base font-medium",
						children: t("report_preview")
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("pre", {
						className: "mt-3 overflow-x-auto rounded-2xl bg-surface-high p-4 font-mono text-[12px] leading-5",
						children: json
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						type: "button",
						className: "mt-4 h-12 rounded-full bg-primary px-5 font-medium text-on-primary",
						onClick: () => downloadReport(report),
						children: t("report_share")
					})
				]
			})
		]
	});
}
function HomeScreen({ t, locale, docs, banner, onOpenFile, onOpenSample, onOpenDoc, onTogglePin, onRemove, onSettings, onBannerPrimary, onBannerDismiss }) {
	const fileRef = (0, import_react.useRef)(null);
	const inputRef = (0, import_react.useRef)(null);
	const menuRef = (0, import_react.useRef)(null);
	const [query, setQuery] = (0, import_react.useState)("");
	const [searching, setSearching] = (0, import_react.useState)(false);
	const [menuId, setMenuId] = (0, import_react.useState)(null);
	const needle = query.trim().toLowerCase();
	const shown = needle ? docs.filter((doc) => doc.name.toLowerCase().includes(needle)) : docs;
	const searchMode = searching || query.length > 0;
	(0, import_react.useEffect)(() => {
		if (!menuId) return;
		const onDown = (event) => {
			const target = event.target;
			if (!(target instanceof Node)) return;
			if (menuRef.current?.contains(target)) return;
			event.preventDefault();
			event.stopPropagation();
			setMenuId(null);
		};
		const onKey = (event) => {
			if (event.key === "Escape") setMenuId(null);
		};
		window.addEventListener("pointerdown", onDown, true);
		window.addEventListener("keydown", onKey);
		return () => {
			window.removeEventListener("pointerdown", onDown, true);
			window.removeEventListener("keydown", onKey);
		};
	}, [menuId]);
	function pick() {
		fileRef.current?.click();
	}
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "min-h-dvh overflow-x-hidden bg-bg text-on",
		"data-screen": "home",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "mx-auto w-full max-w-[960px] px-4 pt-8 pb-36",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "relative",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							"aria-label": t("settings_title"),
							className: "absolute top-0 right-0 grid size-12 place-items-center rounded-full",
							onClick: onSettings,
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Settings, {
								className: "size-6",
								"aria-hidden": true
							})
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h1", {
							className: "porto-gradient-text line-clamp-2 max-w-[18ch] pr-14 text-[36px] leading-[44px] font-medium",
							children: t("home_greeting")
						})]
					}),
					banner ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
						className: "mt-6 rounded-[28px] bg-surface p-4",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
								className: "text-base font-medium",
								children: banner === "report" ? t("report_prompt_title") : t("hint_title")
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-1 text-sm leading-6 text-on-variant",
								children: banner === "report" ? t("report_prompt_body") : t("hint_body")
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "mt-3 flex flex-wrap items-center gap-1",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									type: "button",
									className: "h-11 rounded-full bg-surface-high px-4 font-medium",
									onClick: onBannerPrimary,
									children: banner === "report" ? t("report_prompt_action") : t("hint_how")
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									type: "button",
									className: "h-11 px-3 text-on-variant",
									onClick: onBannerDismiss,
									children: banner === "report" ? t("report_prompt_dismiss") : t("hint_later")
								})]
							})
						]
					}) : null,
					docs.length === 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex flex-col items-center px-2 py-16 text-center",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								className: "grid size-24 place-items-center rounded-full bg-surface text-on",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(BookOpen, {
									className: "size-10",
									"aria-hidden": true
								})
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
								className: "mt-6 max-w-xs text-[22px] leading-7 font-medium",
								children: t("home_empty_title")
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-2 max-w-sm text-sm leading-6 text-on-variant",
								children: t("home_empty_formats")
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								className: "mt-6 h-12 rounded-full bg-surface-high px-5 font-medium",
								onClick: pick,
								children: t("home_open_file")
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								className: "mt-1 h-12 px-4 font-medium text-primary",
								onClick: onOpenSample,
								children: t("sample_open")
							})
						]
					}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
						className: "mt-8 text-[22px] leading-7 font-medium",
						children: t("home_recent")
					}), shown.length === 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mt-6 text-sm text-on-variant",
						children: t("search_none")
					}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "mt-4 grid grid-cols-[repeat(auto-fill,minmax(168px,1fr))] gap-3",
						children: shown.map((doc) => {
							const percent = Math.round(doc.progress * 100);
							const size = formatSize(doc.size, locale);
							const chip = chipLabel(doc.format, doc.name);
							const label = t("card_open", {
								name: doc.name,
								format: chip,
								size,
								percent
							});
							return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "porto-card relative rounded-[28px] bg-surface",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									ref: menuId === doc.id ? menuRef : void 0,
									className: "absolute top-1 right-1 z-10",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
										type: "button",
										"aria-label": t("card_menu"),
										"aria-haspopup": "menu",
										"aria-expanded": menuId === doc.id,
										className: "grid size-12 place-items-center rounded-full",
										onClick: () => setMenuId((current) => current === doc.id ? null : doc.id),
										children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(EllipsisVertical, {
											className: "size-5",
											"aria-hidden": true
										})
									}), menuId === doc.id ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										role: "menu",
										className: "absolute top-12 right-0 w-56 rounded-2xl bg-surface-high p-1",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											type: "button",
											role: "menuitem",
											className: "flex h-12 w-full items-center rounded-xl px-3 text-left",
											onClick: () => {
												setMenuId(null);
												onTogglePin(doc.id);
											},
											children: doc.pinned ? t("card_unpin") : t("card_pin")
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											type: "button",
											role: "menuitem",
											className: "flex h-12 w-full items-center rounded-xl px-3 text-left text-error",
											onClick: () => {
												setMenuId(null);
												onRemove(doc.id);
											},
											children: t("card_remove")
										})]
									}) : null]
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
									type: "button",
									className: "flex w-full flex-col rounded-[28px] p-4 text-left",
									"aria-label": label,
									onClick: () => onOpenDoc(doc.id),
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
											className: "inline-flex h-8 items-center self-start rounded-2xl bg-surface-high px-2 text-[12px] leading-4 tracking-wide uppercase",
											children: chip
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
											className: "mt-3 grid size-[72px] place-items-center rounded-full bg-surface-high text-on",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(FormatIcon, { format: doc.format })
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
											className: "mt-3 flex items-start gap-1 pr-6",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
												className: "line-clamp-2 min-w-0 flex-1 font-medium break-words",
												children: doc.name
											}), doc.pinned || doc.autoPinned ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Pin, {
												className: "mt-1 size-4 shrink-0 text-on-variant",
												"aria-hidden": true
											}) : null]
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
											className: "mt-1 text-[12px] leading-4 text-on-variant",
											children: [
												chip,
												" · ",
												size,
												" · ",
												formatWhen(doc.lastOpenedAt, locale)
											]
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
											className: "mt-3 h-1 overflow-hidden rounded-full bg-surface-highest",
											"aria-hidden": true,
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
												className: "block h-full rounded-full bg-on-variant",
												style: { width: `${percent}%` }
											})
										})
									]
								})]
							}, doc.id);
						})
					})] })
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "pointer-events-none fixed inset-x-0 bottom-0 z-30 flex justify-center px-4 pb-[max(16px,env(safe-area-inset-bottom))]",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "pointer-events-auto flex h-16 w-full max-w-[560px] items-center gap-1 rounded-full bg-surface-high pr-2 pl-1",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							"aria-label": t("home_search_hint"),
							className: "grid size-12 shrink-0 place-items-center rounded-full",
							onClick: () => inputRef.current?.focus(),
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Search, {
								className: "size-6",
								"aria-hidden": true
							})
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							ref: inputRef,
							value: query,
							onChange: (event) => setQuery(event.target.value),
							onFocus: () => setSearching(true),
							onBlur: () => setSearching(false),
							placeholder: t("home_search_hint"),
							"aria-label": t("home_search_hint"),
							autoCapitalize: "off",
							autoCorrect: "off",
							spellCheck: false,
							className: "min-w-0 flex-1 bg-transparent outline-none placeholder:text-on-variant"
						}),
						searchMode ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							"aria-label": t("search_clear"),
							className: "grid size-12 shrink-0 place-items-center rounded-full",
							onClick: () => {
								setQuery("");
								setSearching(false);
								inputRef.current?.blur();
							},
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, {
								className: "size-6",
								"aria-hidden": true
							})
						}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
							type: "button",
							className: "inline-flex h-12 shrink-0 items-center gap-2 rounded-full bg-primary px-4 font-medium text-on-primary",
							onClick: pick,
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FolderOpen, {
								className: "size-5",
								"aria-hidden": true
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "max-[359px]:hidden",
								children: t("home_open_file")
							})]
						})
					]
				})
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
				ref: fileRef,
				type: "file",
				accept: FILE_ACCEPT,
				className: "hidden",
				tabIndex: -1,
				onChange: (event) => {
					const file = event.target.files?.[0];
					event.target.value = "";
					if (file) onOpenFile(file);
				}
			})
		]
	});
}
function FormatIcon({ format }) {
	const className = "size-10";
	switch (format) {
		case "epub":
		case "fb2": return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(BookOpen, {
			className,
			"aria-hidden": true
		});
		case "json": return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(FileJson, {
			className,
			"aria-hidden": true
		});
		case "xml":
		case "md": return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(FileCode, {
			className,
			"aria-hidden": true
		});
		case "csv":
		case "tsv": return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Table, {
			className,
			"aria-hidden": true
		});
		case "log": return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ScrollText, {
			className,
			"aria-hidden": true
		});
		default: return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(FileText, {
			className,
			"aria-hidden": true
		});
	}
}
var TEXT_READ_CAP = 20971520;
function entrySizes(entry) {
	const data = entry._data;
	return {
		uncompressed: typeof data?.uncompressedSize === "number" ? data.uncompressedSize : 0,
		compressed: typeof data?.compressedSize === "number" ? data.compressedSize : 0
	};
}
function isBomb(stat) {
	if (stat.uncompressed > 31457280) return true;
	if (stat.compressed > 0 && stat.uncompressed / stat.compressed > 80 && stat.uncompressed > 1e6) return true;
	return false;
}
function findZip(zip, path) {
	const cleaned = path.replace(/^\/+/, "");
	let decoded = cleaned;
	try {
		decoded = decodeURIComponent(cleaned);
	} catch {
		decoded = cleaned;
	}
	for (const candidate of [cleaned, decoded]) {
		const hit = zip.file(candidate);
		if (hit && !hit.dir) return hit;
	}
	const lower = decoded.toLowerCase();
	let found = null;
	zip.forEach((rel, entry) => {
		if (found || entry.dir) return;
		if (rel.replace(/^\/+/, "").toLowerCase() === lower) found = entry;
	});
	return found;
}
function joinPath(base, rel) {
	if (/^[a-z][a-z0-9+.-]*:/i.test(rel)) return rel;
	const raw = rel.startsWith("/") ? rel.slice(1) : `${base}${rel}`;
	const out = [];
	for (const part of raw.split("/")) {
		if (!part || part === ".") continue;
		if (part === "..") out.pop();
		else try {
			out.push(decodeURIComponent(part));
		} catch {
			out.push(part);
		}
	}
	return out.join("/");
}
function dirname(path) {
	const i = path.lastIndexOf("/");
	return i >= 0 ? path.slice(0, i + 1) : "";
}
function norm$1(value) {
	return (value ?? "").replace(/\s+/g, " ").trim();
}
function localNameIs(el, name) {
	return el.localName.toLowerCase() === name;
}
function firstByLocal(root, name) {
	const all = root.querySelectorAll("*");
	for (const el of all) if (el.localName.toLowerCase() === name) return el;
	return null;
}
function attr(el, name) {
	const direct = el.getAttribute(name);
	if (direct) return direct;
	for (const item of el.attributes) if (item.localName.toLowerCase() === name.toLowerCase()) return item.value;
	return "";
}
async function parseEpub(bytes) {
	const urls = [];
	const revoke = () => {
		for (const url of urls) URL.revokeObjectURL(url);
		urls.length = 0;
	};
	let zip;
	try {
		zip = await import_lib.default.loadAsync(bytes);
	} catch {
		return { error: "corrupted" };
	}
	let totalUncompressed = 0;
	let bomb = false;
	zip.forEach((_rel, entry) => {
		if (entry.dir) return;
		const stat = entrySizes(entry);
		totalUncompressed += stat.uncompressed;
		if (isBomb(stat)) bomb = true;
	});
	if (bomb || totalUncompressed > 83886080) return { error: "zip_bomb" };
	const container = findZip(zip, "META-INF/container.xml");
	if (!container) return { error: "corrupted" };
	let containerXml = "";
	try {
		containerXml = await container.async("string");
	} catch {
		return { error: "corrupted" };
	}
	const containerDoc = new DOMParser().parseFromString(containerXml, "application/xml");
	if (containerDoc.querySelector("parsererror")) return { error: "corrupted" };
	const rootfile = firstByLocal(containerDoc, "rootfile");
	const opfPath = rootfile ? attr(rootfile, "full-path") : "";
	if (!opfPath) return { error: "corrupted" };
	const opfEntry = findZip(zip, opfPath);
	if (!opfEntry) return { error: "corrupted" };
	let opfXml = "";
	try {
		opfXml = await opfEntry.async("string");
	} catch {
		return { error: "corrupted" };
	}
	const opf = new DOMParser().parseFromString(opfXml, "application/xml");
	if (opf.querySelector("parsererror")) return { error: "corrupted" };
	const metadata = firstByLocal(opf, "metadata");
	const title = norm$1(metadata ? firstByLocal(metadata, "title")?.textContent : "");
	const manifest = /* @__PURE__ */ new Map();
	const manifestEl = firstByLocal(opf, "manifest");
	if (manifestEl) for (const item of Array.from(manifestEl.children)) {
		if (!localNameIs(item, "item")) continue;
		const id = attr(item, "id");
		const href = attr(item, "href");
		const type = attr(item, "media-type");
		if (id && href) manifest.set(id, {
			href,
			type
		});
	}
	const spine = firstByLocal(opf, "spine");
	const order = [];
	if (spine) for (const item of Array.from(spine.children)) {
		if (!localNameIs(item, "itemref")) continue;
		const idref = attr(item, "idref");
		if (idref) order.push(idref);
	}
	if (order.length === 0) return { error: "corrupted" };
	const base = dirname(opfPath.replace(/^\/+/, ""));
	const blocks = [];
	let used = 0;
	let rawRead = 0;
	let truncated = false;
	if (title) {
		blocks.push({
			t: "h",
			level: 1,
			inlines: [{
				t: "text",
				v: title.slice(0, 500)
			}]
		});
		used += Math.min(title.length, 500);
	}
	const imageCache = /* @__PURE__ */ new Map();
	const imageUrl = async (path) => {
		if (imageCache.has(path)) return imageCache.get(path) ?? null;
		const entry = findZip(zip, path);
		if (!entry) return null;
		const stat = entrySizes(entry);
		if (isBomb(stat) || stat.uncompressed > 8388608) return null;
		try {
			const blob = await entry.async("blob");
			const type = blob.type || guessImageType(path);
			const url = URL.createObjectURL(type ? new Blob([blob], { type }) : blob);
			urls.push(url);
			imageCache.set(path, url);
			return url;
		} catch {
			return null;
		}
	};
	for (const idref of order) {
		if (truncated || used >= 2e6 || rawRead >= TEXT_READ_CAP) {
			truncated = true;
			break;
		}
		const item = manifest.get(idref);
		if (!item) continue;
		const type = item.type.toLowerCase();
		const hrefLower = item.href.toLowerCase();
		if (!(type.includes("html") || type.includes("xml") || hrefLower.endsWith(".xhtml") || hrefLower.endsWith(".html") || hrefLower.endsWith(".htm"))) continue;
		const path = joinPath(base, item.href);
		const entry = findZip(zip, path);
		if (!entry) continue;
		const stat = entrySizes(entry);
		if (isBomb(stat)) {
			revoke();
			return { error: "zip_bomb" };
		}
		if (stat.uncompressed > 2e6) {
			truncated = true;
			continue;
		}
		let html = "";
		try {
			html = await entry.async("string");
		} catch {
			continue;
		}
		rawRead += html.length;
		if (rawRead > TEXT_READ_CAP) {
			truncated = true;
			break;
		}
		const before = used;
		await htmlToBlocks(html, path, blocks, () => used, (n) => {
			used = n;
		}, () => {
			truncated = true;
		}, imageUrl);
		if (used === before && html.length > 0 && blocks.length === (title ? 1 : 0)) {
			const fallback = norm$1(stripTags(html));
			if (fallback) {
				const slice = fallback.slice(0, TEXT_PREVIEW_CHARS - used);
				used += slice.length;
				blocks.push({
					t: "p",
					inlines: [{
						t: "text",
						v: slice
					}]
				});
			}
		}
		if (used >= 2e6) truncated = true;
	}
	if (!blocks.some((block) => block.t === "p" || block.t === "h" || block.t === "li")) {
		revoke();
		return { error: "corrupted" };
	}
	return {
		blocks,
		urls: [...urls],
		truncated
	};
}
function guessImageType(path) {
	const lower = path.toLowerCase();
	if (lower.endsWith(".png")) return "image/png";
	if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
	if (lower.endsWith(".gif")) return "image/gif";
	if (lower.endsWith(".webp")) return "image/webp";
	if (lower.endsWith(".svg")) return "image/svg+xml";
	return "";
}
function stripTags(html) {
	return html.replace(/<script[\s\S]*?<\/script>/gi, " ").replace(/<style[\s\S]*?<\/style>/gi, " ").replace(/<[^>]+>/g, " ");
}
async function htmlToBlocks(html, chapterPath, blocks, getUsed, setUsed, markTruncated, imageUrl) {
	const doc = new DOMParser().parseFromString(html, "text/html");
	doc.querySelectorAll("script, style, noscript, iframe, object, link, template").forEach((node) => {
		node.remove();
	});
	const chapterBase = dirname(chapterPath);
	const take = (value) => {
		const clean = norm$1(value);
		if (!clean) return null;
		const used = getUsed();
		if (used >= 2e6) {
			markTruncated();
			return null;
		}
		const slice = clean.slice(0, TEXT_PREVIEW_CHARS - used);
		setUsed(used + slice.length);
		if (slice.length < clean.length) markTruncated();
		return slice;
	};
	const textInlines = (value) => {
		const slice = take(value);
		if (!slice) return null;
		return [{
			t: "text",
			v: slice
		}];
	};
	async function walk(node) {
		if (getUsed() >= 2e6) return;
		for (const child of Array.from(node.children)) {
			if (getUsed() >= 2e6) return;
			const tag = child.tagName.toLowerCase();
			if (/^h[1-6]$/.test(tag)) {
				const inlines = textInlines(child.textContent ?? "");
				if (inlines) blocks.push({
					t: "h",
					level: Number(tag[1]),
					inlines
				});
				continue;
			}
			if (tag === "p") {
				const inlines = textInlines(child.textContent ?? "");
				if (inlines) blocks.push({
					t: "p",
					inlines
				});
				continue;
			}
			if (tag === "blockquote") {
				const inlines = textInlines(child.textContent ?? "");
				if (inlines) blocks.push({
					t: "quote",
					inlines
				});
				continue;
			}
			if (tag === "pre") {
				const slice = take(child.textContent ?? "");
				if (slice) blocks.push({
					t: "code",
					code: slice
				});
				continue;
			}
			if (tag === "hr") {
				blocks.push({ t: "hr" });
				continue;
			}
			if (tag === "img") {
				await pushImage(child);
				continue;
			}
			if (tag === "ul" || tag === "ol") {
				await walkList(child, tag === "ol", 0);
				continue;
			}
			if (tag === "table") {
				pushTable(child);
				continue;
			}
			if (tag === "br") continue;
			if (child.children.length === 0) {
				const inlines = textInlines(child.textContent ?? "");
				if (inlines) blocks.push({
					t: "p",
					inlines
				});
			} else if (child.querySelectorAll("img").length === 0 && child.querySelectorAll("p, h1, h2, h3, h4, h5, h6, li, blockquote, pre, table").length === 0) {
				const inlines = textInlines(child.textContent ?? "");
				if (inlines) blocks.push({
					t: "p",
					inlines
				});
			} else await walk(child);
		}
	}
	async function walkList(list, ordered, depth) {
		let index = 1;
		for (const li of Array.from(list.children)) {
			if (li.tagName.toLowerCase() !== "li") continue;
			if (getUsed() >= 2e6) return;
			const own = [];
			for (const node of Array.from(li.childNodes)) {
				if (node instanceof Element && (node.tagName === "UL" || node.tagName === "OL")) continue;
				own.push(node.textContent ?? "");
			}
			const inlines = textInlines(own.join(" "));
			if (inlines) blocks.push({
				t: "li",
				depth,
				marker: ordered ? `${index}.` : "•",
				inlines
			});
			index += 1;
			for (const nested of Array.from(li.children)) {
				const nestedTag = nested.tagName.toLowerCase();
				if (nestedTag === "ul" || nestedTag === "ol") await walkList(nested, nestedTag === "ol", depth + 1);
			}
		}
	}
	function pushTable(table) {
		const rows = [];
		let header = false;
		table.querySelectorAll("tr").forEach((tr, rowIndex) => {
			const cells = [];
			let rowHeader = false;
			for (const cell of Array.from(tr.children)) {
				const cellTag = cell.tagName.toLowerCase();
				if (cellTag !== "td" && cellTag !== "th") continue;
				if (cellTag === "th") rowHeader = true;
				const inlines = textInlines(cell.textContent ?? "");
				cells.push(inlines ?? [{
					t: "text",
					v: ""
				}]);
			}
			if (rowIndex === 0 && rowHeader) header = true;
			if (cells.length > 0) rows.push(cells);
		});
		if (rows.length > 0) blocks.push({
			t: "table",
			rows,
			header
		});
	}
	async function pushImage(img) {
		const src = img.getAttribute("src") ?? "";
		const alt = norm$1(img.getAttribute("alt"));
		if (!src || /^https?:/i.test(src) || src.startsWith("//")) return;
		if (src.startsWith("data:image/")) {
			blocks.push({
				t: "img",
				src,
				alt
			});
			return;
		}
		const url = await imageUrl(joinPath(chapterBase, src));
		if (url) blocks.push({
			t: "img",
			src: url,
			alt
		});
	}
	if (doc.body) await walk(doc.body);
}
function norm(value) {
	return (value ?? "").replace(/\s+/g, " ").trim();
}
function parseFb2(bytes) {
	const text = decodeBytes(bytes);
	if (text.length > 8e6) return { error: "too_large" };
	const doc = new DOMParser().parseFromString(text, "application/xml");
	if (doc.querySelector("parsererror")) return { error: "corrupted" };
	const root = doc.documentElement;
	if (!root || root.localName.toLowerCase() !== "fictionbook") return { error: "corrupted" };
	const blocks = [];
	let used = 0;
	let truncated = false;
	const pushText = (kind, level, value) => {
		const clean = norm(value);
		if (!clean) return true;
		if (used >= 2e6) {
			truncated = true;
			return false;
		}
		const slice = clean.slice(0, TEXT_PREVIEW_CHARS - used);
		used += slice.length;
		if (slice.length < clean.length) truncated = true;
		if (kind === "h") blocks.push({
			t: "h",
			level,
			inlines: [{
				t: "text",
				v: slice
			}]
		});
		else blocks.push({
			t: "p",
			inlines: [{
				t: "text",
				v: slice
			}]
		});
		return used < TEXT_PREVIEW_CHARS;
	};
	const title = norm(textByLocal(root, "book-title"));
	if (title) pushText("h", 1, title);
	const bodies = childrenByLocal(root, "body");
	for (const body of bodies) {
		if (truncated) break;
		walkSection(body, 1);
	}
	function walkSection(el, depth) {
		if (truncated) return;
		for (const child of Array.from(el.children)) {
			if (truncated) return;
			const name = child.localName.toLowerCase();
			if (name === "title" || name === "subtitle") {
				const level = Math.min(6, name === "title" ? depth : depth + 1);
				if (!pushText("h", level, child.textContent ?? "")) return;
			} else if (name === "p" || name === "v") {
				if (!pushText("p", 0, child.textContent ?? "")) return;
			} else if (name === "section" || name === "body" || name === "poem" || name === "cite" || name === "stanza") walkSection(child, name === "section" ? Math.min(6, depth + 1) : depth);
			else if (child.children.length > 0) walkSection(child, depth);
		}
	}
	const produced = blocks.map((block) => block.t === "h" || block.t === "p" ? block.inlines[0] : null).reduce((sum, item) => sum + (item && item.t === "text" ? item.v.length : 0), 0);
	if (produced > text.length * 20 && produced > 5e5) return { error: "zip_bomb" };
	if (blocks.filter((block) => block.t === "p" || block.t === "h").length === 0) return { error: "corrupted" };
	return {
		blocks,
		truncated
	};
}
function textByLocal(root, name) {
	const all = root.getElementsByTagName("*");
	for (const el of all) if (el.localName.toLowerCase() === name) return el.textContent ?? "";
	return "";
}
function childrenByLocal(root, name) {
	return Array.from(root.children).filter((el) => el.localName.toLowerCase() === name);
}
function inlinePlain(inlines) {
	return inlines.map((item) => item.t === "link" ? `${item.v} (${item.href})` : item.v).join("");
}
function blockPlain(block) {
	switch (block.t) {
		case "h":
		case "p":
		case "quote":
		case "li": return inlinePlain(block.inlines);
		case "code": return block.code;
		case "table": return block.rows.map((row) => row.map((cell) => inlinePlain(cell)).join("	")).join("\n");
		case "img": return block.alt;
		case "hr": return "";
		default: return "";
	}
}
function parseInlines(input) {
	const out = [];
	let i = 0;
	let buf = "";
	const flush = () => {
		if (!buf) return;
		out.push({
			t: "text",
			v: buf
		});
		buf = "";
	};
	while (i < input.length) {
		if (input[i] === "`") {
			const end = input.indexOf("`", i + 1);
			if (end > i) {
				flush();
				out.push({
					t: "code",
					v: input.slice(i + 1, end)
				});
				i = end + 1;
				continue;
			}
		}
		if (input.startsWith("**", i)) {
			const end = input.indexOf("**", i + 2);
			if (end > i + 1) {
				flush();
				out.push({
					t: "bold",
					v: input.slice(i + 2, end)
				});
				i = end + 2;
				continue;
			}
		}
		if (input[i] === "_" && input[i + 1] !== "_") {
			const end = input.indexOf("_", i + 1);
			if (end > i + 1 && !input.slice(i + 1, end).includes(" ")) {
				flush();
				out.push({
					t: "em",
					v: input.slice(i + 1, end)
				});
				i = end + 1;
				continue;
			}
		}
		if (input[i] === "*" && input[i + 1] !== "*") {
			const end = input.indexOf("*", i + 1);
			if (end > i + 1) {
				flush();
				out.push({
					t: "em",
					v: input.slice(i + 1, end)
				});
				i = end + 1;
				continue;
			}
		}
		if (input[i] === "[") {
			const match = /^\[([^\]]+)\]\(([^)\s]+)\)/.exec(input.slice(i));
			if (match) {
				flush();
				out.push({
					t: "link",
					v: match[1] ?? "",
					href: match[2] ?? ""
				});
				i += match[0].length;
				continue;
			}
		}
		buf += input[i];
		i += 1;
	}
	flush();
	return out.length > 0 ? out : [{
		t: "text",
		v: input
	}];
}
function isHr(line) {
	return /^(-{3,}|\*{3,}|_{3,})\s*$/.test(line.trim());
}
function isBlockStart(line) {
	if (isHr(line)) return true;
	if (/^```/.test(line)) return true;
	if (/^(#{1,6})\s+/.test(line)) return true;
	if (/^>\s?/.test(line)) return true;
	if (/^\s*([-*+]|\d+\.)\s+/.test(line)) return true;
	if (line.includes("|")) return true;
	return false;
}
function splitRow(line) {
	let s = line.trim();
	if (s.startsWith("|")) s = s.slice(1);
	if (s.endsWith("|")) s = s.slice(0, -1);
	return s.split("|").map((cell) => cell.trim());
}
function isTableSep(line) {
	return /^\s*\|?\s*:?-{3,}/.test(line) && line.includes("-");
}
function parseMarkdown(src) {
	const lines = src.replace(/\r\n/g, "\n").split("\n");
	const blocks = [];
	let i = 0;
	while (i < lines.length) {
		const line = lines[i] ?? "";
		if (line.trim() === "") {
			i += 1;
			continue;
		}
		if (line.startsWith("```")) {
			const buf = [];
			i += 1;
			while (i < lines.length && !(lines[i] ?? "").startsWith("```")) {
				buf.push(lines[i] ?? "");
				i += 1;
			}
			if (i < lines.length) i += 1;
			blocks.push({
				t: "code",
				code: buf.join("\n")
			});
			continue;
		}
		if (isHr(line)) {
			blocks.push({ t: "hr" });
			i += 1;
			continue;
		}
		const heading = /^(#{1,6})\s+(.*)$/.exec(line);
		if (heading) {
			blocks.push({
				t: "h",
				level: heading[1]?.length ?? 1,
				inlines: parseInlines(heading[2] ?? "")
			});
			i += 1;
			continue;
		}
		if (line.startsWith(">")) {
			const buf = [];
			while (i < lines.length && (lines[i] ?? "").startsWith(">")) {
				buf.push((lines[i] ?? "").replace(/^>\s?/, ""));
				i += 1;
			}
			blocks.push({
				t: "quote",
				inlines: parseInlines(buf.join(" "))
			});
			continue;
		}
		if (/^\s*([-*+]|\d+\.)\s+/.test(line)) {
			while (i < lines.length && /^\s*([-*+]|\d+\.)\s+/.test(lines[i] ?? "")) {
				const match = /^(\s*)([-*+]|\d+\.)\s+(.*)$/.exec(lines[i] ?? "");
				if (!match) break;
				const depth = Math.floor((match[1] ?? "").length / 2);
				const token = match[2] ?? "-";
				const ordered = /\d/.test(token);
				blocks.push({
					t: "li",
					depth,
					marker: ordered ? token : "•",
					inlines: parseInlines(match[3] ?? "")
				});
				i += 1;
			}
			continue;
		}
		if (line.includes("|") && i + 1 < lines.length && isTableSep(lines[i + 1] ?? "")) {
			const header = splitRow(line);
			i += 2;
			const body = [];
			while (i < lines.length && (lines[i] ?? "").includes("|") && (lines[i] ?? "").trim() !== "") {
				body.push(splitRow(lines[i] ?? ""));
				i += 1;
			}
			blocks.push({
				t: "table",
				header: true,
				rows: [header.map((cell) => parseInlines(cell)), ...body.map((row) => row.map((cell) => parseInlines(cell)))]
			});
			continue;
		}
		const buf = [line];
		i += 1;
		while (i < lines.length && (lines[i] ?? "").trim() !== "" && !isBlockStart(lines[i] ?? "")) {
			buf.push(lines[i] ?? "");
			i += 1;
		}
		blocks.push({
			t: "p",
			inlines: parseInlines(buf.join(" "))
		});
	}
	return blocks;
}
function escapeRegExp(value) {
	return value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
}
function planSearch(chunks, query, cap = 200) {
	const needle = query.trim();
	const hits = [];
	let total = 0;
	if (!needle) return {
		hits: chunks.map(() => []),
		total: 0
	};
	const re = new RegExp(escapeRegExp(needle), "ig");
	for (const chunk of chunks) {
		const local = [];
		re.lastIndex = 0;
		let match;
		while (total < cap && (match = re.exec(chunk))) {
			const length = match[0].length;
			local.push({
				index: match.index,
				length
			});
			total += 1;
			if (length === 0) re.lastIndex += 1;
		}
		hits.push(local);
	}
	return {
		hits,
		total
	};
}
var SETTINGS_KEY = "porto-settings";
function defaultSettings() {
	return {
		theme: "system",
		locale: detectLocale(),
		localeChosen: false,
		fontScale: 1,
		lineHeight: 1.5,
		monoOverride: null,
		listenHidden: false,
		hintDismissed: false,
		reportPromptDismissed: false,
		seenSuccessfulOpen: false
	};
}
function clamp(n, min, max) {
	if (Number.isNaN(n)) return min;
	return Math.min(max, Math.max(min, n));
}
function sanitize(value, base) {
	if (!value || typeof value !== "object") return base;
	const v = value;
	const theme = v.theme === "light" || v.theme === "dark" || v.theme === "system" ? v.theme : base.theme;
	const localeChosen = v.localeChosen === true;
	const locale = localeChosen && (v.locale === "ru" || v.locale === "en") ? v.locale : base.locale;
	const monoOverride = v.monoOverride === true || v.monoOverride === false ? v.monoOverride : null;
	return {
		theme,
		locale,
		localeChosen,
		fontScale: clamp(typeof v.fontScale === "number" ? v.fontScale : base.fontScale, .8, 2),
		lineHeight: clamp(typeof v.lineHeight === "number" ? v.lineHeight : base.lineHeight, 1, 1.8),
		monoOverride,
		listenHidden: v.listenHidden === true,
		hintDismissed: v.hintDismissed === true,
		reportPromptDismissed: v.reportPromptDismissed === true,
		seenSuccessfulOpen: v.seenSuccessfulOpen === true
	};
}
function loadSettings() {
	const base = defaultSettings();
	if (typeof localStorage === "undefined") return base;
	try {
		const raw = localStorage.getItem(SETTINGS_KEY);
		if (!raw) return base;
		return sanitize(JSON.parse(raw), base);
	} catch {
		return base;
	}
}
function saveSettings(settings) {
	localStorage.setItem(SETTINGS_KEY, JSON.stringify(settings));
}
function applyTheme(theme) {
	const dark = theme === "dark" || theme === "system" && window.matchMedia("(prefers-color-scheme: dark)").matches;
	document.documentElement.classList.toggle("dark", dark);
}
function roundStep(value, step) {
	const rounded = Math.round(value / step) * step;
	return Math.round(rounded * 10) / 10;
}
function RichView({ blocks, query, plan, active, t }) {
	let cursor = 0;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "porto-prose",
		children: blocks.map((block, index) => {
			const start = cursor;
			const hits = plan.hits[index] ?? [];
			cursor += hits.length;
			return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(BlockView, {
				block,
				query,
				hits,
				start,
				active,
				t
			}, index);
		})
	});
}
function Inlines({ inlines }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(import_jsx_runtime.Fragment, { children: inlines.map((item, index) => {
		if (item.t === "bold") return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("strong", { children: item.v }, index);
		if (item.t === "em") return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("em", { children: item.v }, index);
		if (item.t === "code") return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("code", {
			className: "rounded-md bg-surface px-1 font-mono text-[0.9em]",
			children: item.v
		}, index);
		if (item.t === "link") return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [
			item.v,
			" ",
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
				className: "text-on-variant",
				children: [
					"(",
					item.href,
					")"
				]
			})
		] }, index);
		return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: item.v }, index);
	}) });
}
function RichText({ inlines, query, hits, start, active }) {
	if (!query.trim()) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Inlines, { inlines });
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Highlighted, {
		text: inlinePlain(inlines),
		hits,
		start,
		active
	});
}
function CodeBlock({ code, query, hits, start, active, t }) {
	const [done, setDone] = (0, import_react.useState)(false);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "relative my-3 rounded-2xl bg-surface",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
			type: "button",
			"aria-label": done ? t("copied") : t("copy_action"),
			className: "absolute top-1 right-1 grid size-12 place-items-center rounded-full",
			onClick: () => {
				navigator.clipboard.writeText(code).then(() => {
					setDone(true);
					window.setTimeout(() => setDone(false), 1200);
				}).catch(() => void 0);
			},
			children: done ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Check, {
				className: "size-5",
				"aria-hidden": true
			}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Copy, {
				className: "size-5",
				"aria-hidden": true
			})
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("pre", {
			className: "overflow-x-auto p-4 pr-14 font-mono text-[0.875em] leading-5",
			children: query.trim() ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Highlighted, {
				text: code,
				hits,
				start,
				active
			}) : code
		})]
	});
}
function BlockView({ block, query, hits, start, active, t }) {
	if (block.t === "h") {
		const level = Math.min(6, Math.max(1, block.level));
		const Tag = `h${level}`;
		return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Tag, {
			className: `${level === 1 ? "mt-6 text-[1.75em] leading-[1.28]" : level === 2 ? "mt-5 text-[1.375em] leading-[1.27]" : "mt-4 text-[1.125em] leading-[1.33]"} font-medium`,
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RichText, {
				inlines: block.inlines,
				query,
				hits,
				start,
				active
			})
		});
	}
	if (block.t === "p") return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
		className: "my-3",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RichText, {
			inlines: block.inlines,
			query,
			hits,
			start,
			active
		})
	});
	if (block.t === "quote") return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("blockquote", {
		className: "my-3 border-l-4 border-surface-highest py-1 pl-4",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RichText, {
			inlines: block.inlines,
			query,
			hits,
			start,
			active
		})
	});
	if (block.t === "li") return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "my-1 flex gap-3",
		style: { paddingLeft: `${block.depth * 24}px` },
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
			className: "w-8 shrink-0 text-on-variant",
			children: block.marker
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
			className: "min-w-0 flex-1",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RichText, {
				inlines: block.inlines,
				query,
				hits,
				start,
				active
			})
		})]
	});
	if (block.t === "code") return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(CodeBlock, {
		code: block.code,
		query,
		hits,
		start,
		active,
		t
	});
	if (block.t === "hr") return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "my-6 flex justify-center",
		role: "separator",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { className: "h-1 w-12 rounded-full bg-surface-highest" })
	});
	if (block.t === "img") return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("figure", {
		className: "my-4",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
			src: block.src,
			alt: block.alt,
			className: "max-w-full rounded-2xl"
		}), block.alt ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("figcaption", {
			className: "mt-2 text-[0.75em] leading-4 text-on-variant",
			children: query.trim() ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Highlighted, {
				text: block.alt,
				hits,
				start,
				active
			}) : block.alt
		}) : null]
	});
	if (query.trim()) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("pre", {
		className: "my-3 overflow-x-auto rounded-2xl bg-surface p-3 font-mono text-[0.875em] leading-5",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Highlighted, {
			text: blockPlain(block),
			hits,
			start,
			active
		})
	});
	const header = block.header;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "my-3 overflow-x-auto",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("table", {
			className: "w-full border-collapse text-left text-[0.875em]",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tbody", { children: block.rows.map((row, rowIndex) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tr", {
				className: rowIndex % 2 === 1 ? "bg-surface" : void 0,
				children: row.map((cell, cellIndex) => {
					return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(header && rowIndex === 0 ? "th" : "td", {
						className: "border-b border-surface-high px-3 py-3 align-top font-normal",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
							className: header && rowIndex === 0 ? "font-medium" : void 0,
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Inlines, { inlines: cell })
						})
					}, cellIndex);
				})
			}, rowIndex)) })
		})
	});
}
function ViewerScreen({ t, doc, settings, onSettings, onBack, onTogglePin, onProgress, onListen }) {
	const [model, setModel] = (0, import_react.useState)({ phase: "loading" });
	const [sheet, setSheet] = (0, import_react.useState)(null);
	const [menu, setMenu] = (0, import_react.useState)(false);
	const [chrome, setChrome] = (0, import_react.useState)(true);
	const [pill, setPill] = (0, import_react.useState)(null);
	const [find, setFind] = (0, import_react.useState)("");
	const [active, setActive] = (0, import_react.useState)(0);
	const scrollerRef = (0, import_react.useRef)(null);
	const menuRef = (0, import_react.useRef)(null);
	const initialPosition = (0, import_react.useRef)(doc.position);
	const latest = (0, import_react.useRef)({
		position: doc.position,
		progress: doc.progress
	});
	const restored = (0, import_react.useRef)(false);
	const lastY = (0, import_react.useRef)(0);
	const chromeRef = (0, import_react.useRef)(true);
	const sheetRef = (0, import_react.useRef)(null);
	const saveTimer = (0, import_react.useRef)(0);
	const pillTimer = (0, import_react.useRef)(0);
	const pillHide = (0, import_react.useRef)(0);
	const onProgressRef = (0, import_react.useRef)(onProgress);
	onProgressRef.current = onProgress;
	sheetRef.current = sheet;
	(0, import_react.useEffect)(() => {
		let cancel = false;
		const imageUrls = [];
		let pdfUrl = null;
		setModel({ phase: "loading" });
		(async () => {
			try {
				if (doc.format === "unsupported") {
					if (!cancel) setModel({
						phase: "error",
						reason: "unsupported"
					});
					return;
				}
				if (doc.format === "pdf") {
					pdfUrl = URL.createObjectURL(new Blob([doc.bytes], { type: "application/pdf" }));
					if (cancel) {
						URL.revokeObjectURL(pdfUrl);
						return;
					}
					setModel({
						phase: "pdf",
						url: pdfUrl
					});
					return;
				}
				if (doc.format === "epub") {
					const parsed = await parseEpub(doc.bytes);
					if ("error" in parsed) {
						if (!cancel) setModel({
							phase: "error",
							reason: parsed.error === "zip_bomb" ? "zip_bomb" : "corrupted"
						});
						return;
					}
					if (cancel) {
						parsed.urls.forEach((url) => URL.revokeObjectURL(url));
						return;
					}
					imageUrls.push(...parsed.urls);
					setModel({
						phase: "rich",
						blocks: parsed.blocks,
						truncated: parsed.truncated
					});
					return;
				}
				if (doc.format === "fb2") {
					const parsed = parseFb2(doc.bytes);
					if (cancel) return;
					if ("error" in parsed) {
						const reason = parsed.error === "zip_bomb" ? "zip_bomb" : parsed.error === "too_large" ? "too_large" : "corrupted";
						setModel({
							phase: "error",
							reason
						});
						return;
					}
					setModel({
						phase: "rich",
						blocks: parsed.blocks,
						truncated: parsed.truncated
					});
					return;
				}
				const clipped = clipText(decodeBytes(doc.bytes));
				if (cancel) return;
				if (doc.format === "md") {
					setModel({
						phase: "rich",
						blocks: parseMarkdown(clipped.text),
						truncated: clipped.truncated
					});
					return;
				}
				setModel({
					phase: "text",
					text: clipped.text,
					truncated: clipped.truncated
				});
			} catch {
				if (!cancel) setModel({
					phase: "error",
					reason: "generic"
				});
			}
		})();
		return () => {
			cancel = true;
			if (pdfUrl) URL.revokeObjectURL(pdfUrl);
			imageUrls.forEach((url) => URL.revokeObjectURL(url));
		};
	}, [
		doc.id,
		doc.format,
		doc.bytes
	]);
	(0, import_react.useEffect)(() => {
		return () => {
			window.clearTimeout(saveTimer.current);
			window.clearTimeout(pillTimer.current);
			window.clearTimeout(pillHide.current);
			onProgressRef.current(latest.current.position, latest.current.progress);
		};
	}, [doc.id]);
	(0, import_react.useLayoutEffect)(() => {
		const el = scrollerRef.current;
		if (!el || model.phase === "loading" || model.phase === "error" || model.phase === "pdf") {
			restored.current = true;
			return;
		}
		restored.current = false;
		let frame = 0;
		frame = requestAnimationFrame(() => {
			frame = requestAnimationFrame(() => {
				const max = el.scrollHeight - el.clientHeight;
				restored.current = false;
				if (max > 0) el.scrollTop = initialPosition.current * max;
				lastY.current = el.scrollTop;
				restored.current = true;
			});
		});
		return () => cancelAnimationFrame(frame);
	}, [doc.id, model.phase]);
	(0, import_react.useEffect)(() => {
		if (!menu) return;
		const onDown = (event) => {
			const target = event.target;
			if (!(target instanceof Node) || menuRef.current?.contains(target)) return;
			event.preventDefault();
			event.stopPropagation();
			setMenu(false);
		};
		const onKey = (event) => {
			if (event.key === "Escape") setMenu(false);
		};
		window.addEventListener("pointerdown", onDown, true);
		window.addEventListener("keydown", onKey);
		return () => {
			window.removeEventListener("pointerdown", onDown, true);
			window.removeEventListener("keydown", onKey);
		};
	}, [menu]);
	const chunks = (0, import_react.useMemo)(() => {
		if (model.phase === "text") return [model.text];
		if (model.phase === "rich") return model.blocks.map(blockPlain);
		return [];
	}, [model]);
	const plan = (0, import_react.useMemo)(() => planSearch(chunks, find), [chunks, find]);
	const mono = prefersMono(doc.format, settings.monoOverride);
	const showSearch = model.phase === "text" || model.phase === "rich";
	const showListen = isListenFormat(doc.format) && !settings.listenHidden && model.phase !== "error" && model.phase !== "loading";
	const truncated = model.phase === "text" || model.phase === "rich" ? model.truncated : false;
	(0, import_react.useEffect)(() => {
		if (!find.trim() || plan.total === 0) return;
		const root = scrollerRef.current;
		const mark = root?.querySelector(`[data-match="${active}"]`);
		if (!root || !(mark instanceof HTMLElement)) return;
		const reduce = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
		const delta = mark.getBoundingClientRect().top - root.getBoundingClientRect().top;
		root.scrollTo({
			top: Math.max(0, root.scrollTop + delta - 88),
			behavior: reduce ? "auto" : "smooth"
		});
	}, [
		active,
		find,
		plan.total
	]);
	function showChrome(next) {
		if (chromeRef.current === next) return;
		chromeRef.current = next;
		setChrome(next);
	}
	function onScroll(event) {
		const el = event.currentTarget;
		const y = el.scrollTop;
		const max = Math.max(0, el.scrollHeight - el.clientHeight);
		const progress = max === 0 ? 0 : Math.min(1, y / max);
		latest.current = {
			position: progress,
			progress
		};
		if (!restored.current) {
			lastY.current = y;
			return;
		}
		if (!sheetRef.current) {
			if (y < 12) showChrome(true);
			else if (y > lastY.current + 12) showChrome(false);
			else if (y < lastY.current - 12) showChrome(true);
		}
		lastY.current = y;
		window.clearTimeout(saveTimer.current);
		saveTimer.current = window.setTimeout(() => {
			onProgressRef.current(latest.current.position, latest.current.progress);
		}, 400);
		window.clearTimeout(pillTimer.current);
		pillTimer.current = window.setTimeout(() => {
			setPill(Math.round(latest.current.progress * 100));
			window.clearTimeout(pillHide.current);
			pillHide.current = window.setTimeout(() => setPill(null), 1500);
		}, 180);
	}
	function stepMatch(dir) {
		if (plan.total === 0) return;
		setActive((current) => Math.min(plan.total - 1, Math.max(0, current + dir)));
	}
	if (model.phase === "error") return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ErrorPane, {
		title: t(errorMessageKey(model.reason)),
		line: model.reason === "unsupported" ? t("home_empty_formats") : void 0,
		actionLabel: t("viewer_back"),
		onAction: onBack
	});
	const contentStyle = {
		fontSize: `${16 * settings.fontScale}px`,
		lineHeight: String(settings.lineHeight)
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "flex h-dvh flex-col overflow-hidden bg-bg text-on",
		"data-screen": "viewer",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("header", {
				className: cx("porto-chrome z-20 flex shrink-0 items-center gap-1 overflow-hidden bg-bg px-2", chrome ? "h-16" : "h-0"),
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						type: "button",
						"aria-label": t("viewer_back"),
						className: "grid size-12 shrink-0 place-items-center rounded-full",
						onClick: onBack,
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowLeft, {
							className: "size-6",
							"aria-hidden": true
						})
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "min-w-0 flex-1 truncate text-base font-medium",
						children: doc.name
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						ref: menuRef,
						className: "relative",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							"aria-label": t("viewer_overflow"),
							"aria-haspopup": "menu",
							"aria-expanded": menu,
							className: "grid size-12 place-items-center rounded-full",
							onClick: () => setMenu((open) => !open),
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(EllipsisVertical, {
								className: "size-5",
								"aria-hidden": true
							})
						}), menu ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							role: "menu",
							className: "absolute top-12 right-0 w-48 rounded-2xl bg-surface-high p-1",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								role: "menuitem",
								className: "flex h-12 w-full items-center rounded-xl px-3 text-left",
								onClick: () => {
									setMenu(false);
									onTogglePin();
								},
								children: doc.pinned ? t("card_unpin") : t("card_pin")
							})
						}) : null]
					})
				]
			}),
			model.phase === "loading" ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex h-dvh flex-col items-center justify-center gap-4",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(GradientSpinner, { label: t("opening") }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", { children: t("opening") })]
			}) : null,
			model.phase === "pdf" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "flex h-dvh flex-col pt-16 pb-24",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("object", {
					data: model.url,
					type: "application/pdf",
					className: "min-h-0 w-full flex-1",
					"aria-label": doc.name,
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "p-6 text-center text-on-variant",
						children: t("err_generic")
					})
				})
			}) : null,
			model.phase === "text" || model.phase === "rich" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				ref: scrollerRef,
				onScroll,
				className: "min-h-0 flex-1 overflow-x-hidden overflow-y-auto",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("article", {
					className: cx("mx-auto w-full max-w-[680px] px-4 py-6", mono && "font-mono porto-plain"),
					style: contentStyle,
					children: [model.phase === "text" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Highlighted, {
						text: model.text,
						hits: plan.hits[0] ?? [],
						start: 0,
						active
					}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RichView, {
						blocks: model.blocks,
						query: find,
						plan,
						active,
						t
					}), truncated ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mt-8 text-[0.875em] text-on-variant",
						children: t("preview_truncated")
					}) : null]
				})
			}) : null,
			pill !== null && model.phase !== "loading" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: cx("pointer-events-none fixed right-4 z-20 rounded-2xl bg-surface-high px-3 py-1 text-sm", chrome ? "bottom-24" : "bottom-4"),
				role: "status",
				children: t("progress_percent", { n: pill })
			}) : null,
			model.phase !== "loading" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: cx("porto-chrome flex shrink-0 justify-center overflow-hidden bg-bg px-4", chrome ? "py-2 pb-[max(12px,env(safe-area-inset-bottom))]" : "h-0 py-0"),
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex h-16 items-center gap-1 rounded-full bg-surface-high px-2",
					children: [
						showSearch ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ToolButton, {
							label: t("viewer_search"),
							pressed: sheet === "search",
							onClick: () => setSheet((current) => current === "search" ? null : "search"),
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Search, {
								className: "size-6",
								"aria-hidden": true
							})
						}) : null,
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)(ToolButton, {
							label: t("viewer_appearance"),
							pressed: sheet === "appearance",
							onClick: () => setSheet((current) => current === "appearance" ? null : "appearance"),
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ALargeSmall, {
								className: "size-6",
								"aria-hidden": true
							})
						}),
						showListen ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ToolButton, {
							label: t("viewer_listen"),
							pressed: sheet === "listen",
							onClick: () => {
								setSheet("listen");
								onListen();
							},
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Volume2, {
								className: "size-6",
								"aria-hidden": true
							})
						}) : null
					]
				})
			}) : null,
			sheet === "search" ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Sheet, {
				title: t("viewer_search"),
				closeLabel: t("close"),
				onClose: () => setSheet(null),
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
					className: "block",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "sr-only",
						children: t("viewer_search")
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
						autoFocus: true,
						value: find,
						"aria-label": t("viewer_search"),
						placeholder: t("viewer_search"),
						className: "h-14 w-full rounded-full bg-surface-high px-4 outline-none",
						onChange: (event) => {
							setFind(event.target.value);
							setActive(0);
						},
						onKeyDown: (event) => {
							if (event.key === "Enter") {
								event.preventDefault();
								stepMatch(event.shiftKey ? -1 : 1);
							}
						}
					})]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "mt-3 flex items-center justify-between gap-2",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-sm text-on-variant",
						children: find.trim() ? plan.total === 0 ? t("search_none") : t("search_count", {
							n: active + 1,
							total: plan.total
						}) : ""
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							"aria-label": t("search_prev"),
							className: "grid size-12 place-items-center rounded-full disabled:opacity-40",
							disabled: plan.total === 0 || active <= 0,
							onClick: () => stepMatch(-1),
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronLeft, {
								className: "size-6",
								"aria-hidden": true
							})
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							"aria-label": t("search_next"),
							className: "grid size-12 place-items-center rounded-full disabled:opacity-40",
							disabled: plan.total === 0 || active >= plan.total - 1,
							onClick: () => stepMatch(1),
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronRight, {
								className: "size-6",
								"aria-hidden": true
							})
						})]
					})]
				})]
			}) : null,
			sheet === "appearance" ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Sheet, {
				title: t("viewer_appearance"),
				closeLabel: t("close"),
				onClose: () => setSheet(null),
				tall: true,
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mb-3 text-sm text-on-variant",
						children: t("settings_theme")
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Segmented, {
						label: t("settings_theme"),
						value: settings.theme,
						onChange: (theme) => onSettings({ theme }),
						options: [
							{
								id: "system",
								label: t("theme_system")
							},
							{
								id: "light",
								label: t("theme_light")
							},
							{
								id: "dark",
								label: t("theme_dark")
							}
						]
					}),
					doc.format !== "pdf" ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
							className: "mt-5 block",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
								className: "mb-1 flex justify-between text-sm",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: t("appearance_text_size") }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: settings.fontScale.toFixed(1) })]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "range",
								min: .8,
								max: 2,
								step: .1,
								value: settings.fontScale,
								"aria-label": t("appearance_text_size"),
								className: "h-12 w-full",
								onChange: (event) => onSettings({ fontScale: roundStep(Number(event.target.value), .1) })
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
							className: "mt-2 block",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
								className: "mb-1 flex justify-between text-sm",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: t("appearance_line_height") }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: settings.lineHeight.toFixed(1) })]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "range",
								min: 1,
								max: 1.8,
								step: .1,
								value: settings.lineHeight,
								"aria-label": t("appearance_line_height"),
								className: "h-12 w-full",
								onChange: (event) => onSettings({ lineHeight: roundStep(Number(event.target.value), .1) })
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: cx("mt-3 rounded-2xl bg-surface-high px-4 py-3", mono && "font-mono"),
							style: {
								fontSize: `${16 * settings.fontScale}px`,
								lineHeight: String(settings.lineHeight)
							},
							children: t("appearance_preview")
						})
					] }) : null,
					isPlainText(doc.format) ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "mt-5",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "mb-2 text-sm text-on-variant",
							children: t("appearance_font")
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Segmented, {
							label: t("appearance_font"),
							value: mono ? "mono" : "inter",
							onChange: (value) => onSettings({ monoOverride: value === "mono" }),
							options: [{
								id: "inter",
								label: t("appearance_inter")
							}, {
								id: "mono",
								label: t("appearance_mono")
							}]
						})]
					}) : null,
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						type: "button",
						className: "mt-4 h-12 px-1 font-medium text-primary",
						onClick: () => onSettings({
							fontScale: 1,
							lineHeight: 1.5,
							monoOverride: null
						}),
						children: t("appearance_reset")
					})
				]
			}) : null,
			sheet === "listen" ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Sheet, {
				title: t("listen_title"),
				closeLabel: t("close"),
				onClose: () => setSheet(null),
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
						className: "text-[22px] leading-7 font-medium",
						children: t("listen_title")
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mt-2 text-sm leading-6 text-on-variant",
						children: t("listen_body")
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "mt-4 flex flex-wrap gap-2",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							className: "h-12 rounded-full bg-surface-high px-4 font-medium",
							onClick: () => setSheet(null),
							children: t("listen_ok")
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							className: "h-12 px-3 text-on-variant",
							onClick: () => {
								onSettings({ listenHidden: true });
								setSheet(null);
							},
							children: t("listen_never")
						})]
					})
				]
			}) : null
		]
	});
}
function ToolButton({ label, pressed, onClick, children }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
		type: "button",
		"aria-label": label,
		"aria-pressed": pressed,
		className: cx("grid size-12 place-items-center rounded-full", pressed && "bg-surface-highest"),
		onClick,
		children
	});
}
var DB_NAME = "porto";
var DB_VERSION = 1;
var dbPromise = null;
function openDb() {
	if (typeof indexedDB === "undefined") return Promise.reject(/* @__PURE__ */ new Error("no-idb"));
	if (dbPromise) return dbPromise;
	dbPromise = new Promise((resolve, reject) => {
		const request = indexedDB.open(DB_NAME, DB_VERSION);
		request.onupgradeneeded = () => {
			const db = request.result;
			if (!db.objectStoreNames.contains("documents")) db.createObjectStore("documents", { keyPath: "id" });
			if (!db.objectStoreNames.contains("meta")) db.createObjectStore("meta");
		};
		request.onsuccess = () => resolve(request.result);
		request.onerror = () => {
			dbPromise = null;
			reject(request.error ?? /* @__PURE__ */ new Error("idb-open"));
		};
	});
	return dbPromise;
}
function requestToPromise(request) {
	return new Promise((resolve, reject) => {
		request.onsuccess = () => resolve(request.result);
		request.onerror = () => reject(request.error ?? /* @__PURE__ */ new Error("idb"));
	});
}
function txDone(tx) {
	return new Promise((resolve, reject) => {
		tx.oncomplete = () => resolve();
		tx.onabort = () => reject(tx.error ?? /* @__PURE__ */ new Error("aborted"));
		tx.onerror = () => reject(tx.error ?? /* @__PURE__ */ new Error("idb"));
	});
}
async function sha256Hex(data) {
	const digest = await crypto.subtle.digest("SHA-256", data);
	const bytes = new Uint8Array(digest);
	let hex = "";
	for (const b of bytes) hex += b.toString(16).padStart(2, "0");
	return hex;
}
async function fingerprintOf(bytes) {
	if (bytes.byteLength <= 4194304) return sha256Hex(bytes);
	const hex = await sha256Hex(bytes.slice(0, Math.min(8192, bytes.byteLength)));
	return `q:${bytes.byteLength}:${hex}`;
}
function asArrayBuffer(value) {
	if (value instanceof ArrayBuffer) return value;
	if (ArrayBuffer.isView(value)) {
		const copy = new Uint8Array(value.byteLength);
		copy.set(new Uint8Array(value.buffer, value.byteOffset, value.byteLength));
		return copy.buffer;
	}
	return null;
}
function isFormat(value) {
	return typeof value === "string" && FORMAT_IDS.some((id) => id === value);
}
function readRecord(value) {
	if (!value || typeof value !== "object") return null;
	const v = value;
	const bytes = asArrayBuffer(v.bytes);
	if (!bytes || typeof v.id !== "string" || typeof v.name !== "string") return null;
	const format = isFormat(v.format) ? v.format : "unsupported";
	return {
		id: v.id,
		name: v.name,
		mime: typeof v.mime === "string" ? v.mime : "",
		size: typeof v.size === "number" ? v.size : bytes.byteLength,
		format,
		addedAt: typeof v.addedAt === "number" ? v.addedAt : Date.now(),
		lastOpenedAt: typeof v.lastOpenedAt === "number" ? v.lastOpenedAt : Date.now(),
		progress: typeof v.progress === "number" ? clamp01(v.progress) : 0,
		position: typeof v.position === "number" ? v.position : 0,
		pinned: v.pinned === true,
		autoPinned: v.autoPinned === true,
		bytes,
		ttlExpiresAt: typeof v.ttlExpiresAt === "number" ? v.ttlExpiresAt : Date.now() + TTL_MS
	};
}
function clamp01(n) {
	if (Number.isNaN(n)) return 0;
	return Math.min(1, Math.max(0, n));
}
function toListItem(doc) {
	return {
		id: doc.id,
		name: doc.name,
		mime: doc.mime,
		size: doc.size,
		format: doc.format,
		addedAt: doc.addedAt,
		lastOpenedAt: doc.lastOpenedAt,
		progress: doc.progress,
		position: doc.position,
		pinned: doc.pinned,
		autoPinned: doc.autoPinned,
		ttlExpiresAt: doc.ttlExpiresAt
	};
}
async function readAll(db) {
	const tx = db.transaction("documents", "readonly");
	const rows = await requestToPromise(tx.objectStore("documents").getAll());
	await txDone(tx);
	if (!Array.isArray(rows)) return [];
	const docs = [];
	for (const row of rows) {
		const doc = readRecord(row);
		if (doc) docs.push(doc);
	}
	return docs;
}
async function putRaw(db, doc) {
	const tx = db.transaction("documents", "readwrite");
	tx.objectStore("documents").put(doc);
	await txDone(tx);
}
async function deleteIds(db, ids) {
	if (ids.length === 0) return;
	const tx = db.transaction("documents", "readwrite");
	const store = tx.objectStore("documents");
	for (const id of ids) store.delete(id);
	await txDone(tx);
}
function isQuota(error) {
	return error instanceof DOMException && (error.name === "QuotaExceededError" || error.code === 22);
}
function normalizeMetrics(value) {
	if (!value || typeof value !== "object") return null;
	const v = value;
	const opens = emptyOpens();
	if (v.opens && typeof v.opens === "object") {
		const bag = v.opens;
		for (const id of FORMAT_IDS) {
			const n = bag[id];
			if (typeof n === "number" && Number.isFinite(n)) opens[id] = n;
		}
	}
	return {
		installDay: typeof v.installDay === "string" ? v.installDay : dayStamp(),
		opens,
		listenTaps: typeof v.listenTaps === "number" && Number.isFinite(v.listenTaps) ? v.listenTaps : 0
	};
}
async function readMetrics(db) {
	const tx = db.transaction("meta", "readonly");
	const raw = await requestToPromise(tx.objectStore("meta").get("metrics"));
	await txDone(tx);
	return normalizeMetrics(raw) ?? {
		installDay: dayStamp(),
		opens: emptyOpens(),
		listenTaps: 0
	};
}
async function writeMetrics(db, metrics) {
	const tx = db.transaction("meta", "readwrite");
	tx.objectStore("meta").put(metrics, "metrics");
	await txDone(tx);
}
async function getMetrics() {
	const db = await openDb();
	const existing = await readMetrics(db);
	const tx = db.transaction("meta", "readonly");
	const raw = await requestToPromise(tx.objectStore("meta").get("metrics"));
	await txDone(tx);
	if (raw) return existing;
	await writeMetrics(db, existing);
	return existing;
}
async function bumpOpen(format) {
	const db = await openDb();
	const metrics = await readMetrics(db);
	metrics.opens[format] = (metrics.opens[format] ?? 0) + 1;
	await writeMetrics(db, metrics);
	return metrics;
}
async function bumpListen() {
	const db = await openDb();
	const metrics = await readMetrics(db);
	metrics.listenTaps += 1;
	await writeMetrics(db, metrics);
	return metrics;
}
async function sweep(db, docs) {
	const now = Date.now();
	const expired = docs.filter((doc) => doc.ttlExpiresAt < now && !doc.pinned && !doc.autoPinned);
	if (expired.length > 0) await deleteIds(db, expired.map((doc) => doc.id));
	const gone = new Set(expired.map((doc) => doc.id));
	return docs.filter((doc) => !gone.has(doc.id));
}
async function listDocuments() {
	const db = await openDb();
	return (await sweep(db, await readAll(db))).map(toListItem).sort((a, b) => b.lastOpenedAt - a.lastOpenedAt);
}
async function getDocument(id) {
	const tx = (await openDb()).transaction("documents", "readonly");
	const raw = await requestToPromise(tx.objectStore("documents").get(id));
	await txDone(tx);
	return readRecord(raw);
}
async function deleteDocument(id) {
	await deleteIds(await openDb(), [id]);
}
async function clearUnpinned() {
	const db = await openDb();
	await deleteIds(db, (await readAll(db)).filter((doc) => !doc.pinned && !doc.autoPinned).map((doc) => doc.id));
}
async function setPinned(id, pinned) {
	const db = await openDb();
	const doc = await getDocument(id);
	if (!doc) return null;
	const next = {
		...doc,
		pinned
	};
	await putRaw(db, next);
	return next;
}
async function touchOpen(id) {
	const db = await openDb();
	const doc = await getDocument(id);
	if (!doc) return null;
	const now = Date.now();
	const next = {
		...doc,
		lastOpenedAt: now,
		ttlExpiresAt: now + TTL_MS
	};
	await putRaw(db, next);
	return next;
}
async function saveProgress(id, position, progress) {
	const db = await openDb();
	const doc = await getDocument(id);
	if (!doc) return null;
	const p = clamp01(progress);
	let autoPinned = doc.autoPinned;
	if (p >= .98) autoPinned = false;
	else if (p >= .02) autoPinned = true;
	const next = {
		...doc,
		position: clamp01(position),
		progress: p,
		autoPinned
	};
	await putRaw(db, next);
	return next;
}
async function ingestBytes(name, mime, bytes) {
	if (bytes.byteLength > 83886080) return {
		ok: false,
		reason: "too_large"
	};
	try {
		const db = await openDb();
		const id = await fingerprintOf(bytes);
		const format = detectFormat(name, bytes);
		const now = Date.now();
		const tx = db.transaction("documents", "readonly");
		const existingRaw = await requestToPromise(tx.objectStore("documents").get(id));
		await txDone(tx);
		const existing = readRecord(existingRaw);
		if (existing) {
			const next = {
				...existing,
				name: name || existing.name,
				mime: mimeFor(format, mime || existing.mime),
				size: bytes.byteLength,
				format,
				bytes,
				lastOpenedAt: now,
				ttlExpiresAt: now + TTL_MS
			};
			await putRaw(db, next);
			return {
				ok: true,
				doc: next,
				reused: true
			};
		}
		const doc = {
			id,
			name: name || "untitled",
			mime: mimeFor(format, mime),
			size: bytes.byteLength,
			format,
			addedAt: now,
			lastOpenedAt: now,
			progress: 0,
			position: 0,
			pinned: false,
			autoPinned: false,
			bytes,
			ttlExpiresAt: now + TTL_MS
		};
		await putRaw(db, doc);
		return {
			ok: true,
			doc,
			reused: false
		};
	} catch (error) {
		if (isQuota(error)) return {
			ok: false,
			reason: "storage"
		};
		return {
			ok: false,
			reason: "generic"
		};
	}
}
async function ingestFile(file) {
	if (file.size > 83886080) return {
		ok: false,
		reason: "too_large"
	};
	try {
		const bytes = await file.arrayBuffer();
		return ingestBytes(file.name, file.type, bytes);
	} catch (error) {
		if (isQuota(error)) return {
			ok: false,
			reason: "storage"
		};
		return {
			ok: false,
			reason: "generic"
		};
	}
}
var SAMPLE_NAME = "night-train.md";
var SAMPLE_MARKDOWN = [
	"# The night train file",
	"",
	"The 23:40 to the coast was late. The platform had thinned to people who watched their shoes, and the river under the lamps was only a darker band. Mira took the window seat in the second carriage because the aisle smelled of wet wool and she wanted the glass. The heater ticked. A paper timetable was taped to the wall, and someone had circled two stations in pencil.",
	"",
	"Her phone lit once. Her brother had sent a file and nothing else. The name was `platform-notes.txt`. She almost left it closed. Trains made her want a paper book, not another small bright page. Then the train jerked, the lights dipped to amber, and she opened the file because her hands needed a job.",
	"",
	"It was not a letter. He had typed a short story on a **night shift**, about a station librarian who left a parcel on a bench and did not come back for it. The first lines were clumsy and honest. A woman in a wool coat counted the carriages from the far end. A boy held a paper cup with both hands. Nobody raised a voice. Mira liked that. Most files that arrived in her life asked her for something: a signature, a photo of a receipt, a form she never sent back. This one only asked her to stay.",
	"",
	"She read past the freight yards. When the carriage went dark between towns, the screen was the only lamp, and she lowered it so it would not sit on the face of the man asleep across the aisle. His breathing was steady. Somewhere a wheel found a flat spot and ticked, like a polite clock.",
	"",
	"She lost the paragraph where the librarian ties the parcel with bakery string. She had to go back. The sentence was still there, patient, the way a folded corner is patient. That small return felt like a kindness the train itself could not offer. Outside, towns arrived as a few windows and left as nothing.",
	"",
	"Near the middle of the file there was a list, as if the librarian had emptied her pockets onto the page:",
	"",
	"- a brass key",
	"- a stub from the morning train",
	"- a pencil with no eraser",
	"- a note that said only: for the one who waits",
	"",
	"Mira read the list twice. She thought of her own pockets: a ticket, a mint, a battery that was already tired.",
	"",
	"There was a line she read as a thought the librarian never said aloud: the parcel was *heavier than paper and lighter than a decision*. Mira smiled at the dark glass. Her brother did not usually trust sentences like that. He must have been awake too long.",
	"",
	"A little table sat in the story where a timetable should be.",
	"",
	"| Station | Time |",
	"| --- | --- |",
	"| Reed Halt | 00:12 |",
	"| Glass Ferry | 01:05 |",
	"| Low Orchard | 02:40 |",
	"| Coast End | 04:15 |",
	"",
	"Four rows, stations she had never visited, times that did not match the real line. She did not need them to match. The table made the fiction feel carried, not invented in a rush. She traced a row with her thumb and missed the glass by a centimeter.",
	"",
	"The quote she kept was short.",
	"",
	"> If you are a book, stay a book until morning.",
	"",
	"The librarian tells that to the empty bench. Mira did not know what to do with a sentence like that, so she did the simplest thing and read on.",
	"",
	"Dawn came as a grey edge, not a revelation. The file ended in the middle of a sentence about wet tickets. Under it her brother had written only:",
	"",
	"```",
	"finish it if you want",
	"```",
	"",
	"She did not answer. She watched the fields turn from black to iron and kept her place on the last line, as if the train might otherwise forget where she had stopped.",
	"",
	"She thought of all the messages that vanish: voice notes, blurred photos, a scan of a page she meant to read later and never did. This file had weight, like a book passed across a table without a speech. When the first coast station lights appeared she let the screen dim and listened to the wheels. The story could wait until the next tunnel. She already knew the same line would be waiting, as patient as a folded page.",
	"",
	"---",
	"",
	"# Файл в ночном поезде",
	"",
	"Ночной поезд опоздал. На платформе остались только те, кто смотрел в пол, а река под фонарями была тёмной полосой. Мира села у окна во втором вагоне: в проходе пахло мокрой шерстью, и ей хотелось стекла. Обогреватель тихо щёлкал. На стене висело расписание, и кто-то обвёл два названия карандашом.",
	"",
	"Телефон вспыхнул один раз. Брат прислал файл и ни слова сверху. Имя было простым: `platform-notes.txt`. Она чуть не оставила его закрытым. В поезде хотелось бумажной книги, а не ещё одной светящейся страницы. Потом вагон дёрнуло, свет стал янтарным, и она открыла файл, потому что рукам нужна была работа.",
	"",
	"Это было не письмо. Брат набрал короткий рассказ в **ночную смену**: о библиотекарше с вокзала, которая оставила свёрток на скамейке и не вернулась. Первые строки были неловкими и честными. Женщина в шерстяном пальто считала вагоны с дальнего конца. Мальчик держал бумажный стакан двумя руками. Никто не повышал голос. Мире это понравилось. Почти все файлы в её жизни чего-то требовали. Этот просил только остаться.",
	"",
	"Она читала, пока за окном шли грузовые пути. Между городами вагон темнел, и экран был единственной лампой. Мира опустила его, чтобы свет не лежал на лице мужчины, спавшего через проход. Где-то колесо находило выбоинку и стучало, как вежливые часы.",
	"",
	"Она потеряла абзац, где библиотекарша завязывает свёрток булочной бечёвкой. Пришлось вернуться. Предложение было на месте, терпеливое, как загнутый уголок. Этот маленький возврат был добрее, чем умеет быть поезд.",
	"",
	"Ближе к середине в файле оказался список, будто библиотекарша вывернула карманы на страницу:",
	"",
	"- латунный ключ",
	"- талон утреннего поезда",
	"- карандаш без ластика",
	"- записка: тому, кто ждёт",
	"",
	"Мира прочла список дважды и подумала о своих карманах: билет, мятная конфета, батарея, которая уже устала.",
	"",
	"Одна строка звучала так, словно её не произнесли вслух: свёрток *тяжелее бумаги и легче решения*. Мира улыбнулась тёмному стеклу. Брат редко доверял таким фразам. Значит, он тоже не спал слишком долго.",
	"",
	"> Если ты книга, оставайся книгой до утра.",
	"",
	"Так библиотекарша говорит пустой скамейке. Мира не знала, что делать с такой фразой, и поэтому читала дальше.",
	"",
	"Рассвет пришёл серым краем, а не открытием. Файл оборвался на середине предложения о мокрых билетах. Внизу брат написал только: закончи, если захочешь. Она не ответила. Она смотрела, как поля из чёрных становятся железными, и держала место на последней строке, будто иначе поезд забудет, где она остановилась.",
	"",
	"Она подумала обо всех сообщениях, которые исчезают. У этого файла был вес, как у книги, которую передают через стол без речи. Когда зажглись огни первой приморской станции, она дала экрану погаснуть и слушала колёса. История могла подождать следующего тоннеля. Та же строка будет ждать, терпеливая, как загнутая страница."
].join("\n");
function PortoApp() {
	const [settings, setSettings] = (0, import_react.useState)(null);
	const [docs, setDocs] = (0, import_react.useState)(null);
	const [metrics, setMetrics] = (0, import_react.useState)(null);
	const [busy, setBusy] = (0, import_react.useState)(false);
	const [bootError, setBootError] = (0, import_react.useState)(false);
	const [screen, setScreen] = (0, import_react.useState)({ name: "home" });
	const [active, setActive] = (0, import_react.useState)(null);
	const [helpFrom, setHelpFrom] = (0, import_react.useState)("settings");
	const settingsRef = (0, import_react.useRef)(null);
	const updateSettings = (0, import_react.useCallback)((patch) => {
		const current = settingsRef.current;
		if (!current) return;
		const next = {
			...current,
			...patch
		};
		if (patch.locale) next.localeChosen = true;
		settingsRef.current = next;
		setSettings(next);
		saveSettings(next);
		applyTheme(next.theme);
		document.documentElement.lang = next.locale;
	}, []);
	(0, import_react.useLayoutEffect)(() => {
		const loaded = loadSettings();
		settingsRef.current = loaded;
		applyTheme(loaded.theme);
		document.documentElement.lang = loaded.locale;
		setSettings(loaded);
	}, []);
	(0, import_react.useEffect)(() => {
		let cancel = false;
		(async () => {
			try {
				const [list, met] = await Promise.all([listDocuments(), getMetrics()]);
				if (cancel) return;
				setDocs(list);
				setMetrics(met);
			} catch {
				if (!cancel) setBootError(true);
			}
		})();
		return () => {
			cancel = true;
		};
	}, []);
	(0, import_react.useEffect)(() => {
		if (!settings || settings.theme !== "system") return;
		const media = window.matchMedia("(prefers-color-scheme: dark)");
		const onChange = () => applyTheme("system");
		media.addEventListener("change", onChange);
		return () => media.removeEventListener("change", onChange);
	}, [settings]);
	const t = (0, import_react.useCallback)((key, vars) => translate(settingsRef.current?.locale ?? "en", key, vars), [settings?.locale]);
	async function reveal(doc) {
		const met = await bumpOpen(doc.format);
		setMetrics(met);
		if (doc.format !== "unsupported") updateSettings({ seenSuccessfulOpen: true });
		setActive(doc);
		setScreen({ name: "viewer" });
		setDocs(await listDocuments());
	}
	async function handleFile(file) {
		setBusy(true);
		try {
			const result = await ingestFile(file);
			if (!result.ok) {
				setScreen({
					name: "blocked",
					reason: result.reason
				});
				return;
			}
			await reveal(result.doc);
		} finally {
			setBusy(false);
		}
	}
	async function handleSample() {
		setBusy(true);
		try {
			const encoded = new TextEncoder().encode(SAMPLE_MARKDOWN);
			const result = await ingestBytes(SAMPLE_NAME, "text/markdown", encoded.buffer.slice(encoded.byteOffset, encoded.byteOffset + encoded.byteLength));
			if (!result.ok) {
				setScreen({
					name: "blocked",
					reason: result.reason
				});
				return;
			}
			await reveal(result.doc);
		} finally {
			setBusy(false);
		}
	}
	async function handleOpenDoc(id) {
		setBusy(true);
		try {
			const doc = await touchOpen(id);
			if (!doc) return;
			await reveal(doc);
		} finally {
			setBusy(false);
		}
	}
	async function handlePin(id) {
		const doc = await getDocument(id);
		if (!doc) return;
		const next = await setPinned(id, !doc.pinned);
		if (!next) return;
		setDocs((prev) => prev?.map((item) => item.id === id ? {
			...item,
			pinned: next.pinned
		} : item) ?? prev);
		setActive((prev) => prev && prev.id === id ? {
			...prev,
			pinned: next.pinned
		} : prev);
	}
	async function handleRemove(id) {
		await deleteDocument(id);
		setDocs((prev) => prev?.filter((item) => item.id !== id) ?? prev);
		setActive((prev) => prev?.id === id ? null : prev);
	}
	const handleProgress = (0, import_react.useCallback)((id, position, progress) => {
		saveProgress(id, position, progress).then((updated) => {
			if (!updated) return;
			setDocs((prev) => prev?.map((item) => item.id === id ? {
				...item,
				progress: updated.progress,
				position: updated.position,
				autoPinned: updated.autoPinned
			} : item) ?? prev);
			setActive((prev) => {
				if (!prev || prev.id !== id) return prev;
				if (prev.progress === updated.progress && prev.position === updated.position && prev.autoPinned === updated.autoPinned) return prev;
				return {
					...prev,
					progress: updated.progress,
					position: updated.position,
					autoPinned: updated.autoPinned
				};
			});
		});
	}, []);
	if (bootError) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ErrorPane, {
		title: translate("en", "err_generic"),
		actionLabel: translate("en", "viewer_back"),
		onAction: () => window.location.reload()
	});
	if (!settings || !docs || !metrics) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "grid min-h-dvh place-items-center bg-bg",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(GradientSpinner, {})
	});
	const locale = settings.locale;
	const banner = daysSince(metrics.installDay, dayStamp()) >= 8 && !settings.reportPromptDismissed ? "report" : settings.seenSuccessfulOpen && !settings.hintDismissed ? "hint" : null;
	const bytes = docs.reduce((sum, doc) => sum + doc.size, 0);
	const unpinned = docs.filter((doc) => !doc.pinned && !doc.autoPinned).length;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
		screen.name === "home" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(HomeScreen, {
			t,
			locale,
			docs,
			banner,
			onOpenFile: (file) => void handleFile(file),
			onOpenSample: () => void handleSample(),
			onOpenDoc: (id) => void handleOpenDoc(id),
			onTogglePin: (id) => void handlePin(id),
			onRemove: (id) => void handleRemove(id),
			onSettings: () => setScreen({ name: "settings" }),
			onBannerPrimary: () => {
				if (banner === "report") {
					updateSettings({ reportPromptDismissed: true });
					setScreen({ name: "report" });
					return;
				}
				updateSettings({ hintDismissed: true });
				setHelpFrom("home");
				setScreen({ name: "help" });
			},
			onBannerDismiss: () => {
				if (banner === "report") updateSettings({ reportPromptDismissed: true });
				else updateSettings({ hintDismissed: true });
			}
		}) : null,
		screen.name === "viewer" && active ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ViewerScreen, {
			t,
			doc: active,
			settings,
			onSettings: updateSettings,
			onBack: () => setScreen({ name: "home" }),
			onTogglePin: () => void handlePin(active.id),
			onProgress: (position, progress) => handleProgress(active.id, position, progress),
			onListen: () => {
				bumpListen().then(setMetrics);
			}
		}, active.id) : null,
		screen.name === "settings" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SettingsScreen, {
			t,
			settings,
			locale,
			bytes,
			unpinned,
			onBack: () => setScreen({ name: "home" }),
			onChange: updateSettings,
			onClear: () => {
				clearUnpinned().then(() => listDocuments().then(setDocs));
			},
			onAbout: () => setScreen({ name: "about" }),
			onReport: () => {
				setHelpFrom("settings");
				setScreen({ name: "report" });
			},
			onHelp: () => {
				setHelpFrom("settings");
				setScreen({ name: "help" });
			}
		}) : null,
		screen.name === "about" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(AboutScreen, {
			t,
			onBack: () => setScreen({ name: "settings" })
		}) : null,
		screen.name === "help" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(HelpScreen, {
			t,
			onBack: () => setScreen(helpFrom === "home" ? { name: "home" } : { name: "settings" })
		}) : null,
		screen.name === "report" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ReportScreen, {
			t,
			locale,
			metrics,
			onBack: () => setScreen({ name: "settings" })
		}) : null,
		screen.name === "blocked" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ErrorPane, {
			title: t(errorMessageKey(screen.reason)),
			line: screen.reason === "unsupported" ? t("home_empty_formats") : void 0,
			actionLabel: t("viewer_back"),
			onAction: () => setScreen({ name: "home" })
		}) : null,
		busy ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "fixed inset-0 z-50 grid place-items-center bg-bg",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex flex-col items-center gap-3",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(GradientSpinner, { label: t("opening") }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", { children: t("opening") })]
			})
		}) : null
	] });
}
function Home() {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(PortoApp, {});
}
//#endregion
export { Home as component };
