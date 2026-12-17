# AGENTS.md — заметки для ИИ-разработчиков

Файл для второго соавтора (и любого агента), который продолжит работу над Berlit.
Здесь: как собрать, что уже есть, где что лежит и что осталось.

## Сборка

- JDK 25 — Gradle-демон (`.java-version` = 25), Java 8 — целевой тулчейн, ставится RFG.
- `./gradlew build` → `build/libs/berlit-<версия>.jar`. Версия берётся из git-тега.
- Запуск: `./gradlew runClient` / `runServer`. В dev-клиенте есть IC2, CraftTweaker, NEI
  (CodeChickenCore/Lib), **ExtraCells** (для `berlit:infinity_fluid_cell`) — см. `dependencies.gradle`, `libs/`.
- После правок Java: `./gradlew spotlessApply` (иначе `build` упадёт на spotlessJavaCheck).
- Окружение этой машины и восстановление с нуля — `DEV_ENVIRONMENT.md`. Коротко:
  `python tools\env\fetch_jdks.py`, `python tools\env\mirror.py`, затем
  `.\tools\dev-env.ps1 build`. Сборка требует полного доступа к файлам: jabel
  подключается к javac через именованный канал Windows, который песочница блокирует.

## Структура

```
src/main/java/ru/beggar/berlit/
  Berlit.java            — регистрация блоков/предметов, рецепты, CT/NEI-хуки
  block/                 — блоки (трансформер, спавнеры, обработчики, сундук)
  tileentity/            — тайлы (энергия, инвентари, прогресс, синхронизация)
  gui/                   — контейнеры и GUI (тёмная тема: BerlitGui/GuiTheme)
  machine/               — MachineType, MachineRecipe(s), импорт рецептов IC2
  ae2/                   — AE2-интеграция: шаблоны, сборщики, цифровые машины
  armor/                 — броня «Бесконечность», настройки, способности, HBM-совместимость
  recipe/                — рецепты молекулярного трансформера и репликатора
  spawner/               — сущности, дропы, ядра
  item/                  — карты сущностей, ускорители, ядра, stack upgrade
  upgrade/               — UpgradeHelper (IC2-модули + свои ускорители)
  network/               — SimpleNetworkWrapper-пакеты (синхронизация GUI)
  farm/                  — FarmRecipe(s): рецепты молекулярной фермы
  compat/                — CraftTweaker, NEI
  util/                  — InventoryUtils, ReplicatorFluid
tools/                   — генераторы текстур/GUI и превью (Python + Pillow)
```

Соглашения:

- Вся текстовая локализация — `assets/berlit/lang/en_US.lang` **и** `ru_RU.lang`.
- Текстуры: блоки — `textures/blocks`, GUI — `textures/gui`, предметы — `textures/items`.
  Генераторы: `tools/gen_*.py`; после изменения координат слотов синхронизируйте GUI-класс,
  `Container` и PNG. Фон слота рисуется на `slotX-1/slotY-1`.
- Сетевые пакеты: `PacketMachineSync` (server→client), `PacketSpawnerSync`.
- Энергия: IC2 `IEnergySink`, tier 4, буфер 8000 (+ energy storage upgrades), приём без лимита EU/t.
- Улучшения: `UpgradeHelper.get(stack)` — IC2-модули + Accelerator MK II/III + Stack Upgrade;
  `UpgradeRegistry` — ядра спавнера. Скорость только у обработчиков; спавнер — только ядра.

## Что реализовано

- Креативная вкладка, молекулярный трансформер (6+6+4 слота, пакетная переработка,
  энергия, ejector/pulling/overclocker/accelerators/stack upgrade).
- Спавнер T1 (1 сущность) и T2 (10 слотов ×10), дропы с шансами, 7 слотов ядер:
  4 ядра Draconic Evolution + свои I–III (`ItemSpawnerCore`). DE-ядра ищутся по unlocalized
  имени стека (`item.draconicevolution:draconicCore`), поэтому DE остаётся опциональным.
  Действует правило «одно ядро каждого вида» (`TileEntitySpawnerBase.canAcceptUpgrade`),
  NEI-страница дропов, CraftTweaker `mods.berlit.Spawner`.
