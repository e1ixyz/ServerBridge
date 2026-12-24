package dev.e1ixyz.serverbridge.paper;

import dev.e1ixyz.serverbridge.common.protocol.SocialSetting;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

/** %serverbridge_messages%, %serverbridge_teleports% and %serverbridge_joins%: "on", "off", or empty if unknown. */
final class SocialPlaceholders extends PlaceholderExpansion {
  private final ServerBridgePaperPlugin plugin;

  SocialPlaceholders(ServerBridgePaperPlugin plugin) {
    this.plugin = plugin;
  }

  @Override
  public String getIdentifier() {
    return "serverbridge";
  }

  @Override
  public String getAuthor() {
    return "e1ixyz";
  }

  @Override
  public String getVersion() {
    return plugin.getPluginMeta().getVersion();
  }

  @Override
  public boolean persist() {
    return true;
  }

  @Override
  public String onRequest(OfflinePlayer player, String params) {
    SocialSetting setting = SocialSetting.byKey(params);
    if (player == null || setting == null) {
      return null;
    }
    Boolean enabled = plugin.socialSetting(player.getUniqueId(), setting);
    return enabled == null ? "" : enabled ? "on" : "off";
  }
}
