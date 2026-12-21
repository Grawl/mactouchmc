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
   private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("mactouchmc.json").toFile();
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static ModConfig INSTANCE;
   public List<String> buttonDefinitions = new ArrayList<>();

   public ModConfig() {
      this.buttonDefinitions.add(Lang.tr("mactouchmc.config.default_button_name") + ",GAME_SWAP_HANDS,FF0000,PRESS,0");
   }

   public static ModConfig getInstance() {
      if (INSTANCE == null) {
         load();
      }

      return INSTANCE;
   }

   public static void load() {
      if (CONFIG_FILE.exists()) {
         try (FileReader reader = new FileReader(CONFIG_FILE)) {
            INSTANCE = (ModConfig)GSON.fromJson(reader, ModConfig.class);
         } catch (IOException | JsonParseException error) {
            Logger.log(Level.ERROR, "Unable to read " + CONFIG_FILE.getName() + ": " + error.getMessage());
         }
      }

      if (INSTANCE == null) {
         INSTANCE = new ModConfig();
      }

      if (INSTANCE.buttonDefinitions == null) {
         INSTANCE.buttonDefinitions = new ArrayList<>();
      }

      validateIds();
   }

   public static void save() {
      validateIds();

      try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
         GSON.toJson(INSTANCE, writer);
      } catch (IOException var5) {
         var5.printStackTrace();
      }
   }

   private static void validateIds() {
      if (INSTANCE != null) {
         List<TouchBarButtonConfig> configs = new ArrayList<>();
         Set<Integer> usedIds = new HashSet<>();

         for (String def : INSTANCE.buttonDefinitions) {
            TouchBarButtonConfig config = ConfigParser.parse(def);
            if (config.keyId != -1 && (config.keyId < 0 || config.keyId > TouchBarButtonConfig.MAX_KEY_ID || usedIds.contains(config.keyId))) {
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

         INSTANCE.buttonDefinitions = new ArrayList<>();

         for (TouchBarButtonConfig configx : configs) {
            INSTANCE.buttonDefinitions.add(ConfigParser.serialize(configx));
         }
      }
   }
}