- Обработчики: дробитель, компрессор, **экструдер** (`metal_extruder`, выдавливание),
  **прокатный стан** (`metal_roller`, прокатка), электропечь. 6+6+4 слота, импорт рецептов
  IC2, NEI, CraftTweaker `mods.berlit.Machines`. У металлических машин операция задана типом
  (`MachineType.getDefaultMode()`), переключения режима нет; NEI показывает рецепты IC2
  отдельной страницей для экструдера и для прокатки.
- Вход обработчиков принимает только предметы с рецептом у этой машины.
- **Репликатор** (`berlit.replicator`, `TileEntityReplicator`): слот мгновенного сканирования
  без кристаллов, память до 1024 шаблонов, бак UU-жидкости 16 000 mB, выпуск целого стака
  (`matterPerItem × stackSize`), встроенных рецептов нет: только паттерны, добавленные
  через CraftTweaker `mods.berlit.Replicator`; NEI показывает только их. Энергия: 32 EU/t,
  буфер 100 000 EU, tier 4.
  Для заливки — IC2-ячейка UU-материи или `IFluidHandler`; `infinity_fluid_cell` — это
  AE2-ячейка ExtraCells, к репликатору отношения не имеет.
- **Цифровые машины** (`berlit.digital_macerator/compressor/metal_extruder/metal_roller/
  electric_furnace`): `TileEntityDigitalMachine` реализует AE2 `ICraftingProvider` и при
  подключении к ME-сети сам публикует все рецепты своего `MachineType` как
  `DigitalPatternDetails` — без шаблонов и кодировщика. `MachineRecipe` хранит все варианты
  входов (ore dictionary) и все выходы; CT-рецепты имеют приоритет. Машина обрабатывает
  очередь (до 64), питается EU 50 000 или AE, поддерживает IC2/Berlit-улучшения, возвращает
  результат в ME-сеть. GUI — ME-статус, рецепты, очередь, прогресс, 4 слота улучшений.
  Рецепты «маленькой пыли» отфильтрованы, тестовые заглушки удалены (золотая пластина снова
  импортируется). Кнопка `Recipes` открывает `GuiDigitalFilter`: ON/OFF для каждого рецепта,
  фильтр глобальный по типу машины, хранится в `DigitalRecipeFilterData` (WorldSavedData) и
  обновляет AE2-шаблоны через `MENetworkCraftingPatternChange`. NEI показывает по 2 рецепта
  на странице (`MachineNEI`). В окне фильтра есть поиск по названию входа/выхода.
- **Ускоренный молекулярный сборщик** (`berlit.fast_assembler`, `TileEntityFastAssembler`):
  обычные 3×3-шаблоны AE2. Заказ CPU выполняется как одно задание: `BatchJobPrecraft`
  заранее прогоняет все промежуточные задачи (бревна → доски) прямо по инвентарю CPU в
  порядке зависимостей, затем `MixinCraftingCPUCluster.berlit$batchExtraCrafts` добивает
  конечную задачу (доски → верстаки) одной пачкой через `IBatchAssembler.craftExtraBatches`.
  Учёт CPU правится в том же миксине: пачка режется по остатку `TaskProgress.value`,
  лишние крафты вычитаются из счётчика, их выход добавляется в `waitingFor`. Без этой
  правки AE2 считал бы один push одним крафтом. Ингредиенты лишних крафтов машина тянет из
  инвентаря CPU, при нехватке — из ME-сети; `measure` запрашивает большой пробный стак,
  потому что `extractItems` иначе возвращает не больше одной порции. Корневая задача
  определяется по зависимостям (её выход никто не потребляет), поэтому финальный предмет
  всегда доходит до запросившего. Работает и с шаблоном в сборщике, и с шаблоном в соседнем
  ME Interface (включая cable-part). Если `Config.fastAssemblerWholeJob=false` — прекрафты
  остаются отдельными задачами AE2; если `Config.fastAssemblerFullTask=false` — действует
  ограничение `Config.fastAssemblerBatch` (64 по умолчанию, 1 — штатное поведение AE2).
- **Компоненты Berlit**: `Quantum Core T1/T2` (`quantum_core_t1/t2`) и `Reinforced Plate`
  (`reinforced_plate`) — простые предметы (`ItemComponent`) с текстурами в `textures/items`.
