#!/usr/bin/env bash
set -euo pipefail

server_dir="${1:?Usage: paper-runtime-smoke-test.sh <server-directory>}"
paper_version="${PAPER_VERSION:-1.21.11}"
user_agent="${PAPER_USER_AGENT:-AdvancedFirearmSystems-CI (https://github.com/woxlo1/AdvancedFirearmSystems)}"
api_url="https://fill.papermc.io/v3/projects/paper/versions/${paper_version}/builds"

mkdir -p "${server_dir}/plugins"

plugin_jar="$(
    find afs-plugin/build/libs -maxdepth 1 -type f -name '*.jar' ! -name '*-sources.jar' |
        sort |
        head -n 1
)"
test -n "${plugin_jar}"
cp "${plugin_jar}" "${server_dir}/plugins/advanced-firearm-systems.jar"

builds_response="$(
    curl --fail --silent --show-error --location --retry 3         --header "User-Agent: ${user_agent}"         "${api_url}"
)"
paper_url="$(
    jq --raw-output --exit-status         'first(.[] | select(.channel == "STABLE") | .downloads."server:default".url)'         <<<"${builds_response}"
)"
paper_build_id="$(
    jq --raw-output --exit-status \
        'first(.[] | select(.channel == "STABLE") | (.build // .id // .version // "unknown"))' \
        <<<"\${builds_response}"
)"
printf 'Resolved stable Paper build: version=%s build=%s url=%s\n' \
    "\${paper_version}" "\${paper_build_id}" "\${paper_url}"

paper_sha256="$(
    jq --raw-output --exit-status         'first(.[] | select(.channel == "STABLE") | .downloads."server:default".checksums.sha256)'         <<<"${builds_response}"
)"

curl --fail --silent --show-error --location --retry 3     --header "User-Agent: ${user_agent}"     "${paper_url}"     --output "${server_dir}/paper.jar"
printf '%s  %s\n' "${paper_sha256}" "${server_dir}/paper.jar" |
    sha256sum --check --status

printf 'eula=true\n' > "${server_dir}/eula.txt"

server_log="${server_dir}/server.log"
(
    cd "${server_dir}"
    exec java -Xms512M -Xmx1G -jar paper.jar --nogui
) >"${server_log}" 2>&1 &
server_pid=$!

cleanup() {
    kill -TERM "${server_pid}" 2>/dev/null || true
    wait "${server_pid}" 2>/dev/null || true
}
trap cleanup EXIT

verified=false
for ((attempt = 0; attempt < 180; attempt++)); do
    if grep -q "Enabling AdvancedFirearmSystems v" "${server_log}" &&
        grep -q "Paper platform adapter initialized." "${server_log}"; then
        verified=true
        break
    fi

    if ! kill -0 "${server_pid}" 2>/dev/null; then
        cat "${server_log}"
        echo "Paper exited before the AFS runtime smoke test completed." >&2
        exit 1
    fi
    sleep 1
done

cat "${server_log}"
if [[ "${verified}" != true ]]; then
    echo "Timed out waiting for AFS to enable and initialize its Paper adapter." >&2
    exit 1
fi

echo "Paper runtime smoke test passed for Minecraft ${paper_version}."
