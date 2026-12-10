package me.ders.darknessutils.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.dropdown.DropdownStringController;
import dev.isxander.yacl3.gui.controllers.dropdown.DropdownStringControllerElement;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import me.ders.darknessutils.DarknessUtils;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

import java.awt.Color;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class DarknessConfigScreen {
    private DarknessConfigScreen() {}

    public static Screen create(Screen parent) {
        DarknessModSettings config = DarknessUtils.CONFIG;
        YetAnotherConfigLib.Builder builder = YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("config.darknessutils.title")
                        .withStyle(style -> style.withColor(TextColor.fromRgb(config.themePrimaryColor))))
                .save(config::save);

        ConfigCategory.Builder general = ConfigCategory.createBuilder()
                .name(tabName("\uE000", "config.darknessutils.category.general"));
        general.option(boolOption("slot_locking", config.doSlotLocking,
                config::doSlotLocking, value -> config.doSlotLocking = value));
        general.option(boolOption("lock_sounds", config.playLockSounds,
                config::playLockSounds, value -> config.playLockSounds = value));
        builder.category(general.build());

        ConfigCategory.Builder warnings = ConfigCategory.createBuilder()
                .name(tabName("\uE001", "config.darknessutils.category.warnings"));
        warnings.group(warningGroup("low_durability_warning", () -> config.lowDurabilityWarningEnabled,
                value -> config.lowDurabilityWarningEnabled = value,
                () -> config.lowDurabilityWarningThresholdPercent,
                value -> config.lowDurabilityWarningThresholdPercent = value, 50));
        warnings.group(warningGroup("health_warning", () -> config.healthWarningEnabled,
                value -> config.healthWarningEnabled = value,
                () -> config.healthWarningThresholdPercent,
                value -> config.healthWarningThresholdPercent = value, 40));
        warnings.group(warningSoundGroup(config));
        builder.category(warnings.build());

        ConfigCategory.Builder highlighting = ConfigCategory.createBuilder()
                .name(tabName("\uE002", "config.darknessutils.category.highlighting"));
        highlighting.option(boolOption("boss_highlights", config.showBossHighlights,
                config::showBossHighlights, value -> config.showBossHighlights = value));
        highlighting.group(bossGroup("skeleton_king", config.skeletonKingOptions));
        highlighting.group(bossGroup("zombie_king", config.zombieKingOptions));
        highlighting.group(bossGroup("nether_king", config.netherKingOptions));
        highlighting.group(bossGroup("spider_king", config.spiderKingOptions));
        highlighting.group(bossGroup("dragon_slayer", config.dragonSlayerOptions));
        highlighting.group(bossGroup("panda_king", config.pandaKingOptions));
        highlighting.group(bossGroup("pumpkin_king", config.pumpkinKingOptions));
        highlighting.group(bossGroup("ocean_prince", config.oceanPrinceOptions));
        highlighting.group(bossGroup("witch_queen", config.witchQueenOptions));
        highlighting.group(bossGroup("dragon_king", config.dragonKingOptions));
        highlighting.group(bossGroup("super_warden", config.superWardenOptions));
        highlighting.group(bossGroup("cursed_autism_father", config.cursedAFOptions));
        highlighting.group(bossGroup("cursed_zeddy1977", config.cursedZEDDY1977Options));
        highlighting.group(bossGroup("cursed_crankles", config.cursedCranklesOptions));
        highlighting.group(bossGroup("cursed_solphire", config.cursedSolphireOptions));
        highlighting.group(bossGroup("cursed_fun_mummy", config.cursedFunMummyOptions));
        highlighting.group(bossGroup("cursed_skylord_gamertag", config.cursedSkylordGamertagOptions));
        highlighting.group(bossGroup("tiny_terror", config.tinyTerrorOptions));
        highlighting.group(bossGroup("parched_king", config.parchedKingOptions));
        highlighting.group(bossGroup("frost_stray", config.frostStrayOptions));
        builder.category(highlighting.build());

        ConfigCategory.Builder themeColors = ConfigCategory.createBuilder()
                .name(tabName("\uE003", "config.darknessutils.category.theme_colors"));
        themeColors.option(themeColorOption("theme_primary_color", config.themePrimaryColor,
                () -> config.themePrimaryColor, value -> config.themePrimaryColor = value,
                "config.darknessutils.description.theme_primary_color"));
        themeColors.option(themeColorOption("theme_secondary_color", config.themeSecondaryColor,
                () -> config.themeSecondaryColor, value -> config.themeSecondaryColor = value,
                "config.darknessutils.description.theme_secondary_color"));
        themeColors.option(themeColorOption("theme_tertiary_color", config.themeTertiaryColor,
                () -> config.themeTertiaryColor, value -> config.themeTertiaryColor = value,
                "config.darknessutils.description.theme_tertiary_color"));
        builder.category(themeColors.build());


        return new DarknessConfigYACLScreen(builder.build(), parent, config);
    }

    private static final class DarknessConfigYACLScreen extends YACLScreen {
        private final DarknessModSettings settings;

        private DarknessConfigYACLScreen(YetAnotherConfigLib config, Screen parent, DarknessModSettings settings) {
            super(config, parent);
            this.settings = settings;
        }

        private static final int HEADER_HEIGHT = 20;
        private static final int TAB_BAR_HEIGHT = 24;

        @Override
        protected void init() {
            super.init();

            // YACL creates its tab bar at y=0. Replace it with the same bar positioned
            // below the header, then give the category tabs the matching content area.
            var previousTabBar = tabNavigationBar;
            removeWidget(previousTabBar);
            tabNavigationBar = new HeaderScrollableNavigationBar(
                    width,
                    tabManager,
                    previousTabBar.getTabs().stream()
                            .map(tab -> (dev.isxander.yacl3.gui.tab.TabExt) tab)
                            .toList()
            );
            addRenderableWidget(tabNavigationBar);

            tabArea = new net.minecraft.client.gui.navigation.ScreenRectangle(
                    0,
                    HEADER_HEIGHT + TAB_BAR_HEIGHT - 1,
                    width,
                    height - HEADER_HEIGHT - TAB_BAR_HEIGHT + 1
            );
            tabManager.setTabArea(tabArea);

            Component title = Component.translatable("config.darknessutils.title");
            net.minecraft.client.gui.components.StringWidget titleWidget =
                    new net.minecraft.client.gui.components.StringWidget(
                            0, 0, width, HEADER_HEIGHT, title, net.minecraft.client.Minecraft.getInstance().font
                    ) {
                        public void extractWidgetRenderState(
                                net.minecraft.client.gui.GuiGraphicsExtractor graphics,
                                int mouseX,
                                int mouseY,
                                float delta
                        ) {
                            drawTitle(graphics);
                        }

                        public void extractWidgetRenderState(
                                net.minecraft.client.gui.GuiGraphicsExtractor graphics
                        ) {
                            drawTitle(graphics);
                        }

                        private void drawTitle(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
                            graphics.centeredText(
                                    net.minecraft.client.Minecraft.getInstance().font,
                                    title,
                                    DarknessConfigYACLScreen.this.width / 2,
                                    6,
                                    0xFF000000 | settings.themePrimaryColor
                            );
                        }
                    };
            titleWidget.active = false;
            addRenderableWidget(titleWidget);
        }

        private static final class HeaderScrollableNavigationBar
                extends dev.isxander.yacl3.gui.tab.ScrollableNavigationBar {
            private HeaderScrollableNavigationBar(
                    int width,
                    net.minecraft.client.gui.components.tabs.TabManager tabManager,
                    Iterable<? extends dev.isxander.yacl3.gui.tab.TabExt> tabs
            ) {
                super(width, tabManager, tabs);
                setY(HEADER_HEIGHT);
                layout.setY(HEADER_HEIGHT);
            }

            @Override
            public boolean isMouseOver(double mouseX, double mouseY) {
                return mouseY >= HEADER_HEIGHT && mouseY <= HEADER_HEIGHT + TAB_BAR_HEIGHT;
            }
        }
    }

    private static OptionGroup warningGroup(String id, Supplier<Boolean> enabledGetter, Consumer<Boolean> enabledSetter,
                                             Supplier<Integer> thresholdGetter, Consumer<Integer> thresholdSetter,
                                             int defaultThreshold) {
        OptionGroup.Builder group = OptionGroup.createBuilder()
                .name(groupName("config.darknessutils.warning." + id));
        group.option(boolOption("enable_warning", true, enabledGetter, enabledSetter));
        group.option(sliderOption(id + "_threshold", defaultThreshold, 1, 100,
                thresholdGetter, thresholdSetter));
        return group.build();
    }


    private static OptionGroup warningSoundGroup(DarknessModSettings config) {
        OptionGroup.Builder group = OptionGroup.createBuilder()
                .name(groupName("config.darknessutils.warning.warning_sound"));
        group.option(boolOption("warning_sound_enabled", true,
                () -> config.warningSoundEnabled, value -> config.warningSoundEnabled = value));
        group.option(Option.<String>createBuilder()
                .name(label("warning_sound"))
                .description(OptionDescription.of(description("config.darknessutils.option.warning_sound.description")))
                .binding("minecraft:block.amethyst_block.chime",
                        () -> config.warningSound, value -> config.warningSound = value)
                .controller(option -> () -> new SoundDropdownController(option,
                        BuiltInRegistries.SOUND_EVENT.keySet().stream()
                                .map(Object::toString).sorted().toList()))
                .build());
        return group.build();
    }

    private static OptionGroup bossGroup(String id, BossOptions.Entry options) {
        OptionGroup.Builder group = OptionGroup.createBuilder()
                .name(groupName("config.darknessutils.boss." + id));
        group.option(boolOption("highlight_enabled", true,
                () -> options.isEnabled, value -> options.isEnabled = value));
        group.option(colorOption("highlight_color", options.color,
                () -> options.color, value -> options.color = value));
        return group.build();
    }

    private static Option<Boolean> boolOption(String id, boolean defaultValue,
                                               Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return Option.<Boolean>createBuilder()
                .name(label(id))
                .binding(defaultValue, getter, setter)
                .controller(TickBoxControllerBuilder::create)
                .build();
    }

    private static Option<Integer> sliderOption(String id, int defaultValue, int min, int max,
                                                 Supplier<Integer> getter, Consumer<Integer> setter) {
        return Option.<Integer>createBuilder()
                .name(label(id))
                .binding(defaultValue, getter, setter)
                .controller(option -> IntegerSliderControllerBuilder.create(option).range(min, max).step(1))
                .build();
    }

    private static Option<Color> themeColorOption(String id, int defaultValue,
                                                   Supplier<Integer> getter, Consumer<Integer> setter,
                                                   String descriptionKey) {
        return Option.<Color>createBuilder()
                .name(Component.translatable("config.darknessutils.option." + id))
                .description(OptionDescription.of(Component.translatable(descriptionKey)))
                .binding(new Color(defaultValue), () -> new Color(getter.get()),
                        color -> setter.accept(color.getRGB() & 0xFFFFFF))
                .controller(option -> ColorControllerBuilder.create(option).allowAlpha(false))
                .build();
    }

    private static Option<Color> colorOption(String id, int defaultValue,
                                              Supplier<Integer> getter, Consumer<Integer> setter) {
        return Option.<Color>createBuilder()
                .name(label(id))
                .binding(new Color(defaultValue), () -> new Color(getter.get()), color -> setter.accept(color.getRGB() & 0xFFFFFF))
                .controller(option -> ColorControllerBuilder.create(option).allowAlpha(false))
                .build();
    }

    /**
     * A searchable sound-event dropdown that matches every search term independently.
     * This lets users search by words in any order instead of requiring one exact
     * substring from the registry identifier.
     */
    private static final class SoundDropdownController extends DropdownStringController {
        private SoundDropdownController(Option<String> option, List<String> values) {
            super(option, values, false, false);
        }

        /**
         * Search text is not itself a sound ID. Accept it while typing, then resolve
         * it to a registered sound through getValidValue when the field is committed.
         */
        @Override
        public boolean isValueValid(String value) {
            return true;
        }

        @Override
        protected String getValidValue(String query, int offset) {
            if (offset == -1) return getString();

            return getAllowedValues(query).stream()
                    .filter(value -> matchesSoundSearch(value, query))
                    .sorted(soundSearchComparator(query))
                    .skip(offset)
                    .findFirst()
                    .orElseGet(this::getString);
        }

        @Override
        public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> widgetDimension) {
            return new SoundDropdownControllerElement(this, screen, widgetDimension);
        }
    }

    private static final class SoundDropdownControllerElement extends DropdownStringControllerElement {
        private final SoundDropdownController controller;

        private SoundDropdownControllerElement(SoundDropdownController controller, YACLScreen screen,
                                               Dimension<Integer> widgetDimension) {
            super(controller, screen, widgetDimension);
            this.controller = controller;
        }

        @Override
        public String getString(String soundId) {
            return soundDisplayName(soundId);
        }

        @Override
        public boolean matchingValue(String soundId) {
            return matchesSoundSearch(soundId, inputField);
        }

        @Override
        public List<String> computeMatchingValues() {
            return controller.getAllowedValues(inputField).stream()
                    .filter(value -> matchesSoundSearch(value, inputField))
                    .sorted(soundSearchComparator(inputField))
                    .toList();
        }
    }

    private static boolean matchesSoundSearch(String soundId, String query) {
        String normalizedQuery = normalizeSoundSearch(query);
        if (normalizedQuery.isBlank()) return true;

        String searchableText = normalizeSoundSearch(soundId + " " + soundDisplayName(soundId));
        for (String term : normalizedQuery.split("\\s+")) {
            if (!searchableText.contains(term)) return false;
        }
        return true;
    }

    private static String soundDisplayName(String soundId) {
        String path = soundId.substring(soundId.indexOf(':') + 1);
        String[] parts = path.split("[._/]+");
        int start = parts.length > 1 && List.of("block", "entity", "item", "ambient", "music", "ui")
                .contains(parts[0]) ? 1 : 0;

        StringBuilder name = new StringBuilder();
        for (int i = start; i < parts.length; i++) {
            String part = parts[i];
            if (part.equals("explode")) {
                part = "explosion";
            }
            if (part.endsWith("_block")) {
                part = part.substring(0, part.length() - "_block".length());
            }
            if (part.isBlank()) continue;
            if (!name.isEmpty()) name.append(' ');
            name.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) name.append(part.substring(1));
        }

        return name.isEmpty() ? soundId : name.toString();
    }

    private static Comparator<String> soundSearchComparator(String query) {
        String normalizedQuery = normalizeSoundSearch(query);
        return Comparator
                .comparingInt((String soundId) -> {
                    String normalizedSound = normalizeSoundSearch(soundId);
                    if (normalizedSound.equals(normalizedQuery)) return 0;
                    if (normalizedSound.startsWith(normalizedQuery)) return 1;
                    return 2;
                })
                .thenComparing(String.CASE_INSENSITIVE_ORDER);
    }

    private static String normalizeSoundSearch(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
    }

    private static Component tabName(String glyph, String translationKey) {
        Identifier font = Identifier.fromNamespaceAndPath("darknessutils", "icons");
        return Component.empty()
                .append(Component.literal(glyph)
                        .withStyle(style -> style.withFont(new FontDescription.Resource(font))))
                .append(Component.literal(" "))
                .append(Component.translatable(translationKey)
                        .withStyle(style -> style.withColor(TextColor.fromRgb(DarknessUtils.CONFIG.themeTertiaryColor))));
    }

    private static Component groupName(String translationKey) {
        return Component.translatable(translationKey)
                .withStyle(style -> style.withColor(TextColor.fromRgb(DarknessUtils.CONFIG.themeSecondaryColor)));
    }

    private static Component label(String id) {
        return Component.translatable("config.darknessutils.option." + id);
    }

    private static Component description(String translationKey) {
        return Component.translatable(translationKey);
    }
}