package dev.e1ixyz.serverbridge.proxy;

import org.slf4j.Logger;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ProxyConfig {
  public String prefix = "<dark_aqua>[ServerBridge] </dark_aqua>";
  public boolean globalChat = true;
  public boolean privateMessages = true;
  public boolean teleports = true;
  public boolean homes = true;
  public NetworkStash networkStash = new NetworkStash();
  public String essentialsUserdataPath = "plugins/Essentials/userdata";
  public int homesPerPage = 8;
  /** Show homes as a ChatMenu screen instead of chat. Needs ChatMenu 2.5+ on every backend. */
  public boolean homesMenu = false;
  public int teleportRequestTimeoutSeconds = 120;
  public ServerManagerCompatibility serverManagerCompatibility = new ServerManagerCompatibility();
  public Messages messages = new Messages();
  /**
   * Which servers a network setting has an effect on, by setting name, shown to players as "Applies to".
   * A setting that isn't listed applies to every server.
   */
  public java.util.Map<String, java.util.List<String>> settingServers = new java.util.LinkedHashMap<>();

  public static final class Messages {
    public String privateMessagingDisabled = "<red>Private messaging is disabled.</red>";
    public String playerNotFound = "<red>Player not found: <target></red>";
    public String cannotMessageSelf = "<red>You cannot message yourself.</red>";
    public String privateMessageSent = "<gray>to <light_purple><target></light_purple><gray>: <white><message></white></gray>";
    public String privateMessageReceived = "<gray>from <light_purple><player></light_purple><gray>: <white><message></white></gray>";
    public String nobodyMessagedRecently = "<red>Nobody has messaged you recently.</red>";
    public String privateReplyTargetOffline = "<red>That player is no longer online.</red>";
    public String targetMessagesDisabled = "<red><target> is not accepting private messages.</red>";
    public String targetIgnoringYou = "<red><target> is ignoring you.</red>";
    public String privateMessagesEnabled = "<green>You can now receive private messages.</green>";
    public String privateMessagesMuted = "<yellow>You will no longer receive private messages.</yellow>";
    public String ignoreListEmpty = "<gray>You are not ignoring anyone.</gray>";
    public String ignoreListHeader = "<gold>Ignored players:</gold>";
    public String ignoreListEntry = "<dark_gray>- </dark_gray><aqua><target></aqua>";
    public String cannotIgnoreSelf = "<red>You cannot ignore yourself.</red>";
    public String ignoreAdded = "<yellow>You are now ignoring <target>.</yellow>";
    public String ignoreRemoved = "<green>You are no longer ignoring <target>.</green>";
    public String notIgnoringTarget = "<red>You are not ignoring <target>.</red>";
    public String socialSettingsUpdateFailed = "<red>Failed to update your social settings.</red>";
    public String networkSettingChanged = "<green><setting>: <value>.</green>";
    public String networkSettingApplies = " <gray>Applies to <servers>.</gray>";
    public String teleportRequestsEnabled = "<green>Players can now send you teleport requests.</green>";
    public String teleportRequestsMuted = "<yellow>You will no longer receive teleport requests.</yellow>";
    public String targetTeleportRequestsDisabled = "<red><target> is not accepting teleport requests.</red>";
    public String joinMessagesShown = "<green>You will now see join and leave messages.</green>";
    public String joinMessagesHidden = "<yellow>You will no longer see join and leave messages.</yellow>";
    public String networkTeleportsDisabled = "<red>Network teleports are disabled.</red>";
    public String cannotTargetSelf = "<red>You cannot target yourself.</red>";
    public String teleportRequestAlreadyPending = "<red>You already have a pending teleport request with <target>.</red>";
    public String teleportRequestSent = "<green>Teleport request sent to <target>.</green>";
    public String teleportRequestReceived = "<light_purple><player></light_purple><gray> wants to teleport to you. Use /tpaccept or /tpdeny.</gray>";
    public String teleportHereRequestSent = "<green>Teleport-here request sent to <target>.</green>";
    public String teleportHereRequestReceived = "<light_purple><player></light_purple><gray> wants you to teleport to them. Use /tpaccept or /tpdeny.</gray>";
    public String teleportAllNoTargets = "<red>There are no other online players to request.</red>";
    public String teleportHereRequestSentCount = "<green>Teleport-here request sent to <count> player(s).</green>";
    public String noPendingRequestForTarget = "<red>You do not have a pending request for <target>.</red>";
    public String noOutstandingTeleportRequests = "<red>You do not have any outstanding teleport requests.</red>";
    public String cancelledTeleportWithTarget = "<yellow>Cancelled teleport request(s) involving <target>.</yellow>";
    public String cancelledTeleportCount = "<yellow>Cancelled <count> outstanding teleport request(s).</yellow>";
    public String noMatchingTeleportRequest = "<red>You do not have a matching teleport request.</red>";
    public String teleportRequesterOffline = "<red>That player is no longer online.</red>";
    public String deniedTeleportRequest = "<yellow>Denied teleport request from <player>.</yellow>";
    public String teleportDeniedNotice = "<red><player> denied your teleport request.</red>";
    public String acceptedTeleportRequest = "<green>Accepted teleport request from <player>.</green>";
    public String teleportAcceptedNotice = "<green><player> accepted your teleport request.</green>";
    public String acceptedTeleportHereRequest = "<green>Accepted teleport-here request from <player>.</green>";
    public String teleportHereAcceptedNotice = "<green><player> accepted your teleport-here request.</green>";
    public String noPendingTeleportRequests = "<red>You do not have any pending teleport requests.</red>";
    public String deniedTeleportCount = "<yellow>Denied <count> teleport request(s).</yellow>";
    public String multipleTeleportHereConflict = "<red>You have multiple /tpahere requests. Accept them individually to avoid conflicting teleports.</red>";
    public String noValidTeleportRequests = "<red>No pending teleport requests were still valid.</red>";
    public String acceptedTeleportCount = "<green>Accepted <count> teleport request(s).</green>";
    public String directTeleportingTo = "<green>Teleporting to <target>...</green>";
    public String directTeleportingTargetToYou = "<green>Teleporting <target> to you...</green>";
    public String directTeleportBeingMoved = "<green>You are being teleported to <player>.</green>";
    public String homesDisabled = "<red>Network homes are disabled.</red>";
    public String homeServiceUnavailable = "<red>Home service is not available.</red>";
    public String noHomesFound = "<yellow>You don't have any homes yet. Stand where you want one and type /sethome \\<name>.</yellow>";
    public String homeMissing = "<red>No home named '<home>' was found on the network.</red>";
    public String homeAmbiguous = "<yellow>That home exists on multiple servers. Pick one:</yellow>";
    public String homeListHeader = "<gold>Network homes <gray>(Page <page>/<pages>)</gray>:</gold>";
    public String homeListEntry = "<dark_gray>- </dark_gray><aqua><home></aqua><gray> [<server>]</gray>";
    public String homeListHover = "<yellow>Teleport to this home</yellow>";
    public String homeInvalidPage = "<red>Page <page> is out of range. Choose 1-<pages>.</red>";
    public String homePageIndicator = "<gray>Page <page>/<pages></gray>";
    public String homePagePrevious = "<yellow>[Previous]</yellow>";
    public String homePagePreviousHover = "<yellow>Go to page <page></yellow>";
    public String homePageNext = "<yellow>[Next]</yellow>";
    public String homePageNextHover = "<yellow>Go to page <page></yellow>";
    public String targetServerNotRegistered = "<red>Target server is not registered with Velocity: <server></red>";
    public String homeSendingToServer = "<green>Sending you to <server> for /home <home>...</green>";
    public String teleportTargetUnavailable = "<red>Target server is unavailable right now.</red>";
    public String failedDispatchCommand = "<red>Failed to dispatch command to the backend.</red>";
    public String failedDispatchTeleport = "<red>Failed to dispatch the teleport to the backend.</red>";
    public String failedConnectToServer = "<red>Failed to connect to <server>.</red>";
    public String crossServerActionTimedOut = "<red>Timed out waiting to finish the cross-server action.</red>";
    public String stashDisabled = "<red>The network stash is disabled.</red>";
    public String stashSessionExpired = "<red>Your network stash session expired. Reopen /stash.</red>";
    public String stashDepositUsed = "<yellow>You have already deposited a stack into the network stash today.</yellow>";
    public String stashWithdrawUsed = "<yellow>You have already withdrawn a stack from the network stash today.</yellow>";
    public String stashFull = "<red>The network stash is full right now.</red>";
    public String stashEmptySlot = "<red>That stash slot is empty.</red>";
    public String stashInvalidAction = "<red>That stash action was invalid.</red>";
    public String stashSaveFailed = "<red>Failed to update the network stash.</red>";
    public String stashLogsEmpty = "<gray>No matching stash log entries were found.</gray>";
    public String stashLogsHeader = "<gold>Stash logs <gray>(Page <page>/<pages>)</gray> <gray><filter></gray></gold>";
    public String stashLogDepositEntry = "<dark_gray>- </dark_gray><gray><timestamp></gray> <yellow><player></yellow><gray> deposited </gray><aqua><detail></aqua>";
    public String stashLogWithdrawEntry = "<dark_gray>- </dark_gray><gray><timestamp></gray> <yellow><player></yellow><gray> withdrew </gray><aqua><detail></aqua>";
    public String stashLogResetEntry = "<dark_gray>- </dark_gray><gray><timestamp></gray> <yellow><actor></yellow><gray> reset </gray><aqua><player></aqua><gray> (<detail>)</gray>";
    public String stashLogsPageIndicator = "<gray>Page <page>/<pages></gray>";
    public String stashLogsPagePrevious = "<yellow>[Previous]</yellow>";
    public String stashLogsPagePreviousHover = "<yellow>Go to page <page></yellow>";
    public String stashLogsPageNext = "<yellow>[Next]</yellow>";
    public String stashLogsPageNextHover = "<yellow>Go to page <page></yellow>";
    public String stashResetTargetUnknown = "<red>No tracked stash player matched <target>.</red>";
    public String stashResetSuccess = "<green>Reset <scope> stash usage for <target>.</green>";
    public String stashToggleEnabled = "<green>The network stash is now enabled.</green>";
    public String stashToggleDisabled = "<yellow>The network stash is now disabled.</yellow>";
    public String joinAnnouncement = "<yellow><user> joined <server></yellow>";
    public String leaveAnnouncement = "<yellow><user> left <server></yellow>";
  }

  public static final class NetworkStash {
    // volatile: /stashtoggle flips this on one plugin-message thread while /stash reads it on another.
    public volatile boolean enabled = true;
    public int slots = 27;
    public String timezone = "America/New_York";
  }

  public static final class ServerManagerCompatibility {
    public boolean enabled = true;
    public boolean requireEnabledFlag = true;
  }

  public static ProxyConfig loadOrCreate(Path path, Logger logger) throws IOException {
    if (!Files.exists(path)) {
      if (path.getParent() != null) {
        Files.createDirectories(path.getParent());
      }
      Files.writeString(path, defaultYaml(), StandardCharsets.UTF_8);
      logger.info("Wrote default ServerBridge proxy config to {}", path.toAbsolutePath());
    }

    ProxyConfig config;
    try (InputStream input = Files.newInputStream(path)) {
      config = new Yaml().loadAs(input, ProxyConfig.class);
    } catch (Exception ex) {
      // A malformed/incompatible config must not disable the whole plugin. Back it
      // up and fall back to defaults so the proxy still initializes.
      Path backup = path.resolveSibling(path.getFileName() + ".broken-"
          + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")));
      try {
        Files.move(path, backup);
        Files.writeString(path, defaultYaml(), StandardCharsets.UTF_8);
      } catch (IOException ioEx) {
        logger.error("Failed to back up unreadable ServerBridge proxy config at {}", path.toAbsolutePath(), ioEx);
      }
      logger.error("Could not parse ServerBridge proxy config at {}; backed it up to {} and reverted to defaults.",
          path.toAbsolutePath(), backup.toAbsolutePath(), ex);
      config = new ProxyConfig();
    }

    {
      if (config == null) {
        config = new ProxyConfig();
      }
      if (config.prefix == null) {
        config.prefix = "";
      }
      if (config.essentialsUserdataPath == null || config.essentialsUserdataPath.isBlank()) {
        config.essentialsUserdataPath = "plugins/Essentials/userdata";
      }
      if (config.networkStash == null) {
        config.networkStash = new NetworkStash();
      }
      config.networkStash.slots = normalizeStashSlots(config.networkStash.slots);
      if (config.networkStash.timezone == null || config.networkStash.timezone.isBlank()) {
        config.networkStash.timezone = "America/New_York";
      }
      if (config.homesPerPage <= 0) {
        config.homesPerPage = 8;
      }
      if (config.teleportRequestTimeoutSeconds <= 0) {
        config.teleportRequestTimeoutSeconds = 120;
      }
      if (config.serverManagerCompatibility == null) {
        config.serverManagerCompatibility = new ServerManagerCompatibility();
      }
      if (config.messages == null) {
        config.messages = new Messages();
      }
      return config;
    }
  }

  public static void save(Path path, ProxyConfig config) throws IOException {
    if (path.getParent() != null) {
      Files.createDirectories(path.getParent());
    }
    Files.writeString(path, new Yaml().dumpAsMap(config), StandardCharsets.UTF_8);
  }

  private static String defaultYaml() {
    return """
        globalChat: true
        privateMessages: true
        teleports: true
        homes: true
        networkStash:
          enabled: true
          slots: 27
          timezone: "America/New_York"
        essentialsUserdataPath: "plugins/Essentials/userdata"
        homesPerPage: 8
        # Show homes as a menu instead of chat. Needs ChatMenu 2.5 or newer on every backend.
        homesMenu: false
        teleportRequestTimeoutSeconds: 120
        prefix: "<dark_aqua>[ServerBridge] </dark_aqua>"
        serverManagerCompatibility:
          enabled: true
          requireEnabledFlag: true
        messages:
          privateMessagingDisabled: "<red>Private messaging is disabled.</red>"
          playerNotFound: "<red>Player not found: <target></red>"
          cannotMessageSelf: "<red>You cannot message yourself.</red>"
          privateMessageSent: "<gray>to <light_purple><target></light_purple><gray>: <white><message></white></gray>"
          privateMessageReceived: "<gray>from <light_purple><player></light_purple><gray>: <white><message></white></gray>"
          nobodyMessagedRecently: "<red>Nobody has messaged you recently.</red>"
          privateReplyTargetOffline: "<red>That player is no longer online.</red>"
          targetMessagesDisabled: "<red><target> is not accepting private messages.</red>"
          targetIgnoringYou: "<red><target> is ignoring you.</red>"
          privateMessagesEnabled: "<green>You can now receive private messages.</green>"
          privateMessagesMuted: "<yellow>You will no longer receive private messages.</yellow>"
          ignoreListEmpty: "<gray>You are not ignoring anyone.</gray>"
          ignoreListHeader: "<gold>Ignored players:</gold>"
          ignoreListEntry: "<dark_gray>- </dark_gray><aqua><target></aqua>"
          cannotIgnoreSelf: "<red>You cannot ignore yourself.</red>"
          ignoreAdded: "<yellow>You are now ignoring <target>.</yellow>"
          ignoreRemoved: "<green>You are no longer ignoring <target>.</green>"
          notIgnoringTarget: "<red>You are not ignoring <target>.</red>"
          socialSettingsUpdateFailed: "<red>Failed to update your social settings.</red>"
          networkSettingChanged: "<green><setting>: <value>.</green>"
          networkSettingApplies: " <gray>Applies to <servers>.</gray>"
          teleportRequestsEnabled: "<green>Players can now send you teleport requests.</green>"
          teleportRequestsMuted: "<yellow>You will no longer receive teleport requests.</yellow>"
          targetTeleportRequestsDisabled: "<red><target> is not accepting teleport requests.</red>"
          joinMessagesShown: "<green>You will now see join and leave messages.</green>"
          joinMessagesHidden: "<yellow>You will no longer see join and leave messages.</yellow>"
          networkTeleportsDisabled: "<red>Network teleports are disabled.</red>"
          cannotTargetSelf: "<red>You cannot target yourself.</red>"
          teleportRequestAlreadyPending: "<red>You already have a pending teleport request with <target>.</red>"
          teleportRequestSent: "<green>Teleport request sent to <target>.</green>"
          teleportRequestReceived: "<light_purple><player></light_purple><gray> wants to teleport to you. Use /tpaccept or /tpdeny.</gray>"
          teleportHereRequestSent: "<green>Teleport-here request sent to <target>.</green>"
          teleportHereRequestReceived: "<light_purple><player></light_purple><gray> wants you to teleport to them. Use /tpaccept or /tpdeny.</gray>"
          teleportAllNoTargets: "<red>There are no other online players to request.</red>"
          teleportHereRequestSentCount: "<green>Teleport-here request sent to <count> player(s).</green>"
          noPendingRequestForTarget: "<red>You do not have a pending request for <target>.</red>"
          noOutstandingTeleportRequests: "<red>You do not have any outstanding teleport requests.</red>"
          cancelledTeleportWithTarget: "<yellow>Cancelled teleport request(s) involving <target>.</yellow>"
          cancelledTeleportCount: "<yellow>Cancelled <count> outstanding teleport request(s).</yellow>"
          noMatchingTeleportRequest: "<red>You do not have a matching teleport request.</red>"
          teleportRequesterOffline: "<red>That player is no longer online.</red>"
          deniedTeleportRequest: "<yellow>Denied teleport request from <player>.</yellow>"
          teleportDeniedNotice: "<red><player> denied your teleport request.</red>"
          acceptedTeleportRequest: "<green>Accepted teleport request from <player>.</green>"
          teleportAcceptedNotice: "<green><player> accepted your teleport request.</green>"
          acceptedTeleportHereRequest: "<green>Accepted teleport-here request from <player>.</green>"
          teleportHereAcceptedNotice: "<green><player> accepted your teleport-here request.</green>"
          noPendingTeleportRequests: "<red>You do not have any pending teleport requests.</red>"
          deniedTeleportCount: "<yellow>Denied <count> teleport request(s).</yellow>"
          multipleTeleportHereConflict: "<red>You have multiple /tpahere requests. Accept them individually to avoid conflicting teleports.</red>"
          noValidTeleportRequests: "<red>No pending teleport requests were still valid.</red>"
          acceptedTeleportCount: "<green>Accepted <count> teleport request(s).</green>"
          directTeleportingTo: "<green>Teleporting to <target>...</green>"
          directTeleportingTargetToYou: "<green>Teleporting <target> to you...</green>"
          directTeleportBeingMoved: "<green>You are being teleported to <player>.</green>"
          homesDisabled: "<red>Network homes are disabled.</red>"
          homeServiceUnavailable: "<red>Home service is not available.</red>"
          noHomesFound: "<yellow>You don't have any homes yet. Stand where you want one and type /sethome \\\\<name>.</yellow>"
          homeMissing: "<red>No home named '<home>' was found on the network.</red>"
          homeAmbiguous: "<yellow>That home exists on multiple servers. Pick one:</yellow>"
          homeListHeader: "<gold>Network homes <gray>(Page <page>/<pages>)</gray>:</gold>"
          homeListEntry: "<dark_gray>- </dark_gray><aqua><home></aqua><gray> [<server>]</gray>"
          homeListHover: "<yellow>Teleport to this home</yellow>"
          homeInvalidPage: "<red>Page <page> is out of range. Choose 1-<pages>.</red>"
          homePageIndicator: "<gray>Page <page>/<pages></gray>"
          homePagePrevious: "<yellow>[Previous]</yellow>"
          homePagePreviousHover: "<yellow>Go to page <page></yellow>"
          homePageNext: "<yellow>[Next]</yellow>"
          homePageNextHover: "<yellow>Go to page <page></yellow>"
          targetServerNotRegistered: "<red>Target server is not registered with Velocity: <server></red>"
          homeSendingToServer: "<green>Sending you to <server> for /home <home>...</green>"
          teleportTargetUnavailable: "<red>Target server is unavailable right now.</red>"
          failedDispatchCommand: "<red>Failed to dispatch command to the backend.</red>"
          failedDispatchTeleport: "<red>Failed to dispatch the teleport to the backend.</red>"
          failedConnectToServer: "<red>Failed to connect to <server>.</red>"
          crossServerActionTimedOut: "<red>Timed out waiting to finish the cross-server action.</red>"
          stashDisabled: "<red>The network stash is disabled.</red>"
          stashSessionExpired: "<red>Your network stash session expired. Reopen /stash.</red>"
          stashDepositUsed: "<yellow>You have already deposited a stack into the network stash today.</yellow>"
          stashWithdrawUsed: "<yellow>You have already withdrawn a stack from the network stash today.</yellow>"
          stashFull: "<red>The network stash is full right now.</red>"
          stashEmptySlot: "<red>That stash slot is empty.</red>"
          stashInvalidAction: "<red>That stash action was invalid.</red>"
          stashSaveFailed: "<red>Failed to update the network stash.</red>"
          stashLogsEmpty: "<gray>No matching stash log entries were found.</gray>"
          stashLogsHeader: "<gold>Stash logs <gray>(Page <page>/<pages>)</gray> <gray><filter></gray></gold>"
          stashLogDepositEntry: "<dark_gray>- </dark_gray><gray><timestamp></gray> <yellow><player></yellow><gray> deposited </gray><aqua><detail></aqua>"
          stashLogWithdrawEntry: "<dark_gray>- </dark_gray><gray><timestamp></gray> <yellow><player></yellow><gray> withdrew </gray><aqua><detail></aqua>"
          stashLogResetEntry: "<dark_gray>- </dark_gray><gray><timestamp></gray> <yellow><actor></yellow><gray> reset </gray><aqua><player></aqua><gray> (<detail>)</gray>"
          stashLogsPageIndicator: "<gray>Page <page>/<pages></gray>"
          stashLogsPagePrevious: "<yellow>[Previous]</yellow>"
          stashLogsPagePreviousHover: "<yellow>Go to page <page></yellow>"
          stashLogsPageNext: "<yellow>[Next]</yellow>"
          stashLogsPageNextHover: "<yellow>Go to page <page></yellow>"
          stashResetTargetUnknown: "<red>No tracked stash player matched <target>.</red>"
          stashResetSuccess: "<green>Reset <scope> stash usage for <target>.</green>"
          stashToggleEnabled: "<green>The network stash is now enabled.</green>"
          stashToggleDisabled: "<yellow>The network stash is now disabled.</yellow>"
          joinAnnouncement: "<yellow><user> joined <server></yellow>"
          leaveAnnouncement: "<yellow><user> left <server></yellow>"
        """;
  }

  private static int normalizeStashSlots(int slots) {
    int normalized = Math.max(9, Math.min(45, slots));
    return normalized - (normalized % 9);
  }
}
