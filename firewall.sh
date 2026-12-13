#!/usr/bin/env bash

set -euo pipefail

ROLE="${1:-}"
NGINX_IP="${NGINX_IP:-}"
BACKEND_IP="${BACKEND_IP:-}"
SSH_PORT="${SSH_PORT:-22}"
APP_PORT="${APP_PORT:-8080}"
DB_PORT="${DB_PORT:-5432}"

die() { echo "ERROR: $*" >&2; exit 1; }

[[ $EUID -eq 0 ]] || die "run as root (sudo)"
command -v nft >/dev/null || die "nftables is not installed: apt install -y nftables"

check_ip() {
    [[ "$1" =~ ^([0-9]{1,3}\.){3}[0-9]{1,3}$ ]] || die "$2 must be an IPv4 address, got '${1:-<empty>}'"
}

case "$ROLE" in
    nginx)
        RULE="tcp dport { 80, 443 } accept comment \"HTTP/HTTPS from anyone\""
        ;;
    backend)
        check_ip "$NGINX_IP" NGINX_IP
        RULE="ip saddr ${NGINX_IP} tcp dport ${APP_PORT} accept comment \"REST API from nginx container only\""
        ;;
    database)
        check_ip "$BACKEND_IP" BACKEND_IP
        RULE="ip saddr ${BACKEND_IP} tcp dport ${DB_PORT} accept comment \"PostgreSQL from backend container only\""
        ;;
    *)
        die "usage: $0 nginx | NGINX_IP=<ip> $0 backend | BACKEND_IP=<ip> $0 database"
        ;;
esac

NEW_RULES="$(mktemp)"
OLD_RULES="$(mktemp)"
trap 'rm -f "$NEW_RULES" "$OLD_RULES"' EXIT

cat > "$NEW_RULES" <<EOF
#!/usr/sbin/nft -f
flush ruleset

table inet company_brain {
    chain input {
        type filter hook input priority 0; policy drop;

        iifname "lo" accept
        ct state established,related accept
        ct state invalid drop

        meta l4proto { icmp, ipv6-icmp } accept
        udp sport 67 udp dport 68 accept

        tcp dport ${SSH_PORT} accept comment "SSH"

        ${RULE}
    }

    chain forward {
        type filter hook forward priority 0; policy drop;
    }
}
EOF

nft -c -f "$NEW_RULES" || die "generated ruleset is invalid, nothing was changed"

nft list ruleset > "$OLD_RULES"
nft -f "$NEW_RULES"
echo "Rules for role '${ROLE}' are active."
echo "Open a SECOND terminal and check that SSH still works."

read -r -t 30 -p "Type 'yes' within 30 seconds to keep the rules: " ANSWER || true
echo
if [[ "${ANSWER:-}" != "yes" ]]; then
    nft flush ruleset
    nft -f "$OLD_RULES"
    die "no confirmation - previous rules restored"
fi

[[ -f /etc/nftables.conf ]] && cp /etc/nftables.conf "/etc/nftables.conf.bak.$(date +%s)"
cp "$NEW_RULES" /etc/nftables.conf
systemctl enable nftables >/dev/null 2>&1 || echo "NOTE: could not enable nftables.service, rules will not survive a reboot"
echo "Rules saved to /etc/nftables.conf"
