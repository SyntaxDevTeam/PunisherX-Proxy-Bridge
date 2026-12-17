package pl.syntaxdevteam.punisher.bridge.bedrock

import java.util.Properties
import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

data class BedrockSettings(
    val enabled: Boolean = true,
    val synchronize: Boolean = false,
    val warningThreshold: Int = 5,
) {
    companion object {
        fun read(props: Properties) = BedrockSettings(
            props.getProperty("bedrock.enabled", "true").trim().toBoolean(),
            props.getProperty("bedrock.linked-accounts.synchronize-punishments", "false").trim().toBoolean(),
            props.getProperty("bedrock.shared-ip-threshold")?.trim()?.toIntOrNull()?.coerceAtLeast(0) ?: 5
        )
    }
}

/** Resolve both sides from the same live Floodgate session. Never derive an ID from a name or XUID. */
internal class FloodgateLinks(api: Class<*>) {
    private val instance = api.getMethod("getInstance")
    private val getPlayer = api.getMethod("getPlayer", UUID::class.java)
    private val player = getPlayer.returnType
    private val raw = player.getMethod("getJavaUniqueId")
    private val effective = player.getMethod("getCorrectUniqueId")
    private val linked = player.getMethod("isLinked")
    private val link = player.getMethod("getLinkedPlayer")
    private val javaId = link.returnType.getMethod("getJavaUniqueId")
    private val bedrockId = link.returnType.getMethod("getBedrockId")

    fun originalId(session: UUID): UUID? {
        val account = getPlayer.invoke(instance.invoke(null) ?: return null, session) ?: return null
        if (linked.invoke(account) != true || effective.invoke(account) != session) return null
        val pair = link.invoke(account) ?: return null
        if (javaId.invoke(pair) != session) return null
        val source = bedrockId.invoke(pair) as? UUID ?: return null
        return source.takeIf { it != session && it != UUID(0, 0) && raw.invoke(account) == it }
    }
}

internal class BedrockSupport(
    private val settings: BedrockSettings,
    private val links: FloodgateLinks?,
    private val detectors: List<(UUID) -> Boolean>,
    private val warn: (String) -> Unit
) {
    private val warned = AtomicBoolean()
    private var lastWarning: Long? = null

    private fun <T> optional(block: () -> T): T? {
        try {
            return block()
        } catch (_: Exception) {
            // Provider may have stopped while the proxy is still accepting connections.
        } catch (_: LinkageError) {
            // Optional API version mismatch.
        }
        if (warned.compareAndSet(false, true)) warn("Bedrock API unavailable. Proxy UUID and IP enforcement remains active.")
        return null
    }

    fun linkedId(id: UUID): UUID? =
        if (settings.enabled && settings.synchronize && links != null) optional { links.originalId(id) } else null

    /** Inspect only shared addresses; never print them or use them to link accounts. */
    fun checkAddresses(sessions: Collection<Pair<UUID, String>>) {
        val threshold = settings.warningThreshold
        if (!settings.enabled || threshold < 2 || detectors.isEmpty() || sessions.size < threshold) return
        val now = System.nanoTime()
        if (lastWarning?.let { now - it < TimeUnit.MINUTES.toNanos(5) } == true) return
        val shared = sessions.distinctBy { it.first }.groupBy { it.second }.values.firstOrNull { group ->
            group.size >= threshold && group.any { (id, _) -> detectors.any { optional { it(id) } == true } }
        } ?: return
        lastWarning = now
        warn("${shared.size} concurrent players including Bedrock share one IP. Check Geyser forwarding before issuing IP bans. Shared NAT is also possible.")
    }

    companion object {
        fun load(settings: BedrockSettings, onlineMode: Boolean, floodgate: ClassLoader?, geyser: ClassLoader?, warn: (String) -> Unit): BedrockSupport {
            val detectors = mutableListOf<(UUID) -> Boolean>()
            var links: FloodgateLinks? = null
            fun register(loader: ClassLoader?, name: String, accessor: String, method: String) {
                if (!settings.enabled || loader == null) return
                try {
                    val api = loader.loadClass(name)
                    val instance = api.getMethod(accessor)
                    val check = api.getMethod(method, UUID::class.java)
                    detectors.add { id -> instance.invoke(null)?.let { check.invoke(it, id) == true } == true }
                    if (method == "isFloodgatePlayer" && settings.synchronize && onlineMode) links = FloodgateLinks(api)
                } catch (_: ReflectiveOperationException) {
                    warn("Cannot bind optional API $name. Check the installed version.")
                } catch (_: LinkageError) {
                    warn("Incompatible optional API $name.")
                }
            }
            register(floodgate, "org.geysermc.floodgate.api.FloodgateApi", "getInstance", "isFloodgatePlayer")
            register(geyser, "org.geysermc.geyser.api.GeyserApi", "api", "isBedrockPlayer")
            if (settings.enabled && settings.synchronize && links == null) {
                warn("Linked ban checks are inactive. Enable online mode and install Floodgate on the proxy. Standard UUID/IP checks remain active.")
            }
            return BedrockSupport(settings, links, detectors, warn)
        }
    }
}
