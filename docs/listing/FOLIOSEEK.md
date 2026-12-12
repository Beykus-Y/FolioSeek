# FolioSeek listing draft (not submitted)

**Summary (EN):** Ctrl+F for signed vanilla Minecraft books, including books on lecterns.

**Description (EN)**

Open a signed book in hand or on a lectern, press **Ctrl+F** (**Cmd+F**
on macOS), and type a word or phrase. FolioSeek searches all pages,
case-insensitively. It counts matching pages rather than individual
occurrences. Use **Enter** or **Shift+Enter** to move between matches,
**Tab** to move between controls, and **Escape** to close Find.

The lectern search is a local preview: it doesn't change the shared
page on the server. No export, book edits, telemetry or server-side
installation. This is for vanilla signed-book and lectern readers, not
writable books or replacement readers such as Scholar or Scribe.

**Alpha.4:** Minecraft Java **26.4**, Java 25, Fabric Loader 0.20.1+ and
Fabric API 0.169.3+26.4. Install FolioSeek and Fabric API in the client's
`mods` folder. Find fits at the checked window sizes, including **320×240
effective** with Auto GUI scaling. Below that, manual scales can still
clip or overlap the book. With Minecraft's system Narrator enabled,
FolioSeek sends the settled result (or no match) through the vanilla API.
Alpha.4 fixes a crash that could occur when closing the reader while Find is open.
The Java Narrator dispatch was verified in an integrated client; audible speech
and multiplayer on a separate server have not been verified.

**Кратко (RU):** Поиск по подписанным ванильным книгам Minecraft, в том числе на кафедре.

**Описание (RU)**

Откройте подписанную книгу в руке или на кафедре и нажмите **Ctrl+F**
(**Cmd+F** на macOS). Поиск не зависит от регистра и считает страницы,
а не отдельные совпадения. **Enter** и **Shift+Enter** переключают найденные
страницы, **Tab** перемещает фокус, **Esc** закрывает поиск.

На кафедре поиск работает как локальный предпросмотр и не меняет общую
страницу на сервере. Мод не изменяет и не экспортирует книги, не отправляет
телеметрию. Неподписанные книги и нестандартные экраны чтения не поддерживаются.

**Alpha.4:** Minecraft Java **26.4**, Java 25, Fabric Loader 0.20.1+ и Fabric
API 0.169.3+26.4. Установите FolioSeek и Fabric API в папку `mods` клиента.
На сервер мод ставить не нужно. При автоматическом масштабе проверен размер
**320×240** в координатах интерфейса; при меньшем эффективном размере (ручной масштаб) окно поиска
может обрезаться или перекрывать книгу. Поиск передаёт результат системному
диктору Minecraft, если тот включён. В alpha.4 исправлен сбой при закрытии книги с открытым
поиском. В одиночной игре проверили передачу результата диктору через Java API. Звучание речи и
работу нескольких клиентов на отдельном сервере не проверяли.

**Provenance / Происхождение:** AI-assisted development. Source and original
project icon are MIT-licensed. The separate avatar is derived from that icon;
the gallery image is an unaltered historical alpha.3 capture, not alpha.4 evidence.
В разработке использовался ИИ. Код и оригинальная иконка проекта
распространяются по MIT; аватар сделан из этой иконки. Игровой снимок alpha.3 подлинный,
без генерации и ретуши; это не снимок из alpha.4.
