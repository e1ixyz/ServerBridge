package dev.e1ixyz.serverbridge.paper;

import dev.e1ixyz.serverbridge.common.protocol.SocialSetting;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

/**
 * %serverbridge_&lt;setting&gt;% is the player's value ("on", "off", ...), empty until the proxy has sent it.
 * %serverbridge_servers_&lt;setting|all&gt;% lists the servers it applies to.
 */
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
    if (params.startsWith("servers_")) {
      return plugin.serversFor(params.substring("servers_".length()));
    }
    SocialSetting setting = SocialSetting.byKey(params);
    if (player == null || setting == null) {
      return null;
    }
    String value = plugin.socialSetting(player.getUniqueId(), setting);
    if (value == null) {
      return "";
    }
    // The menu capitalizes plain values; server names stay as they are.
    return setting != SocialSetting.JOIN_SERVER ? value : "&b" + (value.equals("last") ? "last server" : value);
  }
}
