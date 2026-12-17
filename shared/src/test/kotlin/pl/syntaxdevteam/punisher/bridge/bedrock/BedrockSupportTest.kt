package pl.syntaxdevteam.punisher.bridge.bedrock

import java.util.Properties
import java.util.UUID
import kotlin.test.*

class BedrockSupportTest {
    data class Link(val javaUniqueId: UUID, val bedrockId: UUID)
    data class Session(val correctUniqueId: UUID, val javaUniqueId: UUID, val linkedPlayer: Link?) {
        fun isLinked() = linkedPlayer != null
    }
    class Api {
        companion object {
            val current = Api()
            @JvmStatic fun getInstance() = current
        }
        var session: Session? = null
        fun getPlayer(@Suppress("UNUSED_PARAMETER") id: UUID) = session
        fun isFloodgatePlayer(id: UUID) = session?.correctUniqueId == id
    }

    private val effective = UUID.randomUUID()
    private val original = UUID.fromString("00000000-0000-0000-0009-01f18deaad35")
    private val pair = Link(effective, original)

    @Test fun `session must agree on both UUIDs and no previous link survives unlink`() {
        val lookup = FloodgateLinks(Api::class.java)
        Api.current.session = Session(effective, original, pair)
        assertEquals(original, lookup.originalId(effective))
        assertNull(lookup.originalId(UUID.randomUUID()))
        Api.current.session = Session(effective, original, pair.copy(javaUniqueId = UUID.randomUUID()))
        assertNull(lookup.originalId(effective))
        Api.current.session = Session(effective, UUID.randomUUID(), pair)
        assertNull(lookup.originalId(effective))
        Api.current.session = Session(original, original, null)
        assertNull(lookup.originalId(effective))
        assertNull(lookup.originalId(original))
        Api.current.session = null
        assertNull(lookup.originalId(effective))
    }

    @Test fun `linking requires opt in online mode and local Floodgate`() {
        val loader = object : ClassLoader() {
            override fun loadClass(name: String): Class<*> =
                if (name == "org.geysermc.floodgate.api.FloodgateApi") Api::class.java else super.loadClass(name)
        }
        Api.current.session = Session(effective, original, pair)
        val defaults = BedrockSettings.read(Properties())
        val enabled = BedrockSettings.read(Properties().apply {
            setProperty("bedrock.linked-accounts.synchronize-punishments", "true")
        })
        assertNull(BedrockSupport.load(defaults, true, loader, null) {}.linkedId(effective))
        assertNull(BedrockSupport.load(enabled, false, loader, null) {}.linkedId(effective))
        assertNull(BedrockSupport.load(enabled, true, null, null) {}.linkedId(effective))
        assertEquals(original, BedrockSupport.load(enabled, true, loader, null) {}.linkedId(effective))
        Api.current.session = null
    }

    @Test fun `shared addresses only trigger rate limited anonymous warnings`() {
        val warnings = mutableListOf<String>()
        val support = BedrockSupport(BedrockSettings(warningThreshold = 2), null,
            listOf({ error("provider not ready") }, { id -> id == effective }), warnings::add)
        val ip = "192.0.2.4"
        support.checkAddresses(listOf(original to ip, original to ip))
        assertTrue(warnings.isEmpty())
        repeat(3) { support.checkAddresses(listOf(original to ip, effective to ip)) }
        assertEquals(2, warnings.size)
        assertTrue(warnings.none { ip in it || effective.toString() in it })
        assertNull(support.linkedId(effective))
    }

    @Test fun `IPv6 keys include canonical and socket forms`() {
        assertTrue("::" in ipKeys("0:0:0:0:0:0:0:0"))
        assertTrue("::1" in ipKeys("0:0:0:0:0:0:0:1"))
        assertTrue("2001::1:0:0:2:3" in ipKeys("2001:0:0:1:0:0:2:3"))
        assertEquals(listOf("192.0.2.1"), ipKeys("192.0.2.1"))
        assertTrue(ipKeys(null).isEmpty())
    }
}
