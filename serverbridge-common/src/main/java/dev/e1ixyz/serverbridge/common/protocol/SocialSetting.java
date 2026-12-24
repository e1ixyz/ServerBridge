package dev.e1ixyz.serverbridge.common.protocol;

import java.util.Locale;

/** Per-player network settings. All are on by default; the proxy only stores the ones switched off. */
public enum SocialSetting {
  MESSAGES("messages", "messagesDisabled"),
  TELEPORT_REQUESTS("teleports", "teleportRequestsDisabled"),
  JOIN_MESSAGES("joins", "joinMessagesHidden");

  private final String key;
  private final String storageKey;

  SocialSetting(String key, String storageKey) {
    this.key = key;
    this.storageKey = storageKey;
  }

  /** Name used in commands and placeholders. */
  public String key() {
    return key;
  }

  /** Name used in social-preferences.yml; true there means the setting is off. */
  public String storageKey() {
    return storageKey;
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
