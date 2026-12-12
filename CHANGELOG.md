# Changelog

## Unreleased

## 0.1.0-alpha.4

- Fix a crash in 0.1.0-alpha.3 when leaving a signed-book reader while Find
  was open: vanilla could clear the focused widget to `null` before FolioSeek
  handled screen removal, and checking that null focus against the Find
  controls threw a NullPointerException. Closing or removing the reader now
  exits Find without that null check.
- Исправлен краш в 0.1.0-alpha.3 при выходе из ридера подписанной книги с
  открытым поиском: ванильный клиент мог очистить сфокусированный виджет до
  `null` перед обработкой удаления экрана в FolioSeek, а проверка этого
  null-фокуса по списку элементов поиска бросала NullPointerException. Теперь
  закрытие или удаление ридера корректно выходит из поиска без такой проверки.
- Verification uses a synthetic packaged-client user scenario with a fixture
  signed book: it opens Find, changes the query, checks Narrator dispatch,
  and removes the reader screen. The test-only probe observes dispatch to
  Minecraft's Narrator queue only; it does not verify or claim actual OS
  speech output.
- Проверка использует синтетический пользовательский сценарий в упакованном
  клиенте с фикстурой подписанной книги: поиск открывается, запрос меняется,
  проверяется передача в диктор и экран ридера удаляется. Тестовый зонд
  наблюдает только передачу в очередь диктора Minecraft; фактическая речь
  синтезатора ОС этим не проверяется и не заявляется.

## 0.1.0-alpha.3

- Announce the settled Find result (or no match) through Minecraft's system
  Narrator after a short quiet pause, so rapid typing or navigation coalesces
  into one announcement and an unchanged result is not repeated. Verified
  against the vanilla 26.4 Narrator API and unit tests; actual native speech
  was not heard in this verification.
- При включённом системном дикторе Minecraft озвучивать устоявшийся результат
  поиска (или его отсутствие) после короткой паузы: быстрые правки и переходы
  объединяются в одно объявление, а неизменённый результат не повторяется.
  Проверено по ванильному API диктора 26.4 и модульными тестами; фактическая
  речь системного синтезатора в этой проверке не прослушивалась.
- Keep Find clear of the book and Done at the smallest Auto GUI size
  (320×240 effective) with a compact rail beside the book; the wrapped status
  gets extra lines there. Verified in the packaged client at 320×240 alongside
  the previously tested sizes. Manual scales below that size can still overlap
  or clip, as the vanilla book itself may not fit.
- При наименьшем автоматическом размере интерфейса (320×240) панель поиска
  размещается компактным столбцом рядом с книгой и не перекрывает ни книгу,
  ни «Готово»; перенесённому статусу доступно больше строк. Проверено в
  упакованном клиенте при 320×240 наряду с прежними проверенными размерами.
  При ручном масштабе ниже этого размера перекрытие или обрезка всё ещё
  возможны, поскольку сама ванильная книга может не помещаться.

## 0.1.0-alpha.2

- Keep Find controls clear of the vanilla Done button at tested window sizes.
  The results can wrap, and Tab navigation still reaches the search controls.
- В проверенных размерах окна панель поиска не перекрывает ванильную кнопку
  «Готово». Результат может переноситься на две строки; Tab по-прежнему
  переключает элементы поиска.

## 0.1.0-alpha.1

- Local Ctrl/Cmd+F find for signed vanilla books and lecterns.
- Case-insensitive Unicode text search, matching-page count and cyclic navigation.
- Native controls with English and Russian text. No server install or book data changes.
