package com.relics.plugin;

import org.bukkit.Material;
import java.util.List;

public enum RelicType {
    BONE("bone", "§f§lRelíquia do Osso", Material.BONE, List.of(
            "§7Invoca 10 lobos aliados e concede",
            "§7Resistência I por 10 segundos.",
            "§8Clique direito para usar."
    )),
    WILLOW("willow", "§d§lRelíquia da Willow", Material.NETHER_STAR, List.of(
            "§7Abre um baú com as cabeças dos",
            "§7jogadores online. Ao escolher um,",
            "§7você assume o controle dele por 30s.",
            "§8Clique direito para usar."
    )),
    THIEF_BAG("thief", "§2§lBolsa do Ladrão", Material.BUNDLE, List.of(
            "§7Olhando para um jogador, rouba 1 item",
            "§7do inventário dele e te deixa invisível",
            "§7por 30 segundos.",
            "§7Sem alvo: você recebe um item aleatório.",
            "§8Clique direito para usar."
    )),
    ROCKET_ELYTRA("rocket_elytra", "§6§lElytra do Foguete", Material.ELYTRA, List.of(
            "§7Enquanto planando, impulsiona você",
            "§7como um foguete, sem gastar nenhum.",
            "§8Clique direito para usar."
    )),
    FLUX_MACE("flux_mace", "§b§lClava do Fluxo", Material.MACE, List.of(
            "§7Clique direito: impulso para cima.",
            "§7Clique direito de novo: dash na direção",
            "§7do olhar. Sem dano de queda após o uso.",
            "§8Clique direito para usar."
    )),
    LEGENDARY_HARNESS("harness", "§e§lArreio Lendário", Material.SADDLE, List.of(
            "§7Invoca um Happy Ghast montável,",
            "§7menor e muito mais rápido.",
            "§7Use de novo para dispensá-lo.",
            "§8Clique direito para usar."
    ));

    private final String id;
    private final String displayName;
    private final Material material;
    private final List<String> lore;

    RelicType(String id, String displayName, Material material, List<String> lore) {
        this.id = id;
        this.displayName = displayName;
        this.material = material;
        this.lore = lore;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public Material getMaterial() { return material; }
    public List<String> getLore() { return lore; }

    public static RelicType byId(String id) {
        for (RelicType t : values()) if (t.id.equals(id)) return t;
        return null;
    }
}
