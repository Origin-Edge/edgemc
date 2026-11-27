#!/bin/bash
# =============================================================================
#  EdgeMC Network - Master Server Manager
#  surum: 2.0.0
# =============================================================================
#  Kullanim:
#    ./baslat.sh start | stop | restart | status | logs <s> | <sunucu_adi>
#
#  Not: Bu script nohup ile calisir ve PID dosyasina yazar. Kalici (reboot
#  sonrasi otomatik) calisma icin systemd uygulayin:
#    sudo ./systemd/kur.sh
# =============================================================================

set -uo pipefail

BASE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

GREEN='\033[0;32m'; BLUE='\033[0;34m'; YELLOW='\033[1;33m'
RED='\033[0;31m'; CYAN='\033[0;36m'; BOLD='\033[1m'; NC='\033[0m'

# --- Ortak JVM bayraklari ---------------------------------------------------
JVM_OPTS="-XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=200 -XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:+AlwaysPreTouch -XX:G1NewSizePercent=30 -XX:G1MaxNewSizePercent=40 -XX:G1ReservePercent=20 -XX:G1HeapWastePercent=5 -XX:G1MixedGCCountTarget=4 -XX:InitiatingHeapOccupancyPercent=15 -XX:G1MixedGCLiveThresholdPercent=90 -XX:G1RSetUpdatingPauseTimePercent=5 -XX:SurvivorRatio=32 -XX:+PerfDisableSharedMem -XX:MaxTenuringThreshold=1"

# --- Sunucu tanimlari -------------------------------------------------------
declare -A SERVER_PORT=([velocity]=25565 [lobby]=25567 [smp]=25566 [kitpvp]=25568)
declare -A SERVER_XMS=([velocity]=512M  [lobby]=1024M [smp]=2048M [kitpvp]=1024M)
declare -A SERVER_XMX=([velocity]=1024M [lobby]=2048M [smp]=4096M [kitpvp]=2048M)
# Sunucuya ozel RAM ayari (depoya girmez): ornek icin ram.conf.ornek
[ -f "$BASE_DIR/ram.conf" ] && source "$BASE_DIR/ram.conf"
SERVERS=(velocity lobby smp kitpvp)

# Sunucu sirasi: proxy once, arkasindan backends
declare -A START_DELAY=([velocity]=0 [lobby]=3 [smp]=5 [kitpvp]=7)

log()  { echo -e "${BLUE}[$(date '+%H:%M:%S')]${NC} $*"; }
ok()   { echo -e "${GREEN}  ✓${NC} $*"; }
warn() { echo -e "${YELLOW}  !${NC} $*"; }
err()  { echo -e "${RED}  ✗${NC} $*"; }

# --- yardimcilar ------------------------------------------------------------
pid_file() { echo "$BASE_DIR/$1/.pid"; }

is_running() {
    local pf; pf="$(pid_file "$1")"
    [ -f "$pf" ] || return 1
    local pid; pid="$(cat "$pf" 2>/dev/null)"
    [ -n "$pid" ] || return 1
    kill -0 "$pid" 2>/dev/null
}

# PID dosyasi silinmis olsa bile, ayni dizinde calisan java'yi bul.
# Boylece baslat.sh iki kez calistirilirsa kopucuk olusmaz.
find_orphan() {
    pgrep -f "cd $BASE_DIR/$1" 2>/dev/null | head -1
}

# Baslatma oncesi dogrulama. Sunucunun hic acilmamis olmasinin
# en sik sebebi eula.txt -> eula=true degil.
preflight() {
    local name="$1" dir="$BASE_DIR/$1" errs=0

    if [ ! -d "$dir" ]; then
        err "$name: dizin yok ($dir)"; return 1
    fi
    # Velocity'nin EULA dosyasi yoktur; yalnizca Paper sunuculari icin denetlenir
    if [ "$name" != "velocity" ] && { [ ! -f "$dir/eula.txt" ] || ! grep -q '^eula=true' "$dir/eula.txt" 2>/dev/null; }; then
        err "$name: eula.txt 'eula=true' degil — sunucu acilmayacak"
        err "       duzelt: sed -i 's/^eula=.*/eula=true/' $dir/eula.txt"
        errs=$((errs+1))
    fi
    if [ "$name" != "velocity" ] && [ ! -f "$dir/paper.jar" ]; then
        err "$name: paper.jar bulunamadi"; errs=$((errs+1))
    fi
    if [ "$name" = "velocity" ] && [ ! -f "$dir/velocity.jar" ]; then
        err "$name: velocity.jar bulunamadi"; errs=$((errs+1))
    fi
    if ! command -v java >/dev/null 2>&1; then
        err "java bulunamadi (PATH). JDK 21+ gerekli."; errs=$((errs+1))
    fi
    return $errs
}

