# LoveAdaptation — заметки для Claude

- **Зелье адаптации переехало в LoveBrew (2026-12-10)**: рецепты `adaptation_elixir` (I) и `adaptation_elixir_ii` (II) варятся там, длительность по звёздам
  (`adaptation.duration-by-stars` в LoveBrew). Здесь остался публичный `LoveAdaptationAPI` (ServicesManager) и СТАРОЕ PDC-зелье `adaptation_potion`:
  его не удалять, у игроков могут лежать такие предметы, а `/loveadaptationadmin givepotion <игрок> <1|2>` без звёзд выдаёт именно его.
- Сторонние плагины зовут API рефлексией (нет жёсткой зависимости). Новые методы API — только дописывать в конец и не менять сигнатуры.
- `PotionManager#applyAdaptationPotion(player, level, seconds)` возвращает `false`, если данные игрока ещё не загружены: вызывающий обязан не тратить предмет.
- Ветка по умолчанию — `main`. `lovecore-api` в `pom.xml` — `main-SNAPSHOT` (нужен `BypassService`; в этом плагине bypass не используется).
- **Зелье адаптации = ВСЕ адаптации на мастерстве, а не только их эффекты (2026-12-12).** В `onFoodLevelChange` ветка TRAVEL стояла в `if/else if` перед WATER, поэтому с зельём экономия голода
  воды не применялась никогда. Теперь обе ветки независимы, выигрывает меньший множитель. Новая механика адаптации обязана проверять `data.isPotionActive()` рядом с `getCurrentAdaptation()`:
  `grep "getCurrentAdaptation() ==\|active == AdaptationType"` должен находить рядом `potionActive`.

- **Взаимного softdepend с LoveBrewing нет (2026-12-17, Soulshale предупреждал о цикле загрузки).** У LoveAdaptation и LoveBrewing `softdepend` указывал друг на друга. Оба моста (`BrewBridge`, `AdaptationBridge` в LoveBrewing) ищут соседа
  `getPlugin(...)` в момент вызова (команда, потребление зелья), а не в `onEnable`, поэтому порядок загрузки им не нужен: у LoveAdaptation `LoveBrewing` из `softdepend` убран, у LoveBrewing `LoveAdaptation` оставлен.
  Любая новая связь с соседом рефлексией - только лениво, и в `softdepend` не писать плагин, который уже ссылается на нас. Остальные цепочки из лога («Circular dependency» у пяти плагинов) этим не доказаны: нужна точная строка из лога.

- **Token patterns must accept every character the content module allows in an image name (2026-12-25).** The title matcher excluded `/`, so `%img_pack:menus/background%` was never resolved
  although `OwnContent` and LoveCore accept it. Keep every `%img_…%` pattern equal to `OwnContent.TOKEN`.

- **Мёртвая текстура головы = обычный Стив (2026-12-29).** `HeadTextures.WATER` был хешем из 65 символов. Проверять `love.py heads` (без сети ловит битый base64 и хеш не той длины, с сетью и 404).

- **Хеш правильной длины всё равно может не существовать (2026-12-29).** textures.minecraft.net отвечал 404 ещё на ~80 значений, и в игре это голова Стива. Новую текстуру брать только после `love.py heads` с сетью (каждая должна отвечать 200); старый yml на живом сервере перекрывает значение из jar и правится отдельно.
