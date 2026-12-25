package dev.e1ixyz.serverbridge.common.protocol;

import java.util.List;
import java.util.Locale;

/**
 * Per-player settings that follow a player to every server. The first value is the default; the proxy only
 * stores the others. Changing a setting without naming a value moves to the next one in the list.
 */
public enum SocialSetting {
  MESSAGES("messages", "Private messages", "messagesDisabled", "on", "off"),
  TELEPORT_REQUESTS("teleports", "Teleport requests", "teleportRequestsDisabled", "on", "off"),
  JOIN_MESSAGES("joins", "Join messages", "joinMessagesHidden", "on", "off"),
  GLOW("glow", "Glow", null, "off", "on"),
  COORDS("coords", "Coords", null, "off", "on"),
  CLAIM_ALERTS("claimalerts", "Claim notifications", null, "on", "off"),
  LEADERBOARD("leaderboard", "Leaderboard", null, "leaderboard", "alliances", "off"),
  SILENT_CLAIMS("silentclaims", "Silent claims", null, "off", "on"),
  MAP("map", "Show on map", null, "on", "off"),
  /** Kept by ServerManager, which also decides the values: a server name or "last". */
  JOIN_SERVER("joinserver", "Join server", null);

  /** Sent by a backend that understands SOCIAL_STATE as written by this version. */
  public static final int PROTOCOL = 2;

  private final String key;
  private final String label;
  private final String legacyKey;
  private final List<String> values;

  SocialSetting(String key, String label, String legacyKey, String... values) {
    this.key = key;
    this.label = label;
    this.legacyKey = legacyKey;
    this.values = List.of(values);
  }

  /** Name used in commands, placeholders and social-preferences.yml. */
  public String key() {
    return key;
  }

  /** Name shown to players. */
  public String label() {
    return label;
  }

  /** The original "true means off" name in social-preferences.yml, or null. */
  public String legacyKey() {
    return legacyKey;
  }

  /** False for settings that live in another plugin and take any name as a value. */
  public boolean stored() {
    return !values.isEmpty();
  }

  public String defaultValue() {
    return stored() ? values.get(0) : "";
  }

  public String next(String current) {
    return values.get((values.indexOf(current) + 1) % values.size());
  }

  /** The matching value in its usual spelling, or null if this setting doesn't have it. */
  public String parse(String raw) {
    String wanted = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
    return values.contains(wanted) || (!stored() && wanted.matches("[a-z0-9_-]{1,64}")) ? wanted : null;
  }

  public static SocialSetting byKey(String raw) {
    if (raw != null) {
      String wanted = raw.trim().toLowerCase(Locale.ROOT);
      for (SocialSetting setting : values()) {
        if (setting.key.equals(wanted)) {
          return setting;
        }
      }
    }
    return null;
  }
}