# --- Velocity yonlendirme anahtari ------------------------------------------
# Anahtar depoda tutulmaz: ilk acilista rastgele uretilir ve uc alt sunucunun
# paper-global.yml dosyasina yazilir. Depoda bir sure acikta kalmis eski anahtar
# (asagidaki ozet) gorulurse o da yenilenir.
ESKI_SIR_OZETI="b4774a9bee999b1a514c34e4594331fa951dbb9146d6e10197f49ad06a6cc989"
sir_hazirla() {
    local f="$BASE_DIR/velocity/forwarding.secret" sir=""
    [ -f "$f" ] && sir="$(tr -d '\r\n' < "$f")"
    if [ -z "$sir" ] || [ "$(printf '%s' "$sir" | sha256sum | cut -d' ' -f1)" = "$ESKI_SIR_OZETI" ]; then
        sir="$(head -c 64 /dev/urandom | base64 | tr -dc 'A-Za-z0-9' | head -c 40)"
        (umask 077; printf '%s\n' "$sir" > "$f")
        ok "Velocity yonlendirme anahtari uretildi"
    fi
    local s pg
    for s in lobby smp kitpvp; do
        pg="$BASE_DIR/$s/config/paper-global.yml"
        [ -f "$pg" ] && sed -i "s|^    secret: .*|    secret: '$sir'|" "$pg"
    done
}

start_one() {
    local name="$1"
    local dir="$BASE_DIR/$name"
    sir_hazirla

    if is_running "$name"; then
        warn "$name zaten calisiyor (PID $(cat "$(pid_file "$name")"))"; return 0
    fi

    # eski kopuk PID dosyasini temizle
    rm -f "$(pid_file "$name")"

    local orphan; orphan="$(find_orphan "$name")"
    if [ -n "$orphan" ]; then
        warn "$name PID dosyasi yok ama bir surec bulundu (PID $orphan) — onu kullaniyorum"
        echo "$orphan" > "$(pid_file "$name")"
        return 0
    fi

    if ! preflight "$name"; then
        err "$name baslatilmadi (on kontrolde hata)"
        return 1
    fi

    mkdir -p "$dir/logs"

    # KRITIK: 'cd ... && nohup ... &' yazilsaydi $! alt-kabuk PID'sini verirdi
    # ve durdurmak gercek java surecini oldurmezdi. 'exec' ile degistiriyoruz.
    log "$name baslatiliyor (port ${SERVER_PORT[$name]}, RAM ${SERVER_XMS[$name]}-${SERVER_XMX[$name]})..."
    (
        cd "$dir" || exit 1
        if [ "$name" = "velocity" ]; then
            exec java -Xms"${SERVER_XMS[$name]}" -Xmx"${SERVER_XMX[$name]}" -jar velocity.jar
        else
            exec java $JVM_OPTS -Xms"${SERVER_XMS[$name]}" -Xmx"${SERVER_XMX[$name]}" -jar paper.jar --nogui
        fi
    ) > "$dir/logs/latest.log" 2>&1 &

    local pid=$!
    echo "$pid" > "$(pid_file "$name")"

    # gercekten ayakta mi? 2 saniye bekle
    sleep 2
    if kill -0 "$pid" 2>/dev/null; then
        ok "$name baslatildi (PID $pid)"
    else
        err "$name baslatilamadi — log: $dir/logs/latest.log"
        err "   $(tail -n 3 "$dir/logs/latest.log" 2>/dev/null | tr '\n' ' ')"
        rm -f "$(pid_file "$name")"
        return 1
    fi
}

stop_one() {
    local name="$1"
    local pf; pf="$(pid_file "$name")"

    if ! is_running "$name"; then
        warn "$name zaten durmus"
        rm -f "$pf"
        # kopuk kalmis olabilir
        local orphan; orphan="$(find_orphan "$name")"
        [ -n "$orphan" ] && { warn "$name kopuk sureci sonlandiriliyor (PID $orphan)"; kill "$orphan" 2>/dev/null; }
        return 0
    fi

    local pid; pid="$(cat "$pf")"
    log "$name durduruluyor (PID $pid) — dunya kaydediliyor, 60 sn bekleniyor..."

    # SIGTERM = Paper'in graceful shutdown'i. Dunya verisi ancak boyle saglam kaydedilir.
    kill -TERM "$pid" 2>/dev/null

    for i in $(seq 1 60); do
        kill -0 "$pid" 2>/dev/null || { ok "$name durdu (${i} sn)"; rm -f "$pf"; return 0; }
        sleep 1
    done

    warn "$name 60 sn icinde kapanmadi, zorla sonlandiriliyor"
    kill -KILL "$pid" 2>/dev/null
    sleep 2
    kill -0 "$pid" 2>/dev/null && err "$name hala ayakta! PID $pid elle kontrol edin" || ok "$name zorla durduruldu"
    rm -f "$pf"
}

