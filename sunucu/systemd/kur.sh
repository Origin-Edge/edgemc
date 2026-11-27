#!/bin/bash
# =============================================================================
#  EdgeMC Network - systemd kurulum sihirbazi
#
#  Bu paketi /opt/edgemc altina kopyaladiktan sonra calistirin:
#     cd /opt/edgemc && sudo ./systemd/kur.sh
#
#  Ne yapar:
#    1) 'minecraft' sistem kullanıcısını olusturur (root calistirmamak icin)
#    2) 4 systemd servisi kurar (velocity, lobby, smp, kitpvp)
#    3) Servisleri etkinlestirir (reboot sonrasi otomatik acilir)
#    4) Firewall: yalnizca 25565 disariya acilir
#    5) Gunluk yedekleme crontab'ini ekler
# =============================================================================

set -euo pipefail

BASE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MC_USER="minecraft"

GREEN='\033[0;32m'; YELLOW='\033[1;33m'; RED='\033[0;31m'; CYAN='\033[0;36m'; BOLD='\033[1m'; NC='\033[0m'
ok()   { echo -e "${GREEN}  ✓${NC} $*"; }
warn() { echo -e "${YELLOW}  !${NC} $*"; }
err()  { echo -e "${RED}  ✗${NC} $*"; }
step() { echo -e "\n${BOLD}${CYAN}▸ $*${NC}"; }

[ "$(id -u)" -eq 0 ] || { err "root olarak calistirin: sudo $0"; exit 1; }

echo -e "${BOLD}${CYAN}"
echo "================================================"
echo "  EdgeMC Network - systemd Kurulumu"
echo "================================================"
echo -e "${NC}"
echo "  Paket dizini: $BASE_DIR"

# --- 0) On kontrol ----------------------------------------------------------
step "Ön kontrol"
if ! command -v java >/dev/null 2>&1; then
    err "java bulunamadı. Once JDK kurun: apt install openjdk-21-jdk"
    exit 1
fi
JAVA_VER=$(java -version 2>&1 | head -1 | grep -oE '"[0-9]+' | tr -d '"')
ok "Java bulundu: $JAVA_VER"
if [ -n "$JAVA_VER" ] && [ "$JAVA_VER" -lt 21 ]; then
    warn "Java $JAVA_VER — Paper 1.21.11 için JDK 21+ önerilir"
fi

for d in velocity lobby smp kitpvp; do
    [ -d "$BASE_DIR/$d" ] || { err "dizin eksik: $BASE_DIR/$d"; exit 1; }
    if [ -d "$BASE_DIR/$d/world" ] || [ "$d" = "velocity" ]; then
        ok "$d hazır"
    else
        warn "$d/world yok — sunucu ilk acilista dunyayi olusturacak"
    fi
done

# --- 1) Sistem kullanıcısı --------------------------------------------------
step "Sistem kullanıcısı: $MC_USER"
if id "$MC_USER" &>/dev/null; then
    ok "kullanıcı zaten var"
else
    useradd --system --create-home --home-dir "$BASE_DIR" \
            --shell /usr/sbin/nologin "$MC_USER"
    ok "olusturuldu"
fi

# --- 2) Izinler -------------------------------------------------------------
step "Dosya izinleri"
chown -R "$MC_USER:$MC_USER" "$BASE_DIR"
# Dunya verisi ve plugin'lar yazilabilir olmali
for d in velocity lobby smp kitpvp; do
    mkdir -p "$BASE_DIR/$d/logs"
    chmod +x "$BASE_DIR/baslat.sh" "$BASE_DIR/durdur.sh" 2>/dev/null || true
done
chmod +x "$BASE_DIR/baslat.sh" "$BASE_DIR/durdur.sh"
ok "sahiplik $MC_USER'a aktarildi"

# --- 3) systemd servisleri --------------------------------------------------
step "systemd servisleri kuruluyor"

install_unit() {
    local name="$1" tmpl="$2"
    # tmpl dosyasindaki yollari gercek paket dizinine cevir
    sed "s#/opt/edgemc#${BASE_DIR}#g" "$BASE_DIR/systemd/$tmpl" > "/etc/systemd/system/$name"
    systemctl daemon-reload
    systemctl enable "$name" >/dev/null 2>&1
    ok "$name etkin"
}

# Velocity
cat > /etc/systemd/system/edgemc-velocity.service <<EOF
[Unit]
Description=EdgeMC Network - Velocity Proxy
After=network-online.target
Wants=network-online.target
StartLimitIntervalSec=300
StartLimitBurst=4

[Service]
Type=simple
User=$MC_USER
Group=$MC_USER
WorkingDirectory=$BASE_DIR/velocity
Environment="JAVA_OPTS=-Xms512M -Xmx1024M"
ExecStart=/usr/bin/java \$JAVA_OPTS -jar velocity.jar
Restart=on-failure
RestartSec=15
KillSignal=SIGTERM
KillMode=mixed
TimeoutStopSec=90
NoNewPrivileges=true
PrivateTmp=true
ProtectSystem=full
ProtectHome=true
RestrictSUIDSGID=true
ReadWritePaths=$BASE_DIR/velocity
StandardOutput=append:$BASE_DIR/velocity/logs/latest.log
StandardError=append:$BASE_DIR/velocity/logs/latest.log

[Install]
WantedBy=multi-user.target
EOF
ok "edgemc-velocity.service"