- **Цифровой сборщик Avaritia** (`berlit.digital_avaritia_assembler`): сам экспортирует
  все 9×9-рецепты `ExtremeCraftingManager` как AE2-шаблоны (`AvaritiaPatternDetails`), без
  кодировщика и слотов шаблонов. Обрабатывает очередь, EU/AE, 4 улучшения; результат — в ME
  или соседний инвентарь.
- **Цифровой нейтронный компрессор** (`berlit.digital_neutron_compressor`): сам экспортирует
  все рецепты `CompressorManager` (`SingularityPatternDetails`) с ценой из рецепта; тот же
  набор улучшений/энергии/выхода.
- **Печь**: vanilla-рецепты с `OreDictionary.WILDCARD_VALUE` (32767) нормализуются до damage 0;
  без этого AE2 не находил сырую свинину для жарки.
- **Обычные обработчики**: `TileEntityProcessingMachine` зарегистрирован в `GameRegistry`,
  тип машины сохраняется в NBT. Раньше при сохранении мира было `missing a mapping`.
- **Шаблоны Avaritia и сингулярностей** показывают в тултипе результат и закодированные входы.
- **Ядра спавнера** стакаются до 64; в слоте улучшения всё ещё одно ядро каждого вида.
- **Поиск** в `GuiDigitalFilter` фильтрует рецепты по отображаемому имени входа/выхода.
- **Молекулярный трансформер** теперь использует сложную TESR-модель из Bagazh
  (`client/model/ModelMolecularTransformer`, `TileEntityMolecularTransformerRenderer`),
  текстура модели — `textures/blocks/molecular_transformer_model.png`; блок в инвентаре
  рендерится тем же обработчиком (`BlockMolecularTransformerRenderer`). Корпус получает
  стандартное item-освещение, а светящееся рабочее окно рисуется последним, без света и с
  записью глубины: иначе тёмные соседние грани сливались, а совпадающая с плитой грань
  мерцала и «съедала» текстуру.
- **Генератор булыжника** — один доступный тир, 27 слотов как у деревянного сундука
  (`ContainerChest`/`GuiChest`), каждый слот заполняется 64 булыжниками, пока генератор
  получает постоянные 10000 EU/t (`ENERGY_PER_TICK`, буфер на 2 такта, tier 5).
  Без энергии дозаправка останавливается, уже выданный булыжник не пропадает.
  Старые ID `cobble_generator_mk2/mk3` оставлены скрытыми legacy-блоками, чтобы не терять
  старые миры.
- **Молекулярная ферма** (`berlit.molecular_farm`): 1 слот семян + 6 выходных. Семена не
  расходуются; каждый выход умножается на размер стака семян. Базовые рецепты: wheat seeds →
  wheat + seeds, carrot, potato, pumpkin seeds → pumpkin + seeds, melon seeds → melon + seeds,
  nether wart, cocoa beans, sugar cane. NEI-страница и CraftTweaker
  `mods.berlit.MolecularFarm` (addRecipe/removeRecipe). Урожай платный: 1024 EU за каждый
  произведённый предмет (`ENERGY_PER_ITEM`), буфер растёт до стоимости одного урожая
  (`getMaxEnergy`), а полоса прогресса показывает, сколько уже оплачено.
- **Спавнер T3 цифровой** (`berlit.digital_spawner`): 10×10 сущностей, сам скидывает
  дроп в ME-сеть; у всех спавнеров есть внутренний буфер на 9 стаков.
- **AE2 CPU-компоненты**: 9 хранилищ крафта (`256K`, `1M`, `4M`, `16M`, `32M`, `64M`,
  `128M`, `256M`, `512M`) и 3 блока обработки (`9x`, `81x`, `729x`). Хранилища и
  co-processor'ы собираются в обычный мультиблок AE2 CPU; вес co-processor'а
  добавляется миксином в `CraftingCPUCluster`. Для сформированного мультиблока работает
  штатный рендер AE2 `RenderBlockCraftingCPU`: кольца/фитинги соединений идут из
  `MixinRenderBlockCraftingCPU`, а цвета заменены на бирюзовые текстуры Berlit
  (`crafting_unit_ring*`, `crafting_fit_solid`). Блоки наследуют `BlockCraftingUnit`,
  поэтому форма соединяется так же, как у стандартного CPU AE2. CPU собирается и без
  ядра AE2 — достаточно Berlit-хранилища; `berlit.test_generator` оставлен скрытым
  legacy-блоком, чтобы не сдвигать числовые block ID существующих миров. Предметная форма
  (GUI, рука, выпавший предмет) рисуется `CpuItemRenderer` как обычный куб: у AE2
  `WorldRender.renderInventoryBlock` пустой, поэтому без этого обработчика блок исчезал
  в первом лице.
