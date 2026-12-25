#!/bin/sh
# Multiplayer check (max 15 min): starts the dev server (run-net/, the dev player "Dev" is an operator), waits for it,
# runs the client scene selftest/NetScene that joins it, then stops the server and prints the checks and errors of
# both. PORT is the server port (25610 by default). Extra gradle arguments are passed on to both (-Pneo_version=21.1.197 -Pno_jei).
cd "$(dirname "$0")/.." || exit 1
. tools/watchdog.sh
kill_dev() { pkill -f 'fml.modFolders=inspirations' 2>/dev/null; }
kill_dev
PORT=${PORT:-25610}
if lsof -nP -iTCP:"$PORT" -sTCP:LISTEN >/dev/null 2>&1; then echo "port $PORT is in use, set PORT"; exit 1; fi
rm -rf run-net/world build-netserver.log build-netclient.log
rm -f run-net/config/inspirations-*.toml run/config/inspirations-*.toml
mkdir -p run-net/defaultconfigs && echo "eula=true" > run-net/eula.txt
# the milk cooldown is off by default, the scene checks it; a new world copies defaultconfigs into serverconfig
printf '[tweaks.milkCooldown]\n\tenable = true\n' > run-net/defaultconfigs/inspirations-server.toml
printf 'online-mode=false\nspawn-protection=0\ndifficulty=peaceful\nserver-port=%s\n' "$PORT" > run-net/server.properties
# The offline UUID of "Dev"
uuid=$(python3 -c 'import hashlib,uuid;h=bytearray(hashlib.md5(b"OfflinePlayer:Dev").digest());h[6]=h[6]&0x0f|0x30;h[8]=h[8]&0x3f|0x80;print(uuid.UUID(bytes=bytes(h)))')
echo "[{\"uuid\":\"$uuid\",\"name\":\"Dev\",\"level\":4,\"bypassesPlayerLimit\":false}]" > run-net/ops.json
# the client scenes may have left another language in the options
[ -f run/options.txt ] && sed -i '' 's/^lang:.*/lang:en_us/' run/options.txt
./gradlew runNetServer --console=plain "$@" > build-netserver.log 2>&1 &
wait_started build-netserver.log && run_watched build-netclient.log 600 ./gradlew runNetClient --console=plain "-Pnet_port=$PORT" "$@"
pkill -f 'fml.modFolders=inspirations' 2>/dev/null; sleep 3; pkill -9 -f 'fml.modFolders=inspirations' 2>/dev/null
wait 2>/dev/null
grep -E '\[scene\] (CHECK|DONE)' build-netclient.log | sed -E 's/^.*\[scene\] //'
echo "--- server errors"
grep -E '/(ERROR|FATAL)\]|Caused by|Exception|lost connection|kicked' build-netserver.log | sed -E 's/^\[[^]]*\] //' | cut -c1-300 | sort | uniq -c | sort -rn | head -20
echo "--- client errors"
grep -E '/(ERROR|FATAL)\]|Caused by|Exception|Disconnected' build-netclient.log | sed -E 's/^\[[^]]*\] //' | cut -c1-300 | sort | uniq -c | sort -rn | head -20
