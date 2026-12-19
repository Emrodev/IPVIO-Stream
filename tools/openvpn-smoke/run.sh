#!/usr/bin/env bash
# macOS host smoke test. Requires JDK 17+, OpenSSL 3, OpenVPN 2.7 and Xcode command line tools.
set -euo pipefail
umask 077
here=$(cd "$(dirname "$0")" && pwd)
work=$(mktemp -d)
server=
stop_server() {
    if [[ -n "$server" ]]; then
        kill "$server" 2>/dev/null || true
        wait "$server" 2>/dev/null || true
        server=
    fi
}
trap 'stop_server; rm -rf "$work"' EXIT
cd "$work"
library=${1:-}
if [[ -z "$library" ]]; then
    jdk=${JAVA_HOME:-$(/usr/libexec/java_home)}
    cmake -S "$here/../../app/src/main/cpp" -B build -G Ninja \
        "-DCMAKE_CXX_FLAGS=-I$jdk/include -I$jdk/include/darwin -DUSE_TUN_BUILDER"
    cmake --build build --parallel 3
    library=$work/build/libipvio_openvpn.dylib
fi
[[ "$library" = /* && -f "$library" ]] || { echo "Use an absolute host library path"; exit 1; }
javac -d . "$here/OpenVpnNative.java"
# Keep the peer open for the lifetime of the test JVM. The worker takes ownership of fds[0].
cc -dynamiclib -x c -o fixture.dylib - <<'C'
#include <sys/socket.h>
int Java_com_ipvio_stream_OpenVpnNative_localPair(void *env, void *client) {
    int fds[2];
    return socketpair(AF_UNIX, SOCK_DGRAM, 0, fds) < 0 ? -1 : fds[0];
}
C
for ca in ca other; do
    openssl req -x509 -newkey ec -pkeyopt ec_paramgen_curve:prime256v1 -nodes -days 1 \
        -subj "/CN=$ca" -keyout "$ca.key" -out "$ca.pem" -addext "basicConstraints=critical,CA:TRUE"
done
for role in client server; do
    openssl req -new -newkey rsa:2048 -nodes -subj "/CN=$role" -keyout "$role.key" -out "$role.csr" 2>keygen.log
    printf "basicConstraints=CA:FALSE\nkeyUsage=digitalSignature,keyEncipherment\nextendedKeyUsage=%sAuth\n" "$role" > "$role.ext"
    openssl x509 -req -in "$role.csr" -CA ca.pem -CAkey ca.key -CAcreateserial -days 1 -out "$role.pem" -extfile "$role.ext"
done
cat > server.conf <<'CONF'
dev null
local 127.0.0.1
tls-server
dh none
ca ca.pem
cert server.pem
key server.key
push "topology subnet"
push "ifconfig 10.77.0.2 255.255.255.0"
push "route 10.77.0.0 255.255.255.0"
push "dhcp-option DNS 10.77.0.1"
verb 3
CONF
for test in rightname wrongname wrongca tcp bare stub stubv2 lzono rejectlzo rejectlz4; do
    proto=udp4
    if [[ "$test" == tcp ]]; then proto=tcp4-server; fi
    port=$((30000 + RANDOM))
    set --
    case "$test" in
        bare) set -- --push "compress" ;;
        stub) set -- --push "compress stub" ;;
        stubv2) set -- --push "compress stub-v2" ;;
        lzono) set -- --push "comp-lzo no" ;;
        rejectlzo) set -- --push "comp-lzo yes" ;;
        rejectlz4) set -- --push "compress lz4" ;;
    esac
    openvpn --config server.conf --proto "$proto" --port "$port" "$@" >server.log 2>&1 &
    server=$!
    for ((i=0;i<60;i++)); do
        if grep -q '127.0.0.1:' server.log; then break; fi
        kill -0 "$server" 2>/dev/null || { cat server.log; exit 1; }
        sleep 0.1
    done
    java --enable-native-access=ALL-UNNAMED com.ipvio.stream.OpenVpnNative "$library" "$test" "$port" || { cat server.log; exit 1; }
    grep -q '127.0.0.1:' server.log
    stop_server
done