start_all() {
    echo -e "\n${BOLD}${BLUE}========================================${NC}"
    echo -e "${BOLD}${BLUE}   EDGEMC NETWORK BAŞLATILIYOR...       ${NC}"
    echo -e "${BOLD}${BLUE}========================================${NC}\n"

    local failed=0
    for s in "${SERVERS[@]}"; do
        start_one "$s" || failed=$((failed+1))
        [ "${START_DELAY[$s]}" -gt 0 ] && sleep 1
    done

    echo
    if [ "$failed" -gt 0 ]; then
        echo -e "${BOLD}${RED}  $failed sunucu baslatilamadi${NC}\n"
        return 1
    fi

    echo -e "${BOLD}${GREEN}========================================${NC}"
    echo -e "${BOLD}${GREEN} ✓ TÜM SUNUCULAR BAŞLATILDI${NC}"
    echo -e "${BOLD}${GREEN}========================================${NC}"
    echo -e "  ${CYAN}Oyuncular sunucuya şu adresten bağlanır:${NC}"
    local ip; ip="$(curl -s --max-time 3 ifconfig.me 2>/dev/null || echo '<SUNUCU-IP>')"
    echo -e "  ${BOLD}${GREEN}   ${ip}:25565${NC}"
    echo -e "  ${YELLOW}(Velocity proxy kapisi — arka plandaki portlara baglanmayin)${NC}"
    echo -e "  ${YELLOW}Durdurmak: ./baslat.sh stop${NC}"
    echo -e "  ${YELLOW}Loglar:    ./baslat.sh logs smp${NC}\n"
}

stop_all() {
    echo -e "\n${BOLD}${RED}Tüm Minecraft sunucuları durduruluyor...${NC}"
    # proxy once durmali ki yeni oyuncu kabul edilmesin
    for s in velocity kitpvp smp lobby; do stop_one "$s"; done
    echo -e "${GREEN}✓ Tüm sunucular kapatıldı.${NC}\n"
}

status_all() {
    echo -e "\n${BOLD}${BLUE}=== SUNUCU DURUMLARI ===${NC}"
    local port
    for s in "${SERVERS[@]}"; do
        port="${SERVER_PORT[$s]}"
        if is_running "$s"; then
            local up; up=$(ps -o etime= -p "$(cat "$(pid_file "$s")")" 2>/dev/null | tr -d ' ')
            echo -e "  [${GREEN}●${NC}] ${BOLD}$s${NC} ÇALIŞIYOR  ${GREEN}(PID $(cat "$(pid_file "$s")"), ${up})${NC}  :$port"
        else
            echo -e "  [${RED}○${NC}] ${BOLD}$s${NC} KAPALI${NC}  :$port"
        fi
    done

    # TCP port kontrolu — PID dosyasi yalan soyleyebilir
    local listening; listening=$(ss -tlnH 2>/dev/null | grep -cE ':(25565|25566|25567|25568) ')
    echo -e "  ${CYAN}dinlenen oyun portu: $listening/4${NC}"
    echo
}

show_logs() {
    local name="${1:-smp}"
    [ -d "$BASE_DIR/$name" ] || { err "sunucu yok: $name"; exit 1; }
    echo -e "${YELLOW}Ctrl+C ile cikis${NC}"
    tail -f "$BASE_DIR/$name/logs/latest.log"
}

interactive() {
    echo -e "${BOLD}${CYAN}EdgeMC Sunucu Yönetim Konsolu${NC}"
    echo -e "Kullanım: $0 {start|stop|restart|status|logs <s>|lobby|smp|kitpvp|velocity}\n"
    echo "1) Tüm Sunucuları Başlat      5) Sadece SMP Başlat"
    echo "2) Tüm Sunucuları Durdur      6) Sadece KitPvP Başlat"
    echo "3) Sunucu Durumlarını Gör      7) Sadece Velocity Başlat"
    echo "4) Sadece Lobi Başlat"
    read -rp "Seçiminiz [1-7]: " c
    case "$c" in
        1) start_all ;;      2) stop_all ;;    3) status_all ;;
        4) start_one lobby ;; 5) start_one smp ;; 6) start_one kitpvp ;;
        7) start_one velocity ;;
        *) err "gecersiz secim" ;;
    esac
}

case "${1:-}" in
    start|all)         start_all ;;
    stop)              stop_all ;;
    restart)           stop_all; echo "${YELLOW}3 sn bekleniyor...${NC}"; sleep 3; start_all ;;
    status)            status_all ;;
    logs)              show_logs "${2:-smp}" ;;
    lobby)             start_one lobby ;;
    smp)               start_one smp ;;
    kitpvp)            start_one kitpvp ;;
    velocity)          start_one velocity ;;
    "")                interactive ;;
    *)                 err "bilinmeyen komut: $1"; echo "Kullanim: $0 {start|stop|restart|status|logs <s>|lobby|smp|kitpvp|velocity}"; exit 1 ;;
esac
