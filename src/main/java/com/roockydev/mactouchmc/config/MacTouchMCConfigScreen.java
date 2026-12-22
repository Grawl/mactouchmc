package com.roockydev.mactouchmc.config;

import com.roockydev.mactouchmc.Lang;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import java.util.ArrayList;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MacTouchMCConfigScreen {
  public static Screen create(Screen parent) {
    return YetAnotherConfigLib.createBuilder()
        .title(Text.translatable("mactouchmc.config.title"))
        .category(
            ConfigCategory.createBuilder()
                .name(Text.translatable("mactouchmc.config.custom_buttons"))
                .option(
                    ListOption.<String>createBuilder()
                        .name(Text.translatable("mactouchmc.config.button_definitions"))
                        .description(
                            OptionDescription.of(
                                Text.translatable(
                                    "mactouchmc.config.button_definitions.description")))
                        .binding(
                            ModConfig.getInstance().buttonDefinitions,
                            () -> ModConfig.getInstance().buttonDefinitions,
                            newList ->
                                ModConfig.getInstance().buttonDefinitions =
                                    new ArrayList<>(newList))
                        .controller(opt -> StringControllerBuilder.create(opt))
                        .initial(Lang.tr("mactouchmc.config.new_button"))
                        .maximumNumberOfEntries(13)
                        .build())
                .build())
        .save(ModConfig::save)
        .build()
        .generateScreen(parent);
  }
}
