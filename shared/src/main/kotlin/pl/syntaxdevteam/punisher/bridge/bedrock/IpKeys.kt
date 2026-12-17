package pl.syntaxdevteam.punisher.bridge.bedrock

import java.net.Inet6Address
import java.net.InetAddress

private val ipv6Literal = Regex("[0-9a-fA-F:]{2,39}")

/** Proxy socket addresses can be expanded while PunisherX stores compressed IPv6. */
internal fun ipKeys(ip: String?): List<String> {
    if (ip.isNullOrBlank()) return emptyList()
    if (':' !in ip) return listOf(ip)
    val literal = ip.substringBefore('%')
    if (!ipv6Literal.matches(literal)) return listOf(ip)
    val address = runCatching { InetAddress.getByName(literal) }.getOrNull() ?: return listOf(ip)
    if (address !is Inet6Address) return listOf(ip, address.hostAddress)
    val parts = address.hostAddress.split(':')
    var start = -1
    var best = 1
    var length = 0
    for ((index, part) in parts.withIndex()) {
        length = if (part == "0") length + 1 else 0
        if (length > best) {
            best = length
            start = index + 1 - length
        }
    }
    val compressed = if (start < 0) address.hostAddress else
        parts.take(start).joinToString(":") + "::" + parts.drop(start + best).joinToString(":")
    return listOf(ip, compressed, address.hostAddress).distinct()
}
