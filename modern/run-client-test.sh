#!/bin/sh
set -u
loader="$1"
root="/home/pupusas/Documents/MODDING/CubosChunkos/modern"
port=25577
cd "$root/$loader" || exit 1
export JAVA_HOME=/usr/lib/jvm/openjdk25
export CUBICCHUNKS_CUBIC=true
export CUBICCHUNKS_SMOKE_TEST=1
export CUBICCHUNKS_CLIENT_SMOKE=1

echo ">>> starting $loader server"
./gradlew --no-daemon runServer > "clienttest-$loader-server.log" 2>&1 &
server_pid=$!

i=0
while [ "$i" -lt 240 ]; do
  if grep -q 'Done (' "clienttest-$loader-server.log" 2>/dev/null; then
    echo ">>> server ready after $i checks"
    break
  fi
  if [ ! -d "/proc/$server_pid" ]; then
    echo ">>> server process exited early"
    break
  fi
  sleep 2
  i=$((i + 1))
done

echo ">>> launching $loader client"
if [ "$loader" = "fabric" ]; then
  timeout 300 ./gradlew --no-daemon runClient --args="--quickPlayMultiplayer 127.0.0.1:$port" > "clienttest-$loader-client.log" 2>&1
else
  timeout 300 ./gradlew --no-daemon runClient > "clienttest-$loader-client.log" 2>&1
fi
client_status=$?

kill "$server_pid" 2>/dev/null
sleep 3
kill -9 "$server_pid" 2>/dev/null
wait "$server_pid" 2>/dev/null

echo ">>> client exit status: $client_status"
echo ">>> server highlights"
grep -E 'CUBICCHUNKS_CLIENT_SMOKE|CUBICCHUNKS_SMOKE|Done \(' "clienttest-$loader-server.log" | tail -20
echo ">>> client highlights"
grep -E 'CUBICCHUNKS_CLIENT|CubicChunks client|CubicChunks: CubeMap|Done|Exception|GLFW|OpenGL' "clienttest-$loader-client.log" | tail -40
