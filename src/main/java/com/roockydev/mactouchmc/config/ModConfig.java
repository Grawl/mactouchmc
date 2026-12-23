package com.roockydev.mactouchmc.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.roockydev.mactouchmc.Lang;
import com.roockydev.mactouchmc.Logger;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.logging.log4j.Level;

public class ModConfig {
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
  private static ModConfig INSTANCE;
  public List<String> buttonDefinitions = new ArrayList<>();
  public List<String> disabledActionButtons = new ArrayList<>();
  public String defaultTouchBar = "hotbar";

  public ModConfig() {
    this.buttonDefinitions.add(
        Lang.tr("mactouchmc.config.default_button_name")
            + ",pixel:arrows-horizontal,FF0000,PRESS,0");
  }

  private static File configFile() {
    return FabricLoader.getInstance().getConfigDir().resolve("mactouchmc.json").toFile();
  }

  public static ModConfig getInstance() {
    if (INSTANCE == null) {
      load();
    }

    return INSTANCE;
  }

  public static void load() {
    File configFile = configFile();
    if (configFile.exists()) {
      try (FileReader reader = new FileReader(configFile)) {
        INSTANCE = (ModConfig) GSON.fromJson(reader, ModConfig.class);
      } catch (IOException | JsonParseException error) {
        Logger.log(
            Level.ERROR, "Unable to read " + configFile.getName() + ": " + error.getMessage());
      }
    }

    if (INSTANCE == null) {
      INSTANCE = new ModConfig();
    }

    if (INSTANCE.buttonDefinitions == null) {
      INSTANCE.buttonDefinitions = new ArrayList<>();
    }

    if (INSTANCE.disabledActionButtons == null) {
      INSTANCE.disabledActionButtons = new ArrayList<>();
    }

    validateIds();
  }

  public static final List<String> DEFAULT_TOUCH_BARS =
      List.of("custom", "hotbar", "actions", "debug");

  /** Keeps one of the four supported default bars, or falls back to the in-game hotbar bar. */
  static String normalizeDefaultTouchBar(String mode) {
    return mode != null && DEFAULT_TOUCH_BARS.contains(mode) ? mode : "hotbar";
  }

  /** Stores the default Touch Bar mode and writes the config; the layout switch is driven by the caller. */
  public static void applyDefaultTouchBar(String mode) {
    if (INSTANCE == null) {
      load();
    }

    INSTANCE.defaultTouchBar = normalizeDefaultTouchBar(mode);
    save();
  }

  /** True unless the built-in action button was switched off in the action settings; all are on by default. */
  public static boolean isActionEnabled(String id) {
    if (INSTANCE == null) {
      load();
    }

    return INSTANCE.disabledActionButtons == null || !INSTANCE.disabledActionButtons.contains(id);
  }

  /** Stores the disabled built-in action ids, writes the config and refreshes the in-memory list. */
  public static void applyDisabledActions(List<String> ids) {
    if (INSTANCE == null) {
      load();
    }

    INSTANCE.disabledActionButtons = normalizeDisabledActions(ids);
    save();
  }

  /** Keeps known action ids only, removes duplicates and restores catalog order. */
  static List<String> normalizeDisabledActions(List<String> ids) {
    List<String> normalized = new ArrayList<>();
    if (ids == null) {
      return normalized;
    }

    for (ActionButton button : ActionButton.values()) {
      if (ids.contains(button.id())) {
        normalized.add(button.id());
      }
    }

    return normalized;
  }

  /** Replaces the button list with normalised definitions, writes the config and refreshes the in-memory list. */
  public static void applyDefinitions(List<String> definitions) {
    if (INSTANCE == null) {
      load();
    }

    INSTANCE.buttonDefinitions = normalizeDefinitions(definitions);
    save();
  }

  public static void save() {
    validateIds();

    try (FileWriter writer = new FileWriter(configFile())) {
      GSON.toJson(INSTANCE, writer);
    } catch (IOException error) {
      Logger.log(
          Level.ERROR, "Unable to write " + configFile().getName() + ": " + error.getMessage());
    }
  }

  private static void validateIds() {
    if (INSTANCE != null) {
      INSTANCE.buttonDefinitions = normalizeDefinitions(INSTANCE.buttonDefinitions);
      INSTANCE.disabledActionButtons = normalizeDisabledActions(INSTANCE.disabledActionButtons);
      INSTANCE.defaultTouchBar = normalizeDefaultTouchBar(INSTANCE.defaultTouchBar);
    }
  }

  /** Deduplicates explicit key ids, drops invalid ones and assigns the first free key id 0-12 to the rest. */
  static List<String> normalizeDefinitions(List<String> definitions) {
    List<TouchBarButtonConfig> configs = new ArrayList<>();
    Set<Integer> usedIds = new HashSet<>();

    for (String def : definitions) {
      if (configs.size() > TouchBarButtonConfig.MAX_KEY_ID) {
        break;
      }

      TouchBarButtonConfig config = ConfigParser.parse(def);
      if (config.keyId != -1
          && (config.keyId > TouchBarButtonConfig.MAX_KEY_ID || usedIds.contains(config.keyId))) {
        config.keyId = -1;
      }

      if (config.keyId != -1) {
        usedIds.add(config.keyId);
      }

      configs.add(config);
    }

    for (TouchBarButtonConfig config : configs) {
      if (config.keyId == -1) {
        int newId = 0;

        while (newId <= TouchBarButtonConfig.MAX_KEY_ID && usedIds.contains(newId)) {
          newId++;
        }

        if (newId <= TouchBarButtonConfig.MAX_KEY_ID) {
          config.keyId = newId;
          usedIds.add(newId);
        }
      }
    }

    List<String> normalized = new ArrayList<>();
    for (TouchBarButtonConfig config : configs) {
      normalized.add(ConfigParser.serialize(config));
    }

    return normalized;
  }
}
