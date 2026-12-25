package dev.e1ixyz.serverbridge.paper;

import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import dev.e1ixyz.serverbridge.common.protocol.BridgeMessageType;
import dev.e1ixyz.serverbridge.common.protocol.BridgeProtocol;
import dev.e1ixyz.serverbridge.common.protocol.SocialSetting;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Container;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRegisterChannelEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class ServerBridgePaperPlugin extends JavaPlugin implements Listener, PluginMessageListener {
  private static final MiniMessage MINI = MiniMessage.miniMessage();
  private static final String DEFAULT_PREFIX = "<dark_aqua>[ServerBridge] </dark_aqua>";
  private static final String DEFAULT_USAGE_PLAYER_MESSAGE = "<red>Usage: /<command> <player> <message></red>";
  private static final String DEFAULT_USAGE_REPLY_MESSAGE = "<red>Usage: /<command> <message></red>";
  private static final String DEFAULT_USAGE_PLAYER_TARGET = "<red>Usage: /<command> <player></red>";
  private static final String DEFAULT_USAGE_HOMES_PAGE = "<red>Usage: /<command> [page <number>]</red>";
  private static final String DEFAULT_USAGE_STASH = "<red>Usage: /<command></red>";
  private static final String DEFAULT_USAGE_STASH_LOG = "<red>Usage: /<command> [player] [page]</red>";
  private static final String DEFAULT_USAGE_STASH_RESET = "<red>Usage: /<command> <player> [deposit|withdraw|all]</red>";
  private static final String DEFAULT_SETTING_NO_PERMISSION = "<red>You don't have access to that setting.</red>";
  private static final String DEFAULT_USAGE_STASH_TOGGLE = "<red>Usage: /<command> [on|off]</red>";
  private static final String DEFAULT_BRIDGE_REQUEST_FAILED = "<red>Failed to send bridge request: <reason></red>";
  private static final String DEFAULT_STASH_DISABLED = "<red>The network stash is disabled on this server.</red>";
  private static final String DEFAULT_STASH_TITLE = "<dark_aqua>Network Stash</dark_aqua>";
  private static final String DEFAULT_STASH_NO_DEPOSIT_ITEM = "<red>Place one stack in the deposit slot first.</red>";
  private static final String DEFAULT_STASH_CONTAINER_BLOCKED = "<red>Container items cannot be placed in the network stash.</red>";
  private static final String DEFAULT_STASH_NO_WITHDRAW_SPACE = "<red>Clear inventory space before withdrawing that stack.</red>";
  private static final String DEFAULT_STASH_ACTION_PENDING = "<yellow>Please wait for the previous stash action to finish.</yellow>";
  private static final String DEFAULT_STASH_OVERFLOW_DROPPED = "<yellow>Your inventory filled up, so the withdrawn stack was dropped at your feet.</yellow>";
  private static final String DEFAULT_STASH_RETURNED_INPUT = "<yellow>The stash input item was returned to your inventory.</yellow>";
  private static final String DEFAULT_STASH_DROPPED_INPUT = "<yellow>Your inventory was full, so the stash input item was dropped at your feet.</yellow>";
  private static final String DEFAULT_STASH_DEPOSIT_INPUT_NAME = "<gold>Place Stack Here</gold>";
  private static final List<String> DEFAULT_STASH_DEPOSIT_INPUT_LORE = List.of(
      "<gray>Click this slot while holding the stack",
      "<gray>you want to add to your network stash."
  );
  private static final String DEFAULT_STASH_DEPOSIT_GUIDE_NAME = "<yellow>Deposit Guide</yellow>";
  private static final List<String> DEFAULT_STASH_DEPOSIT_GUIDE_LORE = List.of(
      "<gray>1. Put one stack in the slot on the left.",
      "<gray>2. Click Confirm Deposit."
  );
  private static final String DEFAULT_STASH_DEPOSIT_CONFIRM_NAME = "<green>Confirm Deposit</green>";
  private static final List<String> DEFAULT_STASH_DEPOSIT_CONFIRM_LORE = List.of(
      "<gray>Consumes one stack from the input slot.",
      "<gray>You can deposit only once per real day."
  );
  private static final String DEFAULT_STASH_DEPOSIT_AVAILABLE_NAME = "<green>Deposit Available</green>";
  private static final List<String> DEFAULT_STASH_DEPOSIT_AVAILABLE_LORE = List.of(
      "<gray>You can still deposit one stack today."
  );
  private static final String DEFAULT_STASH_DEPOSIT_USED_NAME = "<red>Deposit Used</red>";
  private static final List<String> DEFAULT_STASH_DEPOSIT_USED_LORE = List.of(
      "<gray>You already deposited one stack today."
  );
  private static final String DEFAULT_STASH_WITHDRAW_AVAILABLE_NAME = "<green>Withdraw Available</green>";
  private static final List<String> DEFAULT_STASH_WITHDRAW_AVAILABLE_LORE = List.of(
      "<gray>You can still withdraw one stack today."
  );
  private static final String DEFAULT_STASH_WITHDRAW_USED_NAME = "<red>Withdraw Used</red>";
  private static final List<String> DEFAULT_STASH_WITHDRAW_USED_LORE = List.of(
      "<gray>You already withdrew one stack today."
  );
  private static final String DEFAULT_STASH_SUMMARY_NAME = "<aqua>Personal Network Stash</aqua>";
  private static final List<String> DEFAULT_STASH_SUMMARY_LORE = List.of(
      "<gray>Used slots: <used>/<total>",
      "<gray>Deposit today: <deposit_status>",
      "<gray>Withdraw today: <withdraw_status>",
      "<gray>Resets at midnight <timezone>"
  );
  private static final String DEFAULT_STASH_FILLER_NAME = " ";
  private static final String ESSENTIALS_SILENT_JOIN_PERMISSION = "essentials.silentjoin";
  private static final String ESSENTIALS_SILENT_QUIT_PERMISSION = "essentials.silentquit";
  private static final byte STASH_ACTION_OPEN = 0;
  private static final byte STASH_ACTION_DEPOSIT = 1;
  private static final byte STASH_ACTION_WITHDRAW = 2;
  private static final Set<String> MSGTOGGLE_ALIASES = Set.of("msgtoggle", "emsgtoggle");
  private static final Set<String> IGNORE_ALIASES = Set.of("ignore", "eignore");
  private static final Set<String> UNIGNORE_ALIASES = Set.of(
      "unignore", "eunignore", "delignore", "edelignore", "remignore", "eremignore", "rmignore", "ermignore"
  );
  private static final Set<String> MSG_ALIASES = Set.of(
      "msg", "w", "m", "t", "pm", "emsg", "epm", "tell", "etell", "whisper", "ewhisper"
  );
  private static final Set<String> REPLY_ALIASES = Set.of("r", "er", "reply", "ereply");
  private static final Set<String> TPA_ALIASES = Set.of("tpa", "call", "ecall", "etpa", "tpask", "etpask");
  private static final Set<String> TPA_ALL_ALIASES = Set.of("tpaall", "etpaall");
  private static final Set<String> TPACANCEL_ALIASES = Set.of("tpacancel", "etpacancel");
  private static final Set<String> TPAHERE_ALIASES = Set.of("tpahere", "etpahere");
  private static final Set<String> TP_ACCEPT_ALIASES = Set.of("tpaccept", "etpaccept", "tpyes", "etpyes");
  private static final Set<String> TP_DENY_ALIASES = Set.of("tpdeny", "etpdeny", "tpno", "etpno");
  private static final Set<String> TP_ALIASES = Set.of("tp", "tele", "etele", "teleport", "eteleport", "etp", "tp2p", "etp2p");
  private static final Set<String> TPHERE_ALIASES = Set.of("tphere", "s", "etphere");
  private static final Set<String> HOME_ALIASES = Set.of("home", "ehome");
  private static final Set<String> HOMES_ALIASES = Set.of("homes", "ehomes", "listhomes");
  private static final Set<String> STASH_ALIASES = Set.of("stash", "networkstash", "networkec", "nec");
  private static final Set<String> STASH_LOG_ALIASES = Set.of("stashlog", "stashlogs");
  private static final Set<String> STASH_RESET_ALIASES = Set.of("stashreset");
  private static final Set<String> STASH_TOGGLE_ALIASES = Set.of("stashtoggle");

  private final ConcurrentMap<UUID, String> passthroughOnce = new ConcurrentHashMap<>();
  private final ConcurrentMap<String, NetworkPlayer> networkPlayers = new ConcurrentHashMap<>();
  private final ConcurrentMap<UUID, StashView> stashViews = new ConcurrentHashMap<>();
  private final Map<UUID, Map<SocialSetting, String>> socialStates = new java.util.concurrent.ConcurrentHashMap<>();
  private final Map<UUID, Boolean> sentSilent = new java.util.concurrent.ConcurrentHashMap<>();
  private volatile Map<String, String> settingServers = Map.of();
  private NamespacedKey guiItemMarkerKey;

  @Override
  public void onEnable() {
    saveDefaultConfig();
    reloadConfig();
    guiItemMarkerKey = new NamespacedKey(this, "gui-item");
    getServer().getPluginManager().registerEvents(this, this);
    getServer().getMessenger().registerOutgoingPluginChannel(this, BridgeProtocol.CHANNEL);
    getServer().getMessenger().registerIncomingPluginChannel(this, BridgeProtocol.CHANNEL, this);
    if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
      new SocialPlaceholders(this).register();
    }
    getServer().getScheduler().runTaskTimer(this, this::resyncSilentPermissions, 100L, 100L);
    getLogger().info("ServerBridge paper plugin enabled on channel " + BridgeProtocol.CHANNEL);
  }

  @Override
  public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
    if (!(sender instanceof Player player)) {
      sender.sendMessage("This command can only be used by players.");
      return true;
    }
    String commandName = command.getName().toLowerCase(Locale.ROOT);
    if (STASH_ALIASES.contains(commandName) || "stash".equals(commandName)) {
      return handleStashCommand(player, label, args);
    }
    if (STASH_LOG_ALIASES.contains(commandName)) {
      return handleStashLogCommand(player, label, args);
    }
    if (STASH_RESET_ALIASES.contains(commandName)) {
      return handleStashResetCommand(player, label, args);
    }
    if (STASH_TOGGLE_ALIASES.contains(commandName)) {
      return handleStashToggleCommand(player, label, args);
    }
    if ("networksetting".equals(commandName)) {
      return handleNetworkSettingCommand(player, args);
    }
    return false;
  }

  @Override
  public void onDisable() {
    getServer().getMessenger().unregisterOutgoingPluginChannel(this);
    getServer().getMessenger().unregisterIncomingPluginChannel(this);
    passthroughOnce.clear();
    networkPlayers.clear();
    stashViews.clear();
    socialStates.clear();
    sentSilent.clear();
  }

  @EventHandler(priority = EventPriority.HIGHEST)
  public void onPlayerJoin(PlayerJoinEvent event) {
    if (shouldSuppressLocalJoinLeaveMessages()) {
      event.joinMessage(null);
    }
    Player player = event.getPlayer();
    Bukkit.getScheduler().runTask(this, () -> syncPlayerState(player));
  }

  /**
   * Bukkit drops plugin messages to a player whose channel isn't registered yet, and on a slow-ticking
   * (hibernating) server that can still be the case a tick after they join. Sync again once it is; the
   * proxy only announces the first sync.
   */
  @EventHandler
  public void onChannelRegistered(PlayerRegisterChannelEvent event) {
    if (BridgeProtocol.CHANNEL.equals(event.getChannel())) {
      Player player = event.getPlayer();
      Bukkit.getScheduler().runTask(this, () -> syncPlayerState(player));
    }
  }

  @EventHandler(priority = EventPriority.HIGHEST)
  public void onPlayerQuit(PlayerQuitEvent event) {
    if (shouldSuppressLocalJoinLeaveMessages()) {
      event.quitMessage(null);
    }
    socialStates.remove(event.getPlayer().getUniqueId());
    sentSilent.remove(event.getPlayer().getUniqueId());
    StashView view = stashViews.get(event.getPlayer().getUniqueId());
    // ponytail: when a stash op is in flight (awaitingResponse) at quit, the pending deposit item is
    // intentionally NOT returned — returning it would dupe whenever the proxy actually committed.
    // The rare loss (proxy rejects/lags while the player is offline) can only be fully closed with a
    // deposit-commit / withdraw-delivery ack + idempotent redelivery protocol. Upgrade path if needed.
    cleanupStashView(event.getPlayer(), true, view != null && !view.awaitingResponse());
  }

  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onAsyncChat(AsyncChatEvent event) {
    Player player = event.getPlayer();
    Component rendered = event.renderer().render(player, player.displayName(), event.message(), player);
    String serialized = GsonComponentSerializer.gson().serialize(rendered);
    Bukkit.getScheduler().runTask(this, () -> {
      try {
        send(player, BridgeMessageType.CHAT_BROADCAST, out -> BridgeProtocol.writeString(out, serialized));
      } catch (IOException ex) {
        getLogger().warning("Failed to forward global chat: " + ex.getMessage());
      }
    });
  }

  @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
  public void onAsyncTabComplete(AsyncTabCompleteEvent event) {
    if (!networkPlayerCompletionsEnabled() || !event.isCommand() || !(event.getSender() instanceof Player player)) {
      return;
    }

    TabCompletionContext context = TabCompletionContext.parse(event.getBuffer());
    if (context == null || context.argumentIndex() != 0 || !supportsNetworkPlayerCompletion(context.baseCommand())) {
      return;
    }

    List<String> completions = buildPlayerCompletions(player, context.baseCommand(), context.currentToken());
    if (completions.isEmpty()) {
      return;
    }

    event.setCompletions(completions);
    event.setHandled(true);
  }

  @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
  public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
    Player player = event.getPlayer();
    CommandInvocation invocation = CommandInvocation.parse(event.getMessage());
    if (invocation == null) {
      return;
    }

    String bypass = passthroughOnce.get(player.getUniqueId());
    if (bypass != null && bypass.equalsIgnoreCase(invocation.baseCommand())) {
      passthroughOnce.remove(player.getUniqueId(), bypass);
      return;
    }

    String[] typedSetting = settingForCommand(invocation);
    if (typedSetting != null) {
      event.setCancelled(true);
      handleNetworkSettingCommand(player, typedSetting);
      return;
    }

    try {
      if (MSG_ALIASES.contains(invocation.baseCommand())) {
        if (invocation.args().length < 2) {
          player.sendMessage(localMessage("messages.usagePlayerMessage", DEFAULT_USAGE_PLAYER_MESSAGE, "command", invocation.label()));
          event.setCancelled(true);
          return;
        }
        event.setCancelled(true);
        send(player, BridgeMessageType.PRIVATE_MESSAGE, out -> {
          BridgeProtocol.writeString(out, invocation.args()[0]);
          BridgeProtocol.writeString(out, join(invocation.args(), 1));
        });
        return;
      }

      if (REPLY_ALIASES.contains(invocation.baseCommand())) {
        if (invocation.args().length < 1) {
          player.sendMessage(localMessage("messages.usageReplyMessage", DEFAULT_USAGE_REPLY_MESSAGE, "command", invocation.label()));
          event.setCancelled(true);
          return;
        }
        event.setCancelled(true);
        send(player, BridgeMessageType.PRIVATE_REPLY, out -> BridgeProtocol.writeString(out, join(invocation.args(), 0)));
        return;
      }

      if (MSGTOGGLE_ALIASES.contains(invocation.baseCommand())) {
        if (invocation.args().length > 1) {
          return;
        }
        if (invocation.args().length == 1 && !isOnOff(invocation.args()[0])) {
          return;
        }
        event.setCancelled(true);
        send(player, BridgeMessageType.MSG_TOGGLE, out -> BridgeProtocol.writeNullableString(out, firstArg(invocation)));
        return;
      }

      if (IGNORE_ALIASES.contains(invocation.baseCommand())) {
        if (invocation.args().length > 1) {
          player.sendMessage(localMessage("messages.usagePlayerTarget", DEFAULT_USAGE_PLAYER_TARGET, "command", invocation.label()));
          event.setCancelled(true);
          return;
        }
        event.setCancelled(true);
        send(player, BridgeMessageType.IGNORE_PLAYER, out -> {
          BridgeProtocol.writeString(out, firstArg(invocation) == null ? "" : firstArg(invocation));
          out.writeBoolean(false);
        });
        return;
      }

      if (UNIGNORE_ALIASES.contains(invocation.baseCommand())) {
        if (invocation.args().length < 1 || invocation.args().length > 1) {
          player.sendMessage(localMessage("messages.usagePlayerTarget", DEFAULT_USAGE_PLAYER_TARGET, "command", invocation.label()));
          event.setCancelled(true);
          return;
        }
        event.setCancelled(true);
        send(player, BridgeMessageType.IGNORE_PLAYER, out -> {
          BridgeProtocol.writeString(out, invocation.args()[0]);
          out.writeBoolean(true);
        });
        return;
      }

      if (TPA_ALIASES.contains(invocation.baseCommand())) {
        requireTarget(player, event, invocation, BridgeMessageType.TPA_REQUEST);
        return;
      }

      if (TPA_ALL_ALIASES.contains(invocation.baseCommand())) {
        event.setCancelled(true);
        send(player, BridgeMessageType.TPA_ALL, out -> {
        });
        return;
      }

      if (TPACANCEL_ALIASES.contains(invocation.baseCommand())) {
        event.setCancelled(true);
        send(player, BridgeMessageType.TP_CANCEL, out -> BridgeProtocol.writeNullableString(out, firstArg(invocation)));
        return;
      }

      if (TPAHERE_ALIASES.contains(invocation.baseCommand())) {
        requireTarget(player, event, invocation, BridgeMessageType.TPAHERE_REQUEST);
        return;
      }

      if (TP_ACCEPT_ALIASES.contains(invocation.baseCommand())) {
        event.setCancelled(true);
        send(player, BridgeMessageType.TP_ACCEPT, out -> BridgeProtocol.writeNullableString(out, firstArg(invocation)));
        return;
      }

      if (TP_DENY_ALIASES.contains(invocation.baseCommand())) {
        event.setCancelled(true);
        send(player, BridgeMessageType.TP_DENY, out -> BridgeProtocol.writeNullableString(out, firstArg(invocation)));
        return;
      }

      if (TP_ALIASES.contains(invocation.baseCommand())) {
        requireTarget(player, event, invocation, BridgeMessageType.TP_DIRECT);
        return;
      }

      if (TPHERE_ALIASES.contains(invocation.baseCommand())) {
        requireTarget(player, event, invocation, BridgeMessageType.TPHERE_DIRECT);
        return;
      }

      if (STASH_ALIASES.contains(invocation.baseCommand())) {
        event.setCancelled(true);
        handleStashCommand(player, invocation.label(), invocation.args());
        return;
      }

      if (HOME_ALIASES.contains(invocation.baseCommand())) {
        event.setCancelled(true);
        send(player, BridgeMessageType.HOME, out -> BridgeProtocol.writeNullableString(out, firstArg(invocation)));
        return;
      }

      if (HOMES_ALIASES.contains(invocation.baseCommand())) {
        if (invocation.args().length >= 1 && !isHomesPageRequest(invocation)) {
          event.setCancelled(true);
          send(player, BridgeMessageType.HOME, out -> BridgeProtocol.writeNullableString(out, firstArg(invocation)));
          return;
        }
        int page = parseHomesPage(invocation);
        if (page < 1) {
          player.sendMessage(localMessage("messages.usageHomesPage", DEFAULT_USAGE_HOMES_PAGE, "command", invocation.label()));
          event.setCancelled(true);
          return;
        }
        event.setCancelled(true);
        send(player, BridgeMessageType.HOMES, out -> out.writeInt(page));
      }
    } catch (IOException ex) {
      player.sendMessage(localMessage("messages.bridgeRequestFailed", DEFAULT_BRIDGE_REQUEST_FAILED, "reason", ex.getMessage()));
      event.setCancelled(true);
    }
  }

  @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
  public void onInventoryClick(InventoryClickEvent event) {
    if (!(event.getWhoClicked() instanceof Player player)) {
      return;
    }
    StashView view = stashViews.get(player.getUniqueId());
    if (view == null || event.getView().getTopInventory() != view.inventory()) {
      return;
    }

    int rawSlot = event.getRawSlot();
    if (rawSlot < 0) {
      return;
    }
    if (rawSlot >= view.inventory().getSize()) {
      // Clicks in the player's own inventory are allowed EXCEPT actions that reach into the
      // top (stash) inventory: shift-click (MOVE_TO_OTHER_INVENTORY) and double-click
      // (COLLECT_TO_CURSOR) both pull the real displayed stash stacks with no STASH_WITHDRAW,
      // which is an item dupe. Cancel those.
      if (event.isShiftClick() || event.getAction() == InventoryAction.COLLECT_TO_CURSOR) {
        event.setCancelled(true);
      }
      return;
    }

    if (rawSlot < view.stashSlots()) {
      event.setCancelled(true);
      handleStashWithdrawClick(player, view, rawSlot);
      return;
    }

    if (rawSlot == view.depositInputSlot()) {
      event.setCancelled(true);
      handleDepositInputClick(player, view, event);
      return;
    }

    event.setCancelled(true);
    if (rawSlot == view.depositConfirmSlot()) {
      handleStashDepositClick(player, view);
    }
  }

  @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
  public void onInventoryDrag(InventoryDragEvent event) {
    if (!(event.getWhoClicked() instanceof Player player)) {
      return;
    }
    StashView view = stashViews.get(player.getUniqueId());
    if (view == null || event.getView().getTopInventory() != view.inventory()) {
      return;
    }
    for (int rawSlot : event.getRawSlots()) {
      if (rawSlot < view.inventory().getSize()) {
        event.setCancelled(true);
        return;
      }
    }
  }

  @EventHandler(priority = EventPriority.MONITOR)
  public void onInventoryClose(InventoryCloseEvent event) {
    if (!(event.getPlayer() instanceof Player player)) {
      return;
    }
    StashView view = stashViews.get(player.getUniqueId());
    if (view == null || event.getInventory() != view.inventory()) {
      return;
    }
    if (view.awaitingResponse()) {
      view.closed(true);
      return;
    }
    cleanupStashView(player, true, true);
  }

  @Override
  public void onPluginMessageReceived(String channel, Player sourcePlayer, byte[] message) {
    if (!BridgeProtocol.CHANNEL.equals(channel)) {
      return;
    }

    try {
      BridgeProtocol.DecodedMessage decoded = BridgeProtocol.decode(message);
      switch (decoded.type()) {
        case EXECUTE_PLAYER_COMMAND -> {
          UUID playerUuid = BridgeProtocol.readUuid(decoded.in());
          String command = BridgeProtocol.readString(decoded.in());
          runPlayerCommand(playerUuid, command, 0);
        }
        case TELEPORT_TO_PLAYER -> {
          UUID movingPlayer = BridgeProtocol.readUuid(decoded.in());
          UUID targetPlayer = BridgeProtocol.readUuid(decoded.in());
          runTeleport(movingPlayer, targetPlayer, 0);
        }
        case NETWORK_PLAYER_SNAPSHOT -> updateNetworkPlayers(decoded.in().readInt(), decoded);
        case STASH_SYNC -> handleStashSync(sourcePlayer, decoded);
        case SOCIAL_STATE -> updateSocialState(sourcePlayer, decoded);
        default -> getLogger().warning("Ignoring unsupported backend-bound bridge packet " + decoded.type());
      }
    } catch (Exception ex) {
      getLogger().warning("Failed to process inbound proxy bridge packet: " + ex.getMessage());
    }
  }

  private void requireTarget(Player player, PlayerCommandPreprocessEvent event, CommandInvocation invocation, BridgeMessageType type) throws IOException {
    if (invocation.args().length < 1) {
      player.sendMessage(localMessage("messages.usagePlayerTarget", DEFAULT_USAGE_PLAYER_TARGET, "command", invocation.label()));
      event.setCancelled(true);
      return;
    }
    event.setCancelled(true);
    send(player, type, out -> BridgeProtocol.writeString(out, invocation.args()[0]));
  }

  private boolean handleStashCommand(Player player, String label, String[] args) {
    if (!stashEnabled()) {
      player.sendMessage(localMessage("messages.stashDisabled", DEFAULT_STASH_DISABLED));
      return true;
    }
    if (args.length != 0) {
      player.sendMessage(localMessage("messages.usageStash", DEFAULT_USAGE_STASH, "command", label == null ? "stash" : label));
      return true;
    }
    try {
      send(player, BridgeMessageType.STASH_OPEN, out -> {
      });
    } catch (IOException ex) {
      player.sendMessage(localMessage("messages.bridgeRequestFailed", DEFAULT_BRIDGE_REQUEST_FAILED, "reason", ex.getMessage()));
    }
    return true;
  }

  private boolean handleStashLogCommand(Player player, String label, String[] args) {
    String filter = null;
    int page = 1;
    if (args.length > 2) {
      player.sendMessage(localMessage("messages.usageStashLog", DEFAULT_USAGE_STASH_LOG, "command", label == null ? "stashlog" : label));
      return true;
    }
    if (args.length == 1) {
      Integer parsedPage = parsePositiveInteger(args[0]);
      if (parsedPage != null) {
        page = parsedPage;
      } else {
        filter = args[0];
      }
    } else if (args.length == 2) {
      filter = args[0];
      Integer parsedPage = parsePositiveInteger(args[1]);
      if (parsedPage == null) {
        player.sendMessage(localMessage("messages.usageStashLog", DEFAULT_USAGE_STASH_LOG, "command", label == null ? "stashlog" : label));
        return true;
      }
      page = parsedPage;
    }

    try {
      int finalPage = Math.max(1, page);
      String finalFilter = filter;
      send(player, BridgeMessageType.STASH_LOGS, out -> {
        BridgeProtocol.writeNullableString(out, finalFilter);
        out.writeInt(finalPage);
      });
    } catch (IOException ex) {
      player.sendMessage(localMessage("messages.bridgeRequestFailed", DEFAULT_BRIDGE_REQUEST_FAILED, "reason", ex.getMessage()));
    }
    return true;
  }

  private boolean handleStashResetCommand(Player player, String label, String[] args) {
    if (args.length < 1 || args.length > 2) {
      player.sendMessage(localMessage("messages.usageStashReset", DEFAULT_USAGE_STASH_RESET, "command", label == null ? "stashreset" : label));
      return true;
    }
    String scope = args.length == 1 ? "all" : args[1].toLowerCase(Locale.ROOT);
    if (!"all".equals(scope) && !"deposit".equals(scope) && !"withdraw".equals(scope)) {
      player.sendMessage(localMessage("messages.usageStashReset", DEFAULT_USAGE_STASH_RESET, "command", label == null ? "stashreset" : label));
      return true;
    }

    try {
      send(player, BridgeMessageType.STASH_RESET, out -> {
        BridgeProtocol.writeString(out, args[0]);
        BridgeProtocol.writeString(out, scope);
      });
    } catch (IOException ex) {
      player.sendMessage(localMessage("messages.bridgeRequestFailed", DEFAULT_BRIDGE_REQUEST_FAILED, "reason", ex.getMessage()));
    }
    return true;
  }

  /** /networksetting &lt;setting&gt; [value]. Menus use this; without a value it moves to the next one. */
  private boolean handleNetworkSettingCommand(Player player, String[] args) {
    SocialSetting setting = args.length < 1 ? null : SocialSetting.byKey(args[0]);
    if (setting == null || args.length > 2 || (args.length == 2 && setting.parse(args[1]) == null)) {
      return false;
    }
    changeSetting(player, setting, args.length == 2 ? args[1] : null);
    return true;
  }

  private void changeSetting(Player player, SocialSetting setting, String value) {
    String permission = getConfig().getString("networkSettings.permissions." + setting.key(), "");
    if (!permission.isBlank() && !player.hasPermission(permission)) {
      player.sendMessage(localMessage("messages.settingNoPermission", DEFAULT_SETTING_NO_PERMISSION));
      return;
    }
    try {
      send(player, BridgeMessageType.SOCIAL_SETTING, out -> {
        BridgeProtocol.writeString(out, setting.key());
        BridgeProtocol.writeNullableString(out, value);
      });
    } catch (IOException ex) {
      player.sendMessage(localMessage("messages.bridgeRequestFailed", DEFAULT_BRIDGE_REQUEST_FAILED, "reason", ex.getMessage()));
    }
  }

  /**
   * The /networksetting arguments a typed command such as "glow" or "dynmap hide" stands for
   * (networkSettings.commands), or null.
   */
  private String[] settingForCommand(CommandInvocation invocation) {
    ConfigurationSection commands = getConfig().getConfigurationSection("networkSettings.commands");
    if (commands == null) {
      return null;
    }
    String typed = (invocation.baseCommand() + " " + join(invocation.args(), 0)).trim().toLowerCase(Locale.ROOT);
    String setting = commands.getString(typed, "").trim();
    return setting.isEmpty() ? null : setting.split("\\s+");
  }

  private void updateSocialState(Player carrier, BridgeProtocol.DecodedMessage decoded) throws IOException {
    UUID playerUuid = BridgeProtocol.readUuid(decoded.in());
    String everywhere = BridgeProtocol.readString(decoded.in());
    int count = decoded.in().readInt();
    var state = new java.util.EnumMap<SocialSetting, String>(SocialSetting.class);
    var servers = new java.util.HashMap<String, String>();
    servers.put("all", everywhere);
    for (int index = 0; index < count; index++) {
      SocialSetting setting = SocialSetting.byKey(BridgeProtocol.readString(decoded.in()));
      String value = BridgeProtocol.readString(decoded.in());
      String appliesTo = BridgeProtocol.readString(decoded.in());
      if (setting != null && setting.parse(value) != null) {
        state.put(setting, setting.parse(value));
        servers.put(setting.key(), appliesTo);
      }
    }
    if (carrier == null || !carrier.getUniqueId().equals(playerUuid)) {
      return;
    }
    settingServers = Map.copyOf(servers);
    Map<SocialSetting, String> previous = socialStates.put(playerUuid, Map.copyOf(state));
    state.forEach((setting, value) -> {
      if (previous == null || !value.equals(previous.get(setting))) {
        applySetting(carrier, setting, value);
      }
    });
  }

  /**
   * Hands a setting to whatever implements it here, using the command in networkSettings.apply. That is either
   * one command with %value%, or a command per value. Servers without the feature leave it out.
   */
  private void applySetting(Player player, SocialSetting setting, String value) {
    String path = "networkSettings.apply." + setting.key();
    String command = getConfig().isConfigurationSection(path) ? getConfig().getString(path + "." + value) : getConfig().getString(path);
    if (command == null || command.isBlank()) {
      return;
    }
    // This sender has console rights, but its feedback doesn't reach the log or online staff.
    CommandSender quiet = Bukkit.createCommandSender(feedback -> { });
    try {
      if (!Bukkit.dispatchCommand(quiet, command.replace("%player%", player.getName()).replace("%value%", value))) {
        getLogger().warning("networkSettings.apply." + setting.key() + " isn't a command on this server: " + command);
      }
    } catch (org.bukkit.command.CommandException ex) {
      getLogger().warning("Could not apply " + setting.key() + " for " + player.getName() + ": " + ex.getMessage());
    }
  }

  /** The player's setting as last reported by the proxy, or null if the proxy hasn't said yet. */
  String socialSetting(UUID playerUuid, SocialSetting setting) {
    Map<SocialSetting, String> state = socialStates.get(playerUuid);
    return state == null ? null : state.get(setting);
  }

  /** The servers a setting applies to ("all" for every server), or "" until the proxy has said. */
  String serversFor(String key) {
    return settingServers.getOrDefault(key, "");
  }

  /** Silent join can be switched while online, and the proxy needs to know before the player leaves. */
  private void resyncSilentPermissions() {
    for (Player player : Bukkit.getOnlinePlayers()) {
      Boolean sent = sentSilent.get(player.getUniqueId());
      if (sent != null && sent != silent(player)) {
        syncPlayerState(player);
      }
    }
  }

  private boolean silent(Player player) {
    return hasSilentJoinPermission(player) && hasSilentLeavePermission(player);
  }

  private boolean handleStashToggleCommand(Player player, String label, String[] args) {
    if (args.length > 1) {
      player.sendMessage(localMessage("messages.usageStashToggle", DEFAULT_USAGE_STASH_TOGGLE, "command", label == null ? "stashtoggle" : label));
      return true;
    }
    String state = args.length == 0 ? null : args[0].toLowerCase(Locale.ROOT);
    if (state != null && !"on".equals(state) && !"off".equals(state)) {
      player.sendMessage(localMessage("messages.usageStashToggle", DEFAULT_USAGE_STASH_TOGGLE, "command", label == null ? "stashtoggle" : label));
      return true;
    }

    try {
      String finalState = state;
      send(player, BridgeMessageType.STASH_TOGGLE, out -> BridgeProtocol.writeNullableString(out, finalState));
    } catch (IOException ex) {
      player.sendMessage(localMessage("messages.bridgeRequestFailed", DEFAULT_BRIDGE_REQUEST_FAILED, "reason", ex.getMessage()));
    }
    return true;
  }

  private void send(Player player, BridgeMessageType type, BridgeProtocol.PacketWriter writer) throws IOException {
    byte[] payload = BridgeProtocol.encode(type, out -> {
      BridgeProtocol.writeUuid(out, player.getUniqueId());
      writer.write(out);
    });
    player.sendPluginMessage(this, BridgeProtocol.CHANNEL, payload);
  }

  private void runPlayerCommand(UUID playerUuid, String command, int attempt) {
    Player player = Bukkit.getPlayer(playerUuid);
    if (player == null) {
      if (attempt < 5) {
        Bukkit.getScheduler().runTaskLater(this, () -> runPlayerCommand(playerUuid, command, attempt + 1), 10L);
      }
      return;
    }

    String token = baseCommand(command);
    passthroughOnce.put(playerUuid, token);
    player.performCommand(command);
    // performCommand dispatches directly and does not fire PlayerCommandPreprocessEvent
    // on standard Paper, so the bypass token would otherwise leak and cause the player's
    // next manual command to be wrongly skipped. Clear it now; if the event did fire it
    // was already consumed during the synchronous call above and this is a no-op.
    passthroughOnce.remove(playerUuid, token);
  }

  private void runTeleport(UUID movingPlayerUuid, UUID targetPlayerUuid, int attempt) {
    Player moving = Bukkit.getPlayer(movingPlayerUuid);
    Player target = Bukkit.getPlayer(targetPlayerUuid);
    if (moving == null || target == null) {
      if (attempt < 5) {
        Bukkit.getScheduler().runTaskLater(this, () -> runTeleport(movingPlayerUuid, targetPlayerUuid, attempt + 1), 10L);
      }
      return;
    }

    if (!moving.getWorld().equals(target.getWorld())) {
      moving.teleport(target.getLocation());
      return;
    }
    moving.teleport(target);
  }

  private void syncPlayerState(Player player) {
    if (player == null || !player.isOnline()) {
      return;
    }
    try {
      send(player, BridgeMessageType.PLAYER_STATE_SYNC, out -> {
        out.writeBoolean(joinLeaveAnnouncementsEnabled());
        out.writeBoolean(hasSilentJoinPermission(player));
        out.writeBoolean(hasSilentLeavePermission(player));
        out.writeByte(SocialSetting.PROTOCOL);
      });
      sentSilent.put(player.getUniqueId(), silent(player));
    } catch (IOException ex) {
      getLogger().warning("Failed to sync player state for " + player.getName() + ": " + ex.getMessage());
    }
  }

  private void updateNetworkPlayers(int count, BridgeProtocol.DecodedMessage decoded) throws IOException {
    if (count < 0) {
      throw new IOException("Negative network player snapshot size: " + count);
    }
    // Parse fully into a temp map first; only swap in once the whole payload decoded cleanly, so a
    // truncated snapshot (EOFException mid-loop) doesn't leave completions empty/half-populated.
    var parsed = new java.util.HashMap<String, NetworkPlayer>();
    for (int index = 0; index < count; index++) {
      String username = BridgeProtocol.readString(decoded.in());
      String server = BridgeProtocol.readString(decoded.in());
      parsed.put(username.toLowerCase(Locale.ROOT), new NetworkPlayer(username, server));
    }
    networkPlayers.clear();
    networkPlayers.putAll(parsed);
  }

  private void handleStashSync(Player sourcePlayer, BridgeProtocol.DecodedMessage decoded) throws IOException {
    if (sourcePlayer == null) {
      return;
    }

    UUID sessionId = BridgeProtocol.readUuid(decoded.in());
    byte action = decoded.in().readByte();
    boolean success = decoded.in().readBoolean();
    byte[] withdrawnItem = BridgeProtocol.readNullableByteArray(decoded.in());
    int slotCount = decoded.in().readInt();
    if (slotCount <= 0 || slotCount % 9 != 0 || slotCount > 45) {
      throw new IOException("Invalid stash slot count: " + slotCount);
    }

    List<ItemStack> stashItems = new ArrayList<>(slotCount);
    for (int slot = 0; slot < slotCount; slot++) {
      stashItems.add(deserializeItem(BridgeProtocol.readNullableByteArray(decoded.in())));
    }

    String timezoneLabel = BridgeProtocol.readString(decoded.in());
    boolean depositAvailable = decoded.in().readBoolean();
    boolean withdrawAvailable = decoded.in().readBoolean();

    Bukkit.getScheduler().runTask(this, () -> applyStashSync(
        sourcePlayer.getUniqueId(),
        sessionId,
        action,
        success,
        withdrawnItem,
        stashItems,
        timezoneLabel,
        depositAvailable,
        withdrawAvailable
    ));
  }

  private void applyStashSync(UUID playerUuid, UUID sessionId, byte action, boolean success,
                              byte[] withdrawnItemBytes, List<ItemStack> stashItems, String timezoneLabel,
                              boolean depositAvailable, boolean withdrawAvailable) {
    Player player = Bukkit.getPlayer(playerUuid);
    if (player == null) {
      return;
    }

    StashView view = prepareStashView(player, sessionId, stashItems.size());
    view.depositAvailable(depositAvailable);
    view.withdrawAvailable(withdrawAvailable);
    view.awaitingResponse(false);

    refreshStashView(view, stashItems, timezoneLabel);

    if (action == STASH_ACTION_DEPOSIT) {
      ItemStack pendingDeposit = view.pendingDepositItem();
      view.pendingDepositItem(null);
      if (!success && !isEmpty(pendingDeposit)) {
        if (view.closed()) {
          returnInputItem(player, pendingDeposit, true);
        } else {
          renderDepositInputSlot(view, pendingDeposit);
        }
      }
    }

    if (action == STASH_ACTION_WITHDRAW && success) {
      ItemStack withdrawnItem = deserializeItem(withdrawnItemBytes);
      if (!isEmpty(withdrawnItem)) {
        giveOrDrop(player, withdrawnItem, "messages.stashOverflowDropped", DEFAULT_STASH_OVERFLOW_DROPPED);
      }
    }

    if (view.closed()) {
      cleanupStashView(player, true, true);
      return;
    }

    if (action == STASH_ACTION_OPEN || player.getOpenInventory().getTopInventory() != view.inventory()) {
      player.openInventory(view.inventory());
    }
  }

  private StashView prepareStashView(Player player, UUID sessionId, int stashSlots) {
    StashView existing = stashViews.get(player.getUniqueId());
    if (existing != null && existing.sessionId().equals(sessionId) && existing.stashSlots() == stashSlots) {
      return existing;
    }

    if (existing != null) {
      if (!isEmpty(existing.pendingDepositItem())) {
        returnInputItem(player, existing.pendingDepositItem(), false);
      }
      ItemStack inputItem = currentDepositInput(existing);
      if (!isEmpty(inputItem)) {
        returnInputItem(player, inputItem, false);
      }
    }

    StashInventoryHolder holder = new StashInventoryHolder(player.getUniqueId());
    Inventory inventory = Bukkit.createInventory(holder, stashSlots + 9,
        configuredComponent("stash.title", DEFAULT_STASH_TITLE));
    holder.inventory(inventory);
    StashView view = new StashView(
        sessionId,
        inventory,
        stashSlots,
        stashSlots,
        stashSlots + 1,
        stashSlots + 2,
        stashSlots + 3,
        stashSlots + 4,
        stashSlots + 5
    );
    stashViews.put(player.getUniqueId(), view);
    return view;
  }

  private void refreshStashView(StashView view, List<ItemStack> stashItems, String timezoneLabel) {
    ItemStack depositInput = currentDepositInput(view);
    int usedSlots = 0;
    for (int slot = 0; slot < view.stashSlots(); slot++) {
      ItemStack stack = slot < stashItems.size() ? stashItems.get(slot) : null;
      if (!isEmpty(stack)) {
        usedSlots++;
      }
      view.inventory().setItem(slot, isEmpty(stack) ? null : stack.clone());
    }

    for (int slot = view.stashSlots(); slot < view.inventory().getSize(); slot++) {
      view.inventory().setItem(slot, guiItem(
          slot == view.depositConfirmSlot() ? Material.LIME_STAINED_GLASS_PANE : Material.ORANGE_STAINED_GLASS_PANE,
          "stash.fillerName",
          DEFAULT_STASH_FILLER_NAME,
          null,
          List.of()
      ));
    }

    renderDepositInputSlot(view, depositInput);
    view.inventory().setItem(view.depositInfoSlot(), guiItem(
        Material.ARROW,
        "stash.depositGuideName",
        DEFAULT_STASH_DEPOSIT_GUIDE_NAME,
        "stash.depositGuideLore",
        DEFAULT_STASH_DEPOSIT_GUIDE_LORE
    ));
    view.inventory().setItem(view.depositConfirmSlot(), guiItem(
        Material.LIME_CONCRETE,
        "stash.depositConfirmName",
        DEFAULT_STASH_DEPOSIT_CONFIRM_NAME,
        "stash.depositConfirmLore",
        DEFAULT_STASH_DEPOSIT_CONFIRM_LORE
    ));
    view.inventory().setItem(view.depositStatusSlot(), view.depositAvailable()
        ? guiItem(
        Material.EMERALD,
        "stash.depositAvailableName",
        DEFAULT_STASH_DEPOSIT_AVAILABLE_NAME,
        "stash.depositAvailableLore",
        DEFAULT_STASH_DEPOSIT_AVAILABLE_LORE
    )
        : guiItem(
        Material.REDSTONE,
        "stash.depositUsedName",
        DEFAULT_STASH_DEPOSIT_USED_NAME,
        "stash.depositUsedLore",
        DEFAULT_STASH_DEPOSIT_USED_LORE
    ));
    view.inventory().setItem(view.withdrawStatusSlot(), view.withdrawAvailable()
        ? guiItem(
        Material.ENDER_PEARL,
        "stash.withdrawAvailableName",
        DEFAULT_STASH_WITHDRAW_AVAILABLE_NAME,
        "stash.withdrawAvailableLore",
        DEFAULT_STASH_WITHDRAW_AVAILABLE_LORE
    )
        : guiItem(
        Material.BARRIER,
        "stash.withdrawUsedName",
        DEFAULT_STASH_WITHDRAW_USED_NAME,
        "stash.withdrawUsedLore",
        DEFAULT_STASH_WITHDRAW_USED_LORE
    ));
    view.inventory().setItem(view.summarySlot(), guiItem(
        Material.BOOK,
        "stash.summaryName",
        DEFAULT_STASH_SUMMARY_NAME,
        "stash.summaryLore",
        DEFAULT_STASH_SUMMARY_LORE,
        "used", Integer.toString(usedSlots),
        "total", Integer.toString(view.stashSlots()),
        "deposit_status", view.depositAvailable() ? "available" : "used",
        "withdraw_status", view.withdrawAvailable() ? "available" : "used",
        "timezone", timezoneLabel == null || timezoneLabel.isBlank() ? "America/New_York" : timezoneLabel
    ));
  }

  private void handleStashDepositClick(Player player, StashView view) {
    if (view.awaitingResponse()) {
      player.sendMessage(localMessage("messages.stashActionPending", DEFAULT_STASH_ACTION_PENDING));
      return;
    }

    ItemStack input = currentDepositInput(view);
    if (isEmpty(input)) {
      player.sendMessage(localMessage("messages.stashNoDepositItem", DEFAULT_STASH_NO_DEPOSIT_ITEM));
      return;
    }
    if (isBlockedContainerItem(input)) {
      player.sendMessage(localMessage("messages.stashContainerBlocked", DEFAULT_STASH_CONTAINER_BLOCKED));
      return;
    }

    try {
      byte[] payload = input.serializeAsBytes();
      String itemSummary = describeItem(input);
      view.awaitingResponse(true);
      view.pendingDepositItem(input.clone());
      renderDepositInputSlot(view, null);
      send(player, BridgeMessageType.STASH_DEPOSIT, out -> {
        BridgeProtocol.writeUuid(out, view.sessionId());
        BridgeProtocol.writeByteArray(out, payload);
        BridgeProtocol.writeString(out, itemSummary);
      });
    } catch (IOException ex) {
      view.awaitingResponse(false);
      view.pendingDepositItem(null);
      renderDepositInputSlot(view, input);
      player.sendMessage(localMessage("messages.bridgeRequestFailed", DEFAULT_BRIDGE_REQUEST_FAILED, "reason", ex.getMessage()));
    }
  }

  private void handleStashWithdrawClick(Player player, StashView view, int slot) {
    if (view.awaitingResponse()) {
      player.sendMessage(localMessage("messages.stashActionPending", DEFAULT_STASH_ACTION_PENDING));
      return;
    }

    ItemStack stack = view.inventory().getItem(slot);
    if (isEmpty(stack)) {
      return;
    }
    if (!canFitInInventory(player, stack)) {
      player.sendMessage(localMessage("messages.stashNoWithdrawSpace", DEFAULT_STASH_NO_WITHDRAW_SPACE));
      return;
    }

    try {
      view.awaitingResponse(true);
      send(player, BridgeMessageType.STASH_WITHDRAW, out -> {
        BridgeProtocol.writeUuid(out, view.sessionId());
        out.writeInt(slot);
      });
    } catch (IOException ex) {
      view.awaitingResponse(false);
      player.sendMessage(localMessage("messages.bridgeRequestFailed", DEFAULT_BRIDGE_REQUEST_FAILED, "reason", ex.getMessage()));
    }
  }

  private void cleanupStashView(Player player, boolean notifyProxy, boolean returnInput) {
    if (player == null) {
      return;
    }
    StashView view = stashViews.remove(player.getUniqueId());
    if (view == null) {
      return;
    }

    if (notifyProxy) {
      sendStashClose(player, view.sessionId());
    }

    if (!returnInput) {
      return;
    }

    if (!isEmpty(view.pendingDepositItem())) {
      returnInputItem(player, view.pendingDepositItem(), true);
      view.pendingDepositItem(null);
    }

    ItemStack input = currentDepositInput(view);
    if (!isEmpty(input)) {
      renderDepositInputSlot(view, null);
      returnInputItem(player, input, true);
    }
  }

  private void sendStashClose(Player player, UUID sessionId) {
    try {
      send(player, BridgeMessageType.STASH_CLOSE, out -> BridgeProtocol.writeUuid(out, sessionId));
    } catch (IOException ex) {
      getLogger().warning("Failed to close stash session for " + player.getName() + ": " + ex.getMessage());
    }
  }

  private void handleDepositInputClick(Player player, StashView view, InventoryClickEvent event) {
    if (view.awaitingResponse()) {
      player.sendMessage(localMessage("messages.stashActionPending", DEFAULT_STASH_ACTION_PENDING));
      return;
    }
    if (event.isShiftClick()) {
      return;
    }
    ClickType click = event.getClick();
    InventoryAction action = event.getAction();
    if (click == ClickType.NUMBER_KEY || click == ClickType.SWAP_OFFHAND || click == ClickType.DOUBLE_CLICK) {
      return;
    }
    if (action == InventoryAction.NOTHING) {
      return;
    }

    ItemStack currentInput = currentDepositInput(view);
    ItemStack cursor = event.getCursor();

    if (isEmpty(cursor)) {
      if (isEmpty(currentInput)) {
        return;
      }
      player.setItemOnCursor(currentInput.clone());
      renderDepositInputSlot(view, null);
      return;
    }

    if (isEmpty(currentInput)) {
      renderDepositInputSlot(view, cursor.clone());
      player.setItemOnCursor(null);
      return;
    }

    renderDepositInputSlot(view, cursor.clone());
    player.setItemOnCursor(currentInput.clone());
  }

  private boolean canFitInInventory(Player player, ItemStack stack) {
    if (isEmpty(stack)) {
      return true;
    }
    ItemStack[] contents = Arrays.copyOf(player.getInventory().getStorageContents(),
        player.getInventory().getStorageContents().length);
    int remaining = stack.getAmount();
    for (int slot = 0; slot < contents.length; slot++) {
      ItemStack existing = contents[slot];
      if (isEmpty(existing)) {
        return true;
      }
      if (!existing.isSimilar(stack)) {
        continue;
      }
      remaining -= Math.max(0, existing.getMaxStackSize() - existing.getAmount());
      if (remaining <= 0) {
        return true;
      }
    }
    return false;
  }

  private boolean isBlockedContainerItem(ItemStack stack) {
    if (isEmpty(stack)) {
      return false;
    }
    Material type = stack.getType();
    if (type == Material.BUNDLE
        || type == Material.CHEST
        || type == Material.TRAPPED_CHEST
        || type == Material.BARREL
        || type == Material.HOPPER
        || type == Material.DROPPER
        || type == Material.DISPENSER
        || type == Material.FURNACE
        || type == Material.BLAST_FURNACE
        || type == Material.SMOKER
        || type == Material.BREWING_STAND
        || type == Material.CHISELED_BOOKSHELF
        || type == Material.CHEST_MINECART
        || type == Material.HOPPER_MINECART
        || type == Material.FURNACE_MINECART
        || type == Material.SHULKER_BOX
        || type.name().endsWith("_SHULKER_BOX")) {
      return true;
    }
    return stack.getItemMeta() instanceof BlockStateMeta blockStateMeta
        && blockStateMeta.getBlockState() instanceof Container;
  }

  private String describeItem(ItemStack stack) {
    if (isEmpty(stack)) {
      return "unknown item";
    }
    ItemMeta meta = stack.getItemMeta();
    String name = meta != null && meta.hasDisplayName()
        ? PlainTextComponentSerializer.plainText().serialize(meta.displayName())
        : prettifyMaterial(stack.getType());
    String trimmed = name == null ? "" : name.trim();
    if (trimmed.isEmpty()) {
      trimmed = prettifyMaterial(stack.getType());
    }
    return trimmed + " x" + stack.getAmount();
  }

  private String prettifyMaterial(Material material) {
    String[] parts = material.name().toLowerCase(Locale.ROOT).split("_");
    StringBuilder builder = new StringBuilder();
    for (String part : parts) {
      if (part.isEmpty()) {
        continue;
      }
      if (builder.length() > 0) {
        builder.append(' ');
      }
      builder.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
    }
    return builder.toString();
  }

  private Integer parsePositiveInteger(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    try {
      int parsed = Integer.parseInt(value);
      return parsed > 0 ? parsed : null;
    } catch (NumberFormatException ex) {
      return null;
    }
  }

  private void giveOrDrop(Player player, ItemStack stack, String overflowPath, String overflowFallback) {
    if (isEmpty(stack)) {
      return;
    }
    Map<Integer, ItemStack> leftover = player.getInventory().addItem(stack);
    if (!leftover.isEmpty()) {
      for (ItemStack value : leftover.values()) {
        if (!isEmpty(value)) {
          player.getWorld().dropItemNaturally(player.getLocation(), value);
        }
      }
      player.sendMessage(localMessage(overflowPath, overflowFallback));
    }
  }

  private void returnInputItem(Player player, ItemStack stack, boolean notify) {
    if (isEmpty(stack)) {
      return;
    }
    Map<Integer, ItemStack> leftover = player.getInventory().addItem(stack);
    if (leftover.isEmpty()) {
      if (notify) {
        player.sendMessage(localMessage("messages.stashReturnedInput", DEFAULT_STASH_RETURNED_INPUT));
      }
      return;
    }

    for (ItemStack value : leftover.values()) {
      if (!isEmpty(value)) {
        player.getWorld().dropItemNaturally(player.getLocation(), value);
      }
    }
    if (notify) {
      player.sendMessage(localMessage("messages.stashDroppedInput", DEFAULT_STASH_DROPPED_INPUT));
    }
  }

  private ItemStack deserializeItem(byte[] itemBytes) {
    if (itemBytes == null || itemBytes.length == 0) {
      return null;
    }
    try {
      return ItemStack.deserializeBytes(itemBytes);
    } catch (Exception ex) {
      getLogger().warning("Failed to deserialize stash item payload: " + ex.getMessage());
      return null;
    }
  }

  private boolean isEmpty(ItemStack stack) {
    return stack == null || stack.getType().isAir() || stack.getAmount() <= 0;
  }

  private ItemStack currentDepositInput(StashView view) {
    ItemStack stack = view.inventory().getItem(view.depositInputSlot());
    return isDepositPlaceholder(stack) ? null : stack;
  }

  private void renderDepositInputSlot(StashView view, ItemStack stack) {
    if (isEmpty(stack)) {
      view.inventory().setItem(view.depositInputSlot(), depositPlaceholderItem());
      return;
    }
    view.inventory().setItem(view.depositInputSlot(), stack.clone());
  }

  private ItemStack depositPlaceholderItem() {
    return guiMarkedItem(
        Material.YELLOW_STAINED_GLASS_PANE,
        "stash.depositInputName",
        DEFAULT_STASH_DEPOSIT_INPUT_NAME,
        "stash.depositInputLore",
        DEFAULT_STASH_DEPOSIT_INPUT_LORE,
        "deposit-placeholder"
    );
  }

  private boolean isDepositPlaceholder(ItemStack stack) {
    if (isEmpty(stack) || guiItemMarkerKey == null || !stack.hasItemMeta()) {
      return false;
    }
    String marker = stack.getItemMeta().getPersistentDataContainer().get(guiItemMarkerKey, PersistentDataType.STRING);
    return "deposit-placeholder".equals(marker);
  }

  private ItemStack guiItem(Material material, String namePath, String fallbackName,
                            String lorePath, List<String> fallbackLore, String... placeholders) {
    ItemStack item = new ItemStack(material);
    item.editMeta(meta -> applyGuiMeta(meta, namePath, fallbackName, lorePath, fallbackLore, null, placeholders));
    return item;
  }

  private ItemStack guiMarkedItem(Material material, String namePath, String fallbackName,
                                  String lorePath, List<String> fallbackLore, String marker, String... placeholders) {
    ItemStack item = new ItemStack(material);
    item.editMeta(meta -> applyGuiMeta(meta, namePath, fallbackName, lorePath, fallbackLore, marker, placeholders));
    return item;
  }

  private void applyGuiMeta(ItemMeta meta, String namePath, String fallbackName,
                            String lorePath, List<String> fallbackLore, String marker, String... placeholders) {
    meta.displayName(configuredComponent(namePath, fallbackName, placeholders));
    List<Component> lore = configuredLore(lorePath, fallbackLore, placeholders);
    if (!lore.isEmpty()) {
      meta.lore(lore);
    }
    if (marker != null && guiItemMarkerKey != null) {
      meta.getPersistentDataContainer().set(guiItemMarkerKey, PersistentDataType.STRING, marker);
    }
    meta.addItemFlags(ItemFlag.values());
  }

  private Component configuredComponent(String path, String fallback, String... placeholders) {
    String value = path == null ? fallback : getConfig().getString(path, fallback);
    return MINI.deserialize(value == null ? "" : value, placeholders(placeholders));
  }

  private List<Component> configuredLore(String path, List<String> fallback, String... placeholders) {
    List<String> lines = path == null ? List.of() : getConfig().getStringList(path);
    if ((lines == null || lines.isEmpty()) && fallback != null) {
      lines = fallback;
    }
    if (lines == null || lines.isEmpty()) {
      return List.of();
    }
    List<Component> lore = new ArrayList<>(lines.size());
    for (String line : lines) {
      lore.add(MINI.deserialize(line == null ? "" : line, placeholders(placeholders)));
    }
    return lore;
  }

  private boolean networkPlayerCompletionsEnabled() {
    return getConfig().getBoolean("networkPlayerCompletions", true);
  }

  private boolean stashEnabled() {
    return getConfig().getBoolean("stash.enabled", true);
  }

  private boolean joinLeaveAnnouncementsEnabled() {
    return getConfig().getBoolean("joinLeaveAnnouncements.enabled", true);
  }

  private boolean hasSilentJoinPermission(Player player) {
    return player.hasPermission(ESSENTIALS_SILENT_JOIN_PERMISSION);
  }

  private boolean hasSilentLeavePermission(Player player) {
    return player.hasPermission(ESSENTIALS_SILENT_QUIT_PERMISSION);
  }

  private boolean shouldSuppressLocalJoinLeaveMessages() {
    return joinLeaveAnnouncementsEnabled()
        && getConfig().getBoolean("joinLeaveAnnouncements.suppressLocalMessages", true);
  }

  private boolean supportsNetworkPlayerCompletion(String baseCommand) {
    return MSG_ALIASES.contains(baseCommand)
        || IGNORE_ALIASES.contains(baseCommand)
        || UNIGNORE_ALIASES.contains(baseCommand)
        || STASH_LOG_ALIASES.contains(baseCommand)
        || STASH_RESET_ALIASES.contains(baseCommand)
        || TPA_ALIASES.contains(baseCommand)
        || TPACANCEL_ALIASES.contains(baseCommand)
        || TPAHERE_ALIASES.contains(baseCommand)
        || TP_ACCEPT_ALIASES.contains(baseCommand)
        || TP_DENY_ALIASES.contains(baseCommand)
        || TP_ALIASES.contains(baseCommand)
        || TPHERE_ALIASES.contains(baseCommand);
  }

  private List<String> buildPlayerCompletions(Player sender, String baseCommand, String token) {
    String loweredToken = token == null ? "" : token.toLowerCase(Locale.ROOT);
    LinkedHashSet<String> suggestions = new LinkedHashSet<>();
    if ((TP_ACCEPT_ALIASES.contains(baseCommand) || TP_DENY_ALIASES.contains(baseCommand))
        && "*".startsWith(loweredToken)) {
      suggestions.add("*");
    }
    // getOnlinePlayers() is a live view; this runs on the async tab-complete thread, so a concurrent
    // join/quit can throw CME. The network snapshot below already covers online players network-wide.
    try {
      for (Player online : Bukkit.getOnlinePlayers()) {
        addPlayerCompletion(suggestions, sender, online.getName(), loweredToken);
      }
    } catch (java.util.ConcurrentModificationException ignored) {
      // fall through; networkPlayers still supplies completions
    }
    for (NetworkPlayer networkPlayer : networkPlayers.values()) {
      addPlayerCompletion(suggestions, sender, networkPlayer.username(), loweredToken);
    }

    List<String> names = new ArrayList<>();
    for (String suggestion : suggestions) {
      if (!"*".equals(suggestion)) {
        names.add(suggestion);
      }
    }
    names.sort(String.CASE_INSENSITIVE_ORDER);

    List<String> ordered = new ArrayList<>();
    if (suggestions.contains("*")) {
      ordered.add("*");
    }
    ordered.addAll(names);
    return ordered;
  }

  private void addPlayerCompletion(Set<String> suggestions, Player sender, String candidate, String loweredToken) {
    if (candidate == null || candidate.isBlank() || candidate.equalsIgnoreCase(sender.getName())) {
      return;
    }
    if (!loweredToken.isEmpty() && !candidate.toLowerCase(Locale.ROOT).startsWith(loweredToken)) {
      return;
    }
    suggestions.add(candidate);
  }

  private boolean isOnOff(String value) {
    return "on".equalsIgnoreCase(value) || "off".equalsIgnoreCase(value);
  }

  private boolean isHomesPageRequest(CommandInvocation invocation) {
    return invocation.args().length >= 1 && "page".equalsIgnoreCase(invocation.args()[0]);
  }

  private int parseHomesPage(CommandInvocation invocation) {
    if (invocation.args().length == 0) {
      return 1;
    }
    if (!isHomesPageRequest(invocation) || invocation.args().length != 2) {
      return -1;
    }
    try {
      return Integer.parseInt(invocation.args()[1]);
    } catch (NumberFormatException ex) {
      return -1;
    }
  }

  private Component localMessage(String path, String fallback, String... placeholders) {
    String prefix = getConfig().getString("prefix", DEFAULT_PREFIX);
    String message = getConfig().getString(path, fallback);
    return MINI.deserialize((prefix == null ? "" : prefix) + (message == null ? "" : message), placeholders(placeholders));
  }

  private TagResolver[] placeholders(String... placeholders) {
    if (placeholders == null || placeholders.length == 0) {
      return new TagResolver[0];
    }
    TagResolver[] resolvers = new TagResolver[placeholders.length / 2];
    int index = 0;
    for (int i = 0; i + 1 < placeholders.length; i += 2) {
      resolvers[index++] = Placeholder.unparsed(placeholders[i], placeholders[i + 1] == null ? "" : placeholders[i + 1]);
    }
    if (index == resolvers.length) {
      return resolvers;
    }
    TagResolver[] trimmed = new TagResolver[index];
    System.arraycopy(resolvers, 0, trimmed, 0, index);
    return trimmed;
  }

  private String firstArg(CommandInvocation invocation) {
    return invocation.args().length == 0 ? null : invocation.args()[0];
  }

  private String join(String[] values, int startIndex) {
    StringBuilder builder = new StringBuilder();
    for (int i = startIndex; i < values.length; i++) {
      if (builder.length() > 0) {
        builder.append(' ');
      }
      builder.append(values[i]);
    }
    return builder.toString();
  }

  private String baseCommand(String command) {
    String trimmed = command == null ? "" : command.trim();
    if (trimmed.startsWith("/")) {
      trimmed = trimmed.substring(1);
    }
    int space = trimmed.indexOf(' ');
    String label = space >= 0 ? trimmed.substring(0, space) : trimmed;
    int colon = label.lastIndexOf(':');
    if (colon >= 0) {
      label = label.substring(colon + 1);
    }
    return label.toLowerCase(Locale.ROOT);
  }

  private static final class StashInventoryHolder implements InventoryHolder {
    private final UUID playerUuid;
    private Inventory inventory;

    private StashInventoryHolder(UUID playerUuid) {
      this.playerUuid = playerUuid;
    }

    @Override
    public Inventory getInventory() {
      return inventory;
    }

    private void inventory(Inventory inventory) {
      this.inventory = inventory;
    }

    @SuppressWarnings("unused")
    private UUID playerUuid() {
      return playerUuid;
    }
  }

  private static final class StashView {
    private final UUID sessionId;
    private final Inventory inventory;
    private final int stashSlots;
    private final int depositInputSlot;
    private final int depositConfirmSlot;
    private final int depositInfoSlot;
    private final int depositStatusSlot;
    private final int summarySlot;
    private final int withdrawStatusSlot;
    private volatile boolean depositAvailable;
    private volatile boolean withdrawAvailable;
    private volatile boolean awaitingResponse;
    private volatile boolean closed;
    private volatile ItemStack pendingDepositItem;

    private StashView(UUID sessionId, Inventory inventory, int stashSlots, int depositInputSlot,
                      int depositConfirmSlot, int depositInfoSlot, int depositStatusSlot,
                      int summarySlot, int withdrawStatusSlot) {
      this.sessionId = sessionId;
      this.inventory = inventory;
      this.stashSlots = stashSlots;
      this.depositInputSlot = depositInputSlot;
      this.depositConfirmSlot = depositConfirmSlot;
      this.depositInfoSlot = depositInfoSlot;
      this.depositStatusSlot = depositStatusSlot;
      this.summarySlot = summarySlot;
      this.withdrawStatusSlot = withdrawStatusSlot;
    }

    private UUID sessionId() {
      return sessionId;
    }

    private Inventory inventory() {
      return inventory;
    }

    private int stashSlots() {
      return stashSlots;
    }

    private int depositInputSlot() {
      return depositInputSlot;
    }

    private int depositConfirmSlot() {
      return depositConfirmSlot;
    }

    private int depositInfoSlot() {
      return depositInfoSlot;
    }

    private int depositStatusSlot() {
      return depositStatusSlot;
    }

    private int summarySlot() {
      return summarySlot;
    }

    private int withdrawStatusSlot() {
      return withdrawStatusSlot;
    }

    private boolean depositAvailable() {
      return depositAvailable;
    }

    private void depositAvailable(boolean depositAvailable) {
      this.depositAvailable = depositAvailable;
    }

    private boolean withdrawAvailable() {
      return withdrawAvailable;
    }

    private void withdrawAvailable(boolean withdrawAvailable) {
      this.withdrawAvailable = withdrawAvailable;
    }

    private boolean awaitingResponse() {
      return awaitingResponse;
    }

    private void awaitingResponse(boolean awaitingResponse) {
      this.awaitingResponse = awaitingResponse;
    }

    private boolean closed() {
      return closed;
    }

    private void closed(boolean closed) {
      this.closed = closed;
    }

    private ItemStack pendingDepositItem() {
      return pendingDepositItem;
    }

    private void pendingDepositItem(ItemStack pendingDepositItem) {
      this.pendingDepositItem = pendingDepositItem;
    }
  }

  private record TabCompletionContext(String baseCommand, int argumentIndex, String currentToken) {
    private static TabCompletionContext parse(String raw) {
      if (raw == null || raw.isBlank() || !raw.startsWith("/")) {
        return null;
      }
      String body = raw.substring(1);
      if (body.isBlank()) {
        return null;
      }
      boolean trailingSpace = body.endsWith(" ");
      String trimmed = body.trim();
      if (trimmed.isEmpty()) {
        return null;
      }
      String[] tokens = trimmed.split("\\s+");
      if (tokens.length == 0) {
        return null;
      }

      String baseCommand = tokens[0];
      int colon = baseCommand.lastIndexOf(':');
      if (colon >= 0) {
        baseCommand = baseCommand.substring(colon + 1);
      }

      int providedArgs = Math.max(0, tokens.length - 1);
      if (!trailingSpace && providedArgs == 0) {
        return null;
      }

      int argumentIndex = trailingSpace ? providedArgs : providedArgs - 1;
      String currentToken = trailingSpace ? "" : tokens[tokens.length - 1];
      return new TabCompletionContext(baseCommand.toLowerCase(Locale.ROOT), argumentIndex, currentToken);
    }
  }

  private record CommandInvocation(String label, String baseCommand, String[] args) {
    private static CommandInvocation parse(String raw) {
      if (raw == null || raw.isBlank() || !raw.startsWith("/")) {
        return null;
      }
      String body = raw.substring(1).trim();
      if (body.isEmpty()) {
        return null;
      }
      String[] tokens = body.split("\\s+");
      if (tokens.length == 0) {
        return null;
      }
      String label = tokens[0];
      String base = label;
      int colon = base.lastIndexOf(':');
      if (colon >= 0) {
        base = base.substring(colon + 1);
      }
      String[] args = new String[Math.max(0, tokens.length - 1)];
      if (args.length > 0) {
        System.arraycopy(tokens, 1, args, 0, args.length);
      }
      return new CommandInvocation(label, base.toLowerCase(Locale.ROOT), args);
    }
  }

  private record NetworkPlayer(String username, String server) {
  }
}