# Backends
for spec in "lobby:1024M:2048M" "smp:2048M:4096M" "kitpvp:1024M:2048M"; do
    IFS=: read -r NAME XMS XMX <<< "$spec"
    cat > "/etc/systemd/system/edgemc-$NAME.service" <<EOF
[Unit]
Description=EdgeMC Network - ${NAME^}
After=network-online.target edgemc-velocity.service
Wants=network-online.target
Requires=edgemc-velocity.service
StartLimitIntervalSec=300
StartLimitBurst=4

[Service]
Type=simple
User=$MC_USER
Group=$MC_USER
WorkingDirectory=$BASE_DIR/$NAME
Environment="JAVA_OPTS=-Xms$XMS -Xmx$XMX -XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=200 -XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:+AlwaysPreTouch -XX:G1NewSizePercent=30 -XX:G1MaxNewSizePercent=40 -XX:G1ReservePercent=20 -XX:G1HeapWastePercent=5 -XX:G1MixedGCCountTarget=4 -XX:InitiatingHeapOccupancyPercent=15 -XX:G1MixedGCLiveThresholdPercent=90 -XX:G1RSetUpdatingPauseTimePercent=5 -XX:SurvivorRatio=32 -XX:+PerfDisableSharedMem -XX:MaxTenuringThreshold=1"
ExecStart=/usr/bin/java \$JAVA_OPTS -jar paper.jar --nogui
Restart=on-failure
RestartSec=15
KillSignal=SIGTERM
KillMode=mixed
TimeoutStopSec=90
NoNewPrivileges=true
PrivateTmp=true
ProtectSystem=full
ProtectHome=true
RestrictSUIDSGID=true
ReadWritePaths=$BASE_DIR/$NAME
StandardOutput=append:$BASE_DIR/$NAME/logs/latest.log
StandardError=append:$BASE_DIR/$NAME/logs/latest.log

[Install]
WantedBy=multi-user.target
EOF
    ok "edgemc-$NAME.service"
done

systemctl daemon-reload
ok "daemon-reload tamam"

# --- 4) Firewall ------------------------------------------------------------
step "Firewall (yalnizca 25565 disariya)"
if command -v ufw >/dev/null 2>&1; then
    ufw allow 25565/tcp comment 'EdgeMC Velocity giris' 2>/dev/null || ufw allow 25565/tcp
    ok "25565/tcp disariya acik"
    # backends SADECE localhost'ta (server.properties: server-ip=127.0.0.1)
    # yine de yanlislikla acilmis olmasina karsi kapat
    for p in 25566 25567 25568; do
        ufw --force delete allow $p/tcp >/dev/null 2>&1 && warn "$p/tcp kurali kaldirildi" || true
    done
    ok "backend portlari (25566-25568) disarida degil"
else
    warn "ufw bulunamadi — firewall kurali elle ayarlanmali"
fi

# --- 5) Yedekleme -----------------------------------------------------------
step "Gunluk yedekleme (03:30)"
cat > /usr/local/bin/edgemc-yedekle <<EOF
#!/bin/bash
# EdgeMC gunluk yedekleme — $BASE_DIR
set -uo pipefail
DEST="\${EDGEMC_YEDEK_DIZINI:-/opt/edgemc-yedek}"
STAMP=\$(date +\%Y-\%m-\%d_\%H\%M)
mkdir -p "\$DEST"
cd "$BASE_DIR"
for d in velocity lobby smp kitpvp; do
    [ -d "\$d" ] || continue
    tar czf "\$DEST/\${d}_\${STAMP}.tar.gz" \\
        --exclude='logs/*' --exclude='cache/*' --exclude='.paper-remapped' \\
        --exclude='libraries/*' --exclude='versions/*' --exclude='*.jar' \\
        "\$d" 2>/dev/null || true
done
# 14 gunden eskisini sil
find "\$DEST" -name '*.tar.gz' -mtime +14 -delete 2>/dev/null || true
EOF
chmod +x /usr/local/bin/edgemc-yedekle
ok "/usr/local/bin/edgemc-yedekle olusturuldu"

if ! crontab -l 2>/dev/null | grep -q 'edgemc-yedekle'; then
    ( crontab -l 2>/dev/null; echo "30 3 * * * /usr/local/bin/edgemc-yedekle >> /var/log/edgemc-yedek.log 2>&1" ) | crontab -
    ok "crontab eklendi (03:30)"
else
    ok "crontab zaten var"
fi

# --- 6) Baslat --------------------------------------------------------------
echo
echo -e "${BOLD}${YELLOW}════════════════════════════════════════════${NC}"
echo -e "${BOLD}Kurulum tamamlandı.${NC}"
echo -e "${BOLD}${YELLOW}════════════════════════════════════════════${NC}"
echo
echo "  Servisleri simdi baslatmak icin:"
echo -e "    ${BOLD}sudo systemctl start edgemc-velocity${NC}"
echo -e "    ${BOLD}sudo systemctl start edgemc-lobby edgemc-smp edgemc-kitpvp${NC}"
echo
echo "  Durum:"
echo -e "    ${BOLD}systemctl status edgemc-*${NC}"
echo -e "    ${BOLD}journalctl -u edgemc-smp -f${NC}"
echo
echo "  ${YELLOW}Henuz baslatmadiniz. Dunya verisi korunmasi icin"
echo "  baslatmadan once yedek alin:${NC}"
echo -e "    sudo /usr/local/bin/edgemc-yedekle"
