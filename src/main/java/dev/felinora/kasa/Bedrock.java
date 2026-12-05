package dev.felinora.kasa;

import org.bukkit.entity.Player;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.floodgate.api.FloodgateApi;
import org.geysermc.floodgate.api.player.FloodgatePlayer;
import org.geysermc.floodgate.util.UiProfile;

/**
 * Geyser + Floodgate ile gelen Bedrock oyuncuları için yardımcılar.
 * DİKKAT: Bu sınıf Floodgate sınıflarını kullanır; sadece Floodgate yüklüyse çağrılmalı
 * (KasaSistemi.floodgate kontrolü). Yoksa sınıf hiç yüklenmez ve eklenti normal çalışır.
 */
final class Bedrock {

    private Bedrock() { }

    private static FloodgatePlayer oyuncu(Player p) {
        try {
            return FloodgateApi.getInstance().getPlayer(p.getUniqueId());
        } catch (Throwable t) {
            return null;
        }
    }

    static boolean bedrockMu(Player p) { return oyuncu(p) != null; }

    /** Bu oyuncuya kasa menüsü 6 sütunluk (Pocket) dizilimle mi gösterilmeli? */
    static boolean pocketDizilim(KasaSistemi eklenti, Player p) {
        String mod = eklenti.getConfig().getString("bedrock.pocket-dizilim",
                eklenti.getConfig().getString("bedrock.sade-animasyon", "pocket")).toLowerCase();
        if (mod.equals("kapali")) return false;
        FloodgatePlayer f = oyuncu(p);
        if (f == null) return false;
        if (mod.equals("hepsi")) return true;
        try {
            return f.getUiProfile() != UiProfile.CLASSIC;
        } catch (Throwable t) {
            return true; // profil okunamazsa güvenli tarafta kal
        }
    }

    /** Kasanın içeriğini Bedrock formu olarak gösterir. Gönderilemezse false döner. */
    static boolean icerikFormu(KasaSistemi eklenti, Player p, Kasa kasa) {
        if (!eklenti.getConfig().getBoolean("bedrock.form-onizleme", true)) return false;
        if (!bedrockMu(p)) return false;
        StringBuilder icerik = new StringBuilder();
        icerik.append(KasaSistemi.renk("&7Bu kasadan çıkabilecek ödüller:\n\n"));
        for (Odul o : kasa.oduller) {
            icerik.append(KasaSistemi.renk(String.format("&f%s &8- &e%%%.1f\n", o.ad(), kasa.yuzde(o))));
        }
        icerik.append(KasaSistemi.renk("\n&7Açmak için anahtarı elinde tutup kasaya dokun."));
        SimpleForm form = SimpleForm.builder()
                .title(KasaSistemi.renk(kasa.isim))
                .content(icerik.toString())
                .button(KasaSistemi.renk("Kapat"))
                .build();
        try {
            return FloodgateApi.getInstance().sendForm(p.getUniqueId(), form);
        } catch (Throwable t) {
            return false;
        }
    }
}
