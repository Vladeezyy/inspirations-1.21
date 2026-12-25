#!/bin/sh
# Functional self-test (src/selftest/.../SelfTest.java) on a fresh dev server world: under the hang watchdog
# (tools/watchdog.sh, max 15 min): the server stops itself after the result line; prints the result and every error/warning that is not known vanilla noise.
cd "$(dirname "$0")/.." || exit 1
. tools/watchdog.sh
kill_dev() { pkill -f 'fml.modFolders=inspirations' 2>/dev/null; }
kill_dev
rm -rf run/world build-selftest.log
mkdir -p run && echo "eula=true" > run/eula.txt
run_watched build-selftest.log 900 ./gradlew runSelftest --console=plain "$@"
kill_dev
grep -E 'Inspirations selftest\] (PASS|FAILED|FAIL )|Minecraft Crash Report|Failed to start|BUILD FAILED' build-selftest.log | sed -E 's/^\[[^]]*\] //'
echo "--- errors / warnings (vanilla dev noise filtered)"
grep -E '/(ERROR|FATAL|WARN)\]|Caused by|Exception' build-selftest.log \
  | grep -vE 'Inspirations selftest|server.properties|uses unexpected schema|OFFLINE/INSECURE|online-mode|hackers to connect|no attempt to authenticate|LanServerPinger|UnixException|Ambiguity between arguments' \
  | sed -E 's/^\[[^]]*\] //' | cut -c1-300 | sort | uniq -c | sort -rn | head -40

# result: 0 if all checks passed
grep -q "Inspirations selftest\] PASS" build-selftest.log