- **МЕ-контроллер Berlit** (`berlit:me_controller`, `BlockBerlitController` /
  `TileEntityBerlitController`): полный аналог AE2-контроллера, но мультиблок — рамка
  **10×10×10** вместо 7×7×7. `MixinControllerValidator` меняет предел валидатора;
  `MixinGrid`/`MixinGridNode`/`MixinGridConnection` помечают сеть контроллера и поднимают
  бюджет до `1_000_000` каналов на узел/соединение (AE2-овские 32 сняты). Предметная форма
  рендерится штатным `appeng.client.render.ItemRenderer`; внешний вид — новый Berlit-комплект
  из `RetextureBerlit_v2` (`block_controller*`): вершины куба рисуются полным блоком
  `BlockController[Powered]`, рёбра — `BlockControllerColumn[Powered]` с поворотом UV по оси,
  активные огни — анимированными `*Lights` (mcmeta), ошибка структуры — `*Conflict`.
  `RenderBlockControllerBerlit` повторяет логику AE2-рендера с этими иконками; при длине
  ребра >10 валидатор даёт conflict. Для javac добавлен compile-only
  `libs/optional-api-stubs.jar` (Mekanism/RotaryCraft/CoFH), в рантайм он не входит.
- **Большие ME Интерфейсы** (`berlit.big_interface_18/27/36` + `big_interface_part`):
  18/27/36 слотов шаблонов. Блоки и cable-part'ы используют штатный
  `TileInterface`/`PartInterface`; `InterfacePatternExpander` рефлексией заменяет
  приватный `patterns` в `DualityInterface` на `AppEngInternalInventory` нужного
  размера. GUI — свой Berlit-стиль (`ContainerBigInterface18/27/36`,
  `GuiBigInterface`), текстуры взяты/перерисованы из AE2 Additions.
- **Спавнеры**: стороны рисуются одной side-текстурой, верх и низ — top-текстурой.
  `Config.transparentSpawners` (по умолчанию `true`) включает glass-like alpha-проход,
  чтобы дырки решётки были прозрачными.
- **Карты сущностей** (`entity_card`) — 4 тира: `entity_card_t1` бирюзовая (мирные),
  `entity_card_t2` жёлтая (враждебные Верхнего мира), `entity_card_t3` красная (Ад,
  анимированная аура) и `entity_card_t4` фиолетовая (боссы, тоже анимированная). Иконка
  выбирается по `EntityDefinition.getTier()`, а не по damage, поэтому старые карты с NBT
  сразу получают правильный тир.
- **Молекулярный трансформер**: NEI-страница `MolecularTransformerNEI` показывает все
  рецепты, включая импортированные из Advanced Solar Panels через
  `AdvancedSolarRecipes` (`MTRecipeManager.transformerRecipes`).
- **Advanced Solar Panels** — опциональная dev/compile зависимость
  `libs/AdvancedSolarPanel-1.7.10-3.5.1.jar`; на сервере/клиенте ASP не требуется.
- IC2-модули (overclocker/ejector/pulling/energy storage/transformer) кладутся в слоты
  улучшений: вид модуля определяется по unlocalized имени **стека** (`stack.getUnlocalizedName()`),
  потому что IC2 держит все модули в одном предмете и различает их только стеком.
- Ускорители Berlit реализуют IC2 `IUpgradeItem` — работают в IC2-машинах.
- **Super Chest** 27×9 слотов по 1024 предмета (`BlockSuperChest`, кастомный NBT `Count` int,
  широкий GUI 502×266, `ContainerSuperChest`/`GuiSuperChest`).
