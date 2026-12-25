#!/bin/sh
# Runs a client test scene under the hang watchdog (tools/watchdog.sh, max 15 min): -Pscene=main (src/selftest/.../ClientScene, default) or -Pscene=stress.
# Screenshots in run/screenshots/scene_*.png; prints the checks and the errors of the run. Every run starts from the
# default configs and a new world. Extra gradle arguments are passed on (-Pscene_lang=ru_ru, -Pwith_compat,
# -Pneo_version=21.1.197 -Pno_jei, -Pjfr for a flight recording in run/stress.jfr).
cd "$(dirname "$0")/.." || exit 1
. tools/watchdog.sh
kill_dev() { pkill -f 'fml.modFolders=inspirations' 2>/dev/null; }
rm -rf run/saves/insp_scene run/saves/insp_stress run/screenshots/scene_*.png build-scene.log
rm -f run/config/inspirations-*.toml
case "$*" in *scene=stress*)
	# the stress scene starts from a broken common config
	mkdir -p run/config
	printf '[modules]\n\tbuilding = "maybe"\n[building]\n\tshelf = 42\n\tbookshelf = "yes"\n' > run/config/inspirations-common.toml ;;
esac
run_watched build-scene.log 900 ./gradlew runScene --console=plain "$@"
kill_dev
grep -E '\[scene\] (CHECK|DONE|PERF)' build-scene.log | sed -E 's/^.*\[scene\] //'
ls run/screenshots/ 2>/dev/null | grep scene_
echo "--- errors"
grep -E '/(ERROR|FATAL)\]|Caused by|Exception' build-scene.log | grep -v 'NoSuchFileException: server.properties' | sed -E 's/^\[[^]]*\] //' | cut -c1-300 | sort | uniq -c | sort -rn | head -30
