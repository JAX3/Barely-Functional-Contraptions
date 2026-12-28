import groovy.json.JsonSlurper
import java.util.zip.ZipFile

/**
 * Checks the built mod jar's tags, so a jar that would stop worlds loading never ships. Minecraft drops a whole tag
 * when one of its entries is missing (unless the entry is marked {@code "required": false}), and tags that include it
 * fail with it: one leftover entry in {@code minecraft:head_armor} takes vanilla's armour enchantments down and a new
 * world crashes. That happened with a stale jar that still named the Woollen Armour, cut in 1.5.17.
 * <p>
 * For every item and block tag in the jar, each entry in the mod's namespace must exist in the same jar: an item has
 * an item model definition ({@code assets/<mod>/items/<name>.json}), a block a blockstate
 * ({@code assets/<mod>/blockstates/<name>.json}), and a tag ({@code #<mod>:<name>}) its own file. In tags of any other
 * kind, references to the mod's own tags are checked the same way. Entries of other mods are left to them.
 */
class JarTagCheck {
    /** The problems found in {@code jar}, one line each; empty when every entry resolves. */
    static List<String> problems(File jar, String modId) {
        List<String> problems = []
        new ZipFile(jar).withCloseable { zip ->
            Set<String> names = zip.entries().collect { it.name } as Set
            names.findAll { it ==~ /data\/[^\/]+\/tags\/.+\.json/ }.sort().each { path ->
                String kind = path.split('/tags/')[1].split('/')[0]
                def json = new JsonSlurper().parse(zip.getInputStream(zip.getEntry(path)))
                (json instanceof Map && json.values instanceof List ? json.values : []).each { value ->
                    String ref = value instanceof Map ? value.id : value
                    if (!(ref instanceof String) || value instanceof Map && value.required == false) return
                    boolean tag = ref.startsWith('#')
                    String id = tag ? ref.substring(1) : ref
                    if (!id.startsWith(modId + ':')) return
                    String name = id.substring(modId.length() + 1)
                    String needs
                    if (tag) needs = "data/${modId}/tags/${kind}/${name}.json"
                    else if (kind == 'item') needs = "assets/${modId}/items/${name}.json"
                    else if (kind == 'block') needs = "assets/${modId}/blockstates/${name}.json"
                    else return
                    if (!names.contains(needs)) problems << "${path}: '${ref}' isn't in the jar (no ${needs})"
                }
            }
        }
        problems
    }
}