- **Броня «Бесконечность»** (`berlit.infinity_helmet/chest/legs/boots`, пакет `armor`):
  улучшенный аналог Avaritia. Каждая часть даёт 20 брони, не ломается, хранит настройки в
  NBT (`BerlitArmor`). Шлем — ночное зрение, еда, HBM-газы/яды/пары/радиация; нагрудник —
  креативный полёт с гашением инерции и раздельными скоростями; поножи — скорость бега и
  огонь/лава; ботинки — прыжок и падение. Полный сет — иммунитет к любому урону и `/kill`.
  Модель `ModelArmorInfinity` использует 128×128 листы из Avaritia (UV 64×64), слой глаз/камней
  и крылья со свечением. GUI на клавише **B** (`GuiArmorSettings`) в стиле Berlit: вкладки
  частей и полного сета, тумблеры и уровни 0–6; изменения идут пакетом `PacketArmorSetting`.
  Полный сет также включает X-Ray (`MixinRenderBlocks`: скрывает рельеф, оставляет руды,
  сундуки, жидкости и tile-entity механизмы) и проход сквозь блоки на Shift.
- **Кабели Berlit для AE2** (`berlit.cable`, метаданные 0–5, пакет `ae2/cable`):
  обычные `ME Cable` 64/128/256 каналов подключаются ко всему; трассы `ME Trunk Cable`
  1024/2048/4096 каналов подключаются только к контроллерам AE2/Berlit и другим кабелям
  (`MixinGridNode.canConnect`), на них нельзя ставить шины/терминалы (`BusSupport.DENSE_CABLE`).
  `MixinGridNode.getMaxChannels` отдаёт каждому кабелю его ёмкость (даже на сетке с
  контроллером Berlit), `MixinGridConnection` хранит счётчики каналов в int вместо 8-битного
  поля AE2. Занятость показывается 8 полосами двух слоёв текстур `cable_channels_*`
  (1 полоса = 1/8 ёмкости, округление вверх, минимум 1 полоса при использовании);
  синхронизация — через `writeToStream`/`readFromStream`. Текстуры — из `CableBerlit_retexture`,
  иконки — `textures/items/cable_*`, части — `textures/blocks/cable_*`.
- **Беспроводные соединители и хаб** (`ae2/wireless`, блоки
  `berlit.wireless_connector_64/256/512` и `berlit.wireless_hub`, предмет
  `wireless_linker`): соединители — обычные AE2 grid-host блоки с ёмкостью 64/256/512
  каналов (`IBerlitChannelLimit`, поддержан в `MixinGridNode`/`MixinGridConnection`).
  Пульт (`wireless_linker`) ПКМ по первому узлу, затем по второму связывает их; порядок
  не важен, повторная привязка сбрасывает старую. Соединители связываются 1-к-1, хаб
  принимает неограниченное число соединителей. Связь — настоящий AE2 `GridConnection`
  между grid-node'ами (через `AEApi.createGridConnection`, направление `UNKNOWN`),
  поэтому две сети сливаются как от кабеля; связи пересоздаются раз в секунду
  (`WirelessLinkManager`) при загрузке чанков. Хаб хранит список координат/имён,
  GUI хаба листает его страницами по `GUI_PAGE_SIZE`, GUI соединителя позволяет задать
 имя (пакеты `PacketConnector*`). GUI в стиле Berlit (`GuiTheme`), текстуры блоков —
 заглушки `wireless_*`.
- **МЭ поддерживатель уровня** (`berlit.level_maintainer`, пакет `ae2/level`): 10 слотов
  с копиями предметов, у каждого своё целевое количество и тумблер включения. Раз в
  10 тиков проверяет `IMEMonitor.getStorageList()`; если включённый предмет ниже цели,
  через `ICraftingGrid.beginCraftingJob`/`submitJob` запускает обычный автокрафт на
  недостающее количество (требуется CPU и крафтящий шаблон). Реализует
  `ICraftingRequester`, результаты `injectCraftedItems` возвращаются в ME-сеть, ссылки
  `ICraftingLink` хранятся в NBT. GUI (`GuiLevelMaintainer`) с ghost-слотами (копия из
  предмета в руке, предмет не расходуется), полями количества и переключателями
  Вкл/Выкл; стиль — `GuiTheme`, текстура блока — заглушка `level_maintainer`.

## Что делаем дальше (AE2 + Avaritia)

Задача: ME-сборщик под 9×9-рецепты Avaritia, кодировщик шаблонов, кодировщик
сингулярностей нейтронного компрессора.

Важные факты (проверено по исходникам):

- Avaritia 1.7.10: рецепты 9×9 — `fox.spiteful.avaritia.crafting.ExtremeCraftingManager`
  (`findMatchingRecipe(InventoryCrafting 9×9, World)`); нейтронный компрессор —
  `CompressorManager.getRecipes()`: `CompressorRecipe(input, cost, output)`.
