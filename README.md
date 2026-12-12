# FolioSeek

Find text in vanilla Minecraft signed books without leaving the reader.

**Requires:** Minecraft Java **26.4**, Java 25, Fabric Loader 0.20.1+ and Fabric API for 26.4.
Put FolioSeek and Fabric API in your **client's** `mods` directory. Do not install on the
server; no FolioSeek server component, packets, content uploads, exports or book edits.

1. Open a signed book in hand or on a lectern.
2. Press **Ctrl+F** (**Cmd+F** on Mac) and type a word or phrase. Matches are case-insensitive
   and counted by page rather than occurrence. You can search across the whole book, one page at a time.
3. Use **Enter** / **Shift+Enter** or the arrow buttons to cycle forward / backward. **Escape**
   or the close button dismisses the search. Use **Tab** to move between search controls.
4. Lectern searches are local previews. Closing search restores the shared server page. Vanilla
   lectern controls and book links are paused while search is open. Resizing closes the search.

FolioSeek does not target writable books or custom reader screens. Replacement readers
such as Scholar and Scribe are not supported or verified here. Exact support is limited to 26.4;
ports to older versions need their own client testing. A game or another mod can own the same
shortcut; FolioSeek handles it only in the two supported vanilla reader screens.

## По-русски

FolioSeek добавляет поиск в подписанных книгах, в том числе на кафедре.
В открытой книге нажмите **Ctrl+F** (на Mac **Cmd+F**), введите текст и переключайтесь
между найденными страницами клавишами **Enter** / **Shift+Enter**. **Esc** закрывает поиск.
У кафедры поиск не меняет общую страницу: при выходе из поиска она восстановится.
Нужны Minecraft Java **26.4**, Java 25, Fabric Loader 0.20.1+ и Fabric API для 26.4.
Устанавливайте мод только на клиент. Поиск ничего не записывает и не отправляет на сервер.

With the Minecraft system Narrator enabled, Find announces the settled search
result (or no match) after a short pause. При включённом системном дикторе
Minecraft результат поиска озвучивается после короткой паузы.

**Known limitations / Известные ограничения:** Narrator announcements require
Minecraft's system Narrator and, where needed, OS speech support; FolioSeek has
no speech synthesizer of its own. At the smallest Auto GUI size
(320×240 effective) and the other tested sizes, Find stays clear of the book and
Done. Below that size — manual GUI scales on small windows — the panel can still
overlap page text or clip (the vanilla book itself may no longer fit); enlarge
the window or lower GUI scale.
Для озвучки нужны системный диктор Minecraft и, где это требуется, поддержка
речи ОС; собственного синтезатора речи у FolioSeek нет.
При наименьшем автоматическом размере интерфейса (320×240) и других проверенных
размерах панель поиска не перекрывает книгу и кнопку «Готово». Ниже этого размера
при ручном масштабе на маленьком окне панель всё ещё может перекрыть текст или
обрезаться (сама ванильная книга может не помещаться); увеличьте окно или
уменьшите масштаб интерфейса.

## Build and verification

With Java 25 run `./gradlew --no-daemon build`. The client acceptance test uses
`./gradlew --no-daemon runPackagedClientTest` on a Linux host with Xvfb and software Vulkan.
It uses fixtures in a single-player world. Real multiplayer with a separate dedicated
server, platform-specific controls/IME, and replacement-reader compatibility require separate checks.

Original art and source are MIT licensed. Not affiliated with Mojang or Microsoft.
