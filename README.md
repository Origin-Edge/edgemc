# EdgeMC

Velocity proxy arkasında **Lobi + SMP + KitPvP** çalışan, Türkçe bir Minecraft (Paper 1.21.11) sunucu ağı ve ona özel yazılmış 25 eklenti.
Proje artık geliştirilmiyor; olduğu gibi, açık kaynak olarak paylaşılıyor.

*English summary at the bottom.*

## İçerik

| Klasör | Ne var |
|---|---|
| `eklentiler/` | 25 EdgeMC eklentisinin kaynak kodu ve `derle.sh` |
| `sunucu/` | Velocity, lobi, SMP ve KitPvP ayar dosyaları; `baslat.sh`, `durdur.sh`, `systemd/` |
| `ucuncu-taraf-eklentiler.md` | Ağın kullandığı başka geliştiricilere ait eklentilerin listesi |

**Depoda olmayanlar:** Paper ve Velocity jar'ları, başkalarına ait eklentiler, dünyalar (haritalar), kaynak (doku) paketleri ve oyuncu verileri.
Bunları kendin indirmen ya da hazırlaman gerekir.

### Eklentiler

- **SMP:** EdgeMenu (ana menü, görevler, borsa, düello, ulaşım tabelaları, oyuncu profilleri), EdgeShop, EdgeBank, EdgeCash, EdgeExchange, EdgeSell, EdgeStore, EdgeTrade, EdgeTeams, EdgeRank, EdgeChat, EdgeSocial, EdgeAFK, EdgeArmorSets, EdgeBan, EdgeBuild, EdgeClean, EdgeCore, EdgeFormat, EdgeHeads, EdgeMerge, EdgeNetworkBridge
- **Lobi:** EdgeLobby
- **KitPvP:** EdgeKitPvP (modlar, arenalar, düello, tekrar izleme)
- **Velocity:** EdgeVelocity (sunucu düşerse oyuncuyu yedek sunucuya aktarır)

> Not: Eklentilerin orijinal kaynak kodu kaybolduğu için kod, derlenmiş jar'lardan **decompile** edilerek geri kazanıldı.
> Değişken adları bu yüzden `var1`, `var2` gibi görünür. Kod derlenir ve test sunucusunda çalıştırıldı, ama okunabilirliği sınırlıdır.

## Gereksinimler

- **Java 25** (Paper 1.21.11 ve bazı eklentiler Java 25 ister; 21 yetmez)
- Bütün ağ için yaklaşık **8–12 GB RAM** (`sunucu/ram.conf.ornek` ile düşürülebilir)
- Linux önerilir (systemd betikleri var); Windows için `baslat_tum_sunucular.bat`

## Kurulum

1. `sunucu/` klasörünü sunucuna kopyala (örneğin `/opt/edgemc`).
2. Jar'ları indir:
   - [Paper 1.21.11](https://papermc.io/downloads/paper) → `lobby/paper.jar`, `smp/paper.jar`, `kitpvp/paper.jar`
   - [Velocity 3.4](https://papermc.io/downloads/velocity) → `velocity/velocity.jar`
3. `ucuncu-taraf-eklentiler.md` listesindeki eklentileri resmi sayfalarından indirip ilgili sunucunun `plugins/` klasörüne koy.
4. EdgeMC eklentilerini derle (aşağıya bak) ve `eklentiler/_cikti/*.jar` dosyalarını yerlerine kopyala.
5. Güvenlik anahtarını ayarla: `velocity/forwarding.secret` dosyasına rastgele bir değer yaz ve aynı değeri
   `lobby|smp|kitpvp/config/paper-global.yml` içindeki `proxies.velocity.secret` alanına koy. Ayarlarda `DEGISTIR` geçen her yeri doldur.
6. Başlat: `./baslat.sh start` (ya da `sudo ./systemd/kur.sh`). Oyuncular Velocity portuna (25565) bağlanır; diğer portları internete açma.
7. `plugins/EdgeMenu/config.yml`, `plugins/EdgeLobby/config.yml` ve `plugins/EdgeKitPvP/config.yml` içinde site adresini, sunucu adresini,
   kurucu oyuncu adlarını (`kurucular`) ve isteğe bağlı kaynak paketi adreslerini ayarla.

Ağ **Mojang (premium) doğrulamasıyla** (`online-mode = true`) gelir. Kapatma.

## Derleme

Eklentiler, bir kez açılmış Paper sunucusunun indirdiği kütüphanelere karşı `javac` ile derlenir:

```bash
cd eklentiler
./derle.sh /opt/edgemc            # hepsi
./derle.sh /opt/edgemc EdgeMenu   # tek eklenti
```

Çıktılar `eklentiler/_cikti/` klasörüne yazılır. `derle.sh`, verilen paket dizininde `smp/libraries`, `smp/versions` ve eklenti jar'larının
bulunmasını bekler; yani önce SMP sunucusunu en az bir kez başlatmış olman gerekir.

## Bilinen eksikler

- Kod decompile edildiği için okunması zor; EdgeMenu tek dosyada ~10.000 satır.
- Mesajlar yalnızca Türkçe.
- Bazı menüler eski EdgeMC web sitesine göre tasarlandı; site adresini `config.yml` ile kendi adresine çevir.

## Lisans

[MIT](LICENSE). Üçüncü taraf eklentiler kendi lisanslarına tabidir ve bu depoya dahil değildir.

---

## English summary

EdgeMC is a Turkish Minecraft network (Paper 1.21.11 behind Velocity: lobby, SMP, KitPvP) with 25 custom plugins.
The project is no longer maintained and is published as-is under the MIT license.
The plugin sources were recovered by decompiling the original jars (variable names look like `var1`), but they compile and were tested on a live server.
Paper/Velocity jars, third-party plugins (see `ucuncu-taraf-eklentiler.md`), worlds, resource packs and player data are **not** included.
Requires Java 25. Build with `eklentiler/derle.sh <server-dir>` after starting the SMP server once.