- AE2 rv3 жёстко зашивает 3×3: `PatternHelper` и `CraftingTreeProcess` создают
  `new InventoryCrafting(..., 3, 3)`. Стандартный AE2-шаблон не может нести 9×9-сетку.

Варианты:

1. **Mixin в AE2** (`CraftingTreeProcess`) — разрешить N×N `InventoryCrafting` для нашего
   `ICraftingPatternDetails` с 81 входом; ME-сборщик на `IGridHost` + `ICraftingProvider`.
   Единственный путь к настоящему AE2-автокрафту 9×9, но правит чужой мод.
2. **Standalone-сборщик** — свой шаблон с 81 входом, 9×9-сетка, без AE2-автокрафта.
3. **Гибрид** — standalone сейчас, mixin позже.

Статус: **реализовано** (mixin выбран и внедрён):

- `@Mod(... dependencies = "after:appliedenergistics2")`: Berlit создаёт блоки
  `BlockInterface` после preInit AE2, иначе feature-check AE2 падает.
- `mixins.berlit.json` + `MixinCraftingTreeProcess` / `MixinCraftingCPUCluster` — N×N инвентарь.
- `MixinDualityInterface` — динамический `updateCraftingList` для интерфейсов на 18/27/36
  шаблонов: штатный AE2-метод жёстко проверяет только 9 слотов.
- `ItemAvaritiaPattern` / `AvaritiaPatternDetails` — 9×9 AE2-шаблон; кодировщик `berlit.pattern_encoder`.
- `TileEntityAvaritiaAssembler` — `IGridHost` + `ICraftingProvider` + `pushPattern` (`berlit.avaritia_assembler`).
- `ItemSingularityPattern` / `SingularityPatternDetails` + `berlit.singularity_encoder` — шаблоны компрессора.
- `TileEntityNeutronCompressor` — `CompressorManager`, слот шаблона, cost→singularity.

Проверено: автокрафт 9×9 и создание сингулярностей работают в игре (подтверждено вручную —
терминал, ME Interface, шаблоны, нейтронный компрессор). Selftest на сервере страхует от
регрессий: 9×9-шаблон конденсируется, находится в `ExtremeCraftingManager` и выдаёт алмаз;
шаблон сингулярности забирает `cost` из `CompressorManager` и отдаёт сингулярность.

## Полезные ссылки

- Avaritia: https://github.com/SpitefulFox/Avaritia/tree/1.7.10
- AE2 (1.7.10): https://github.com/AppliedEnergistics/Applied-Energistics-2/tree/rv3-1.7.10
- GTNH dev wiki: https://gtnh.miraheze.org/wiki/Development

- AE2 CPU получает конденсированные входы (≤9 типов; кодировщик отказывает при большем числе), а сборщик восстанавливает полную сетку 9×9 из шаблона.

### Автотест машин

