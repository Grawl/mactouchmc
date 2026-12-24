package com.roockydev.mactouchmc.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.thizzer.jtouchbar.common.Color;
import org.junit.jupiter.api.Test;

class ConfigParserTest {
  @Test
  void parsesColorInAllSupportedForms() {
    Color shortHex = ConfigParser.parseColor("FF0000");
    assertEquals(1.0F, shortHex.getRed());
    assertEquals(0.0F, shortHex.getGreen());
    assertEquals(0.0F, shortHex.getBlue());

    Color hashPrefix = ConfigParser.parseColor("#00FF00");
    assertEquals(0.0F, hashPrefix.getRed());
    assertEquals(1.0F, hashPrefix.getGreen());
    assertEquals(0.0F, hashPrefix.getBlue());

    Color hexPrefix = ConfigParser.parseColor("0x0000ff");
    assertEquals(0.0F, hexPrefix.getRed());
    assertEquals(0.0F, hexPrefix.getGreen());
    assertEquals(1.0F, hexPrefix.getBlue());
  }

  @Test
  void rejectsInvalidColors() {
    assertNull(ConfigParser.parseColor(null));
    assertNull(ConfigParser.parseColor(""));
    assertNull(ConfigParser.parseColor("GGGGGG"));
    assertNull(ConfigParser.parseColor("FFF"));
  }

  @Test
  void parsesFullDefinition() {
    TouchBarButtonConfig config = ConfigParser.parse("Swap Hands,lucide:gamepad-2,FF0000,TOGGLE,3");
    assertEquals("Swap Hands", config.name);
    assertEquals("lucide:gamepad-2", config.icon);
    assertEquals("FF0000", config.color);
    assertEquals(TouchBarButtonConfig.ActionType.TOGGLE, config.type);
    assertEquals(3, config.keyId);
  }

  @Test
  void usesDefaultsForMissingFields() {
    TouchBarButtonConfig config = ConfigParser.parse("Just a name");
    assertEquals("Just a name", config.name);
    assertEquals("lucide:eye", config.icon);
    assertEquals("FFFFFF", config.color);
    assertEquals(TouchBarButtonConfig.ActionType.PRESS, config.type);
    assertEquals(-1, config.keyId);
  }

  @Test
  void keepsCommasInsideTheName() {
    TouchBarButtonConfig config =
        ConfigParser.parse("Hello, world,lucide:gamepad-2,FF0000,PRESS,0");
    assertEquals("Hello, world", config.name);
    assertEquals("lucide:gamepad-2", config.icon);
    assertEquals(0, config.keyId);
  }

  @Test
  void ignoresKeyIdsOutsideTheAllowedRange() {
    TouchBarButtonConfig config =
        ConfigParser.parse("Out of range,lucide:gamepad-2,FF0000,PRESS,13");
    assertEquals("Out of range", config.name);
    assertEquals(-1, config.keyId);
  }

  @Test
  void keepsFieldsWhenTheTypeIsMisspelled() {
    TouchBarButtonConfig config = ConfigParser.parse("Name,lucide:gamepad-2,FF0000,PRESSX");
    assertEquals("Name", config.name);
    assertEquals("lucide:gamepad-2", config.icon);
    assertEquals("FF0000", config.color);
    assertEquals(TouchBarButtonConfig.ActionType.PRESS, config.type);
    assertEquals(-1, config.keyId);
  }

  @Test
  void keepsFieldsWhenTheKeyIdIsNotANumber() {
    TouchBarButtonConfig config = ConfigParser.parse("Name,lucide:gamepad-2,FF0000,PRESS,abc");
    assertEquals("Name", config.name);
    assertEquals("lucide:gamepad-2", config.icon);
    assertEquals("FF0000", config.color);
    assertEquals(TouchBarButtonConfig.ActionType.PRESS, config.type);
    assertEquals(-1, config.keyId);
  }

  @Test
  void acceptsLucidePixelIcons() {
    TouchBarButtonConfig config = ConfigParser.parse("Home,lucide:home,FF0000,PRESS,3");
    assertEquals("Home", config.name);
    assertEquals("lucide:home", config.icon);
    assertEquals("FF0000", config.color);
    assertEquals(3, config.keyId);
  }

  @Test
  void normalizesIconCase() {
    assertEquals("lucide:home", ConfigParser.parse("Home,LUCIDE:Home,FF0000,PRESS").icon);
    assertEquals("lucide:eye", ConfigParser.parse("Home,toggle_hud,FF0000,PRESS").icon);
  }

  @Test
  void keepsFieldsWhenTheTypeAndKeyIdAreBroken() {
    TouchBarButtonConfig config = ConfigParser.parse("Name,lucide:gamepad-2,FF0000,PRESSX,3");
    assertEquals("Name", config.name);
    assertEquals("lucide:gamepad-2", config.icon);
    assertEquals("FF0000", config.color);
    assertEquals(TouchBarButtonConfig.ActionType.PRESS, config.type);
    assertEquals(3, config.keyId);
  }

  @Test
  void dropsUnknownTokensAfterTheFields() {
    TouchBarButtonConfig typeTail = ConfigParser.parse("Name,lucide:gamepad-2,FF0000,PRESSX,abc");
    assertEquals("Name", typeTail.name);
    assertEquals("lucide:gamepad-2", typeTail.icon);
    assertEquals("FF0000", typeTail.color);
    assertEquals(TouchBarButtonConfig.ActionType.PRESS, typeTail.type);
    assertEquals(-1, typeTail.keyId);

    TouchBarButtonConfig extraTail =
        ConfigParser.parse("Name,lucide:gamepad-2,FF0000,PRESS,3,extra");
    assertEquals("Name", extraTail.name);
    assertEquals("lucide:gamepad-2", extraTail.icon);
    assertEquals("FF0000", extraTail.color);
    assertEquals(TouchBarButtonConfig.ActionType.PRESS, extraTail.type);
    assertEquals(3, extraTail.keyId);
  }

  @Test
  void usesDefaultIconForUnknownAndLegacyNames() {
    TouchBarButtonConfig swap = ConfigParser.parse("Name,GAME_SWAP_HANDS,FF0000,PRESS");
    assertEquals("lucide:eye", swap.icon);
    TouchBarButtonConfig hud = ConfigParser.parse("Name,TOGGLE_HUD,FF0000,PRESS");
    assertEquals("lucide:eye", hud.icon);
    TouchBarButtonConfig instagram = ConfigParser.parse("Name,pixel:instagram,FF0000,PRESS");
    assertEquals("lucide:eye", instagram.icon);
  }

  @Test
  void normalizesInvalidColors() {
    TouchBarButtonConfig config = ConfigParser.parse("Name,lucide:gamepad-2,notacolor,PRESS");
    assertEquals("Name", config.name);
    assertEquals("lucide:gamepad-2", config.icon);
    assertEquals("FFFFFF", config.color);
  }

  @Test
  void serializesBackToTheSameDefinition() {
    String definition = "Swap Hands,lucide:gamepad-2,FF0000,TOGGLE,3";
    assertEquals(definition, ConfigParser.serialize(ConfigParser.parse(definition)));
  }
}
