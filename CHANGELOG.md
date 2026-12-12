# Changelog

## Unreleased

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