Запуск: $env:BERLIT_SELFTEST='1'; $env:JAVA_TOOL_OPTIONS='-Dfml.queryResult=confirm'; ./gradlew runServer запускает Selftest: добавляет тестовый 9×9-рецепт (81 железо → алмаз), прогоняет `pushPattern` и компрессор. Ожидаемые строки в логе:
`
BERLIT_SELFTEST cables: item=true capacities=true kinds=true nodeLimit=true/true/true stripes=1/8/1/8 connected=true
BERLIT_SELFTEST wireless: blocks=true capacities=true nodeLimit=true nbt=true link=true/true hubLink=true/true
BERLIT_SELFTEST level maintainer: block=true slots=true nbt=true tick=true
BERLIT_SELFTEST upgrades: overclocker=true storage=true draconic=true chaotic=true
BERLIT_SELFTEST spawner cores: first=true duplicate=false other=true stack=64
BERLIT_SELFTEST replicator: builtIn=-1 matter=45 stack=64 perStack=2880 fluid=true override=7 restored=-1 ic2=-1 unscannable=-1
BERLIT_SELFTEST replicator machine: patterns=1 matter=45 tank=0 output=64xitem.diamond@0 progress=0
BERLIT_SELFTEST digital macerator: patterns=67 recipes=67
BERLIT_SELFTEST digital compressor: patterns=41 recipes=41
BERLIT_SELFTEST digital metal_extruder: patterns=10 recipes=10
BERLIT_SELFTEST digital metal_roller: patterns=14 recipes=14
BERLIT_SELFTEST digital electric_furnace: patterns=55 recipes=55
BERLIT_SELFTEST digital total: 187
BERLIT_SELFTEST pork: damage0=true
BERLIT_SELFTEST processing: saved=metal_roller loaded=metal_roller
BERLIT_SELFTEST farm: seeds=64 wheat=64 extraSeeds=64 required=131072
BERLIT_SELFTEST cobble: powered=27 unpowered=0
BERLIT_SELFTEST spawner buffer: entity=skeleton buffered=4 stacks=2
BERLIT_SELFTEST crafting cpu: storage=536870912 processor=729 coprocessors=729
BERLIT_SELFTEST interface expand: before=9 expanded=true after=18
BERLIT_SELFTEST big interfaces: blocks=18/27/36 parts=18/27/36
BERLIT_SELFTEST big interface containers: slots=73/82/91 height=241/262/262
BERLIT_SELFTEST big interface settings: loaded=true
BERLIT_SELFTEST big interface crafting list: patterns=18
BERLIT_SELFTEST molecular transformer recipes: 16
BERLIT_SELFTEST cpu multiblock: cluster=true formed=true storage=536870912 coprocessors=729
BERLIT_SELFTEST cpu multiblock no-core: cluster=true storage=536870912 coprocessors=729
BERLIT_SELFTEST cpu berlit-only: cluster=true formed=true storage=262144 coprocessors=9
BERLIT_SELFTEST digital filter: entries=67 disabled=true remaining=66 restored=true
BERLIT_SELFTEST digital processing: pending=1 output=2xic2.itemCrushedOre@0 reloaded=true
BERLIT_SELFTEST digital custom: avaritiaPatterns=18 avaritiaProcessed=true compressorPatterns=8 compressorProcessed=true
BERLIT_SELFTEST assembler: pushed=true result=1xitem.diamond@0 inputs=1 condensed=1
BERLIT_SELFTEST batch assembler: limit=99 remaining=97 waiting=6 config=64 hookRead=97 noNetwork=0
BERLIT_SELFTEST whole job: planks=0 tables=16 logs=0 planksStored=64 precrafted=16 available=16 gateOff=16 gateOffLogs=16
BERLIT_SELFTEST compressor: cost=2400 out=1xitem.avaritia_singularity@0 inputLeft=null
BERLIT_SELFTEST optional items: infinityFluidCell=true
`

Тестовая площадка сборщика стоит на `(1000, 64, 1000)`; чанк там приходится грузить явно
(`world.getChunkFromBlockCoords`), иначе `setTileEntity` молча ничего не делает и `pushPattern`
рапортует ложный отказ. Сервер работает в `run/server`, поэтому `eula.txt` и `server.properties`
нужны именно там.

### Как кодировать 9×9 и запускать автокрафт

- GUI `berlit.pattern_encoder` — это **сетка 9×9 (81 слот)**, а не 3×3. Кнопка `E` кодирует
  текущую раскладку в `Avaritia Pattern` (81 вход + 1 выход). Предметы из сетки не расходуются.
- 3×3 в `berlit.avaritia_assembler` — это **слоты для готовых шаблонов**, а не сетка крафта.
- Автокрафт как в AE2: кодировщик → шаблон → **ME Interface** (положить шаблон туда) →
  `Avaritia Assembler` вплотную к интерфейсу → заказ в терминале. Сборщик можно использовать
  и автономно, положив шаблон в его собственные слоты.
- CraftTweaker: `mods.berlit.Avaritia.addCompressor(<out>, cost, <in>)` /
  `removeCompressor(<in>)`. NEI: страница нейтронного компрессора (input × cost → singularity),
  рецепты 9×9 показывает штатный NEI-хендлер Avaritia.
- Сборщик и компрессор реализуют `ICraftingMachine` — именно этот интерфейс AE2 ME Interface ищет у соседнего блока и вызывает при pushPattern. Поэтому шаблон кладётся в ME Interface, а машина должна стоять вплотную к нему.

- В GUI сборщика и компрессора есть кнопка `C`: машина сама вытягивает ингредиенты из ME-сети по шаблону и крафтит (без AE2 CPU/Interface). Машина должна быть подключена кабелем/каналом; шаблон — в её собственных слотах.
