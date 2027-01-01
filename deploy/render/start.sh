#!/bin/bash
set -euo pipefail
umask 077
fail() { echo "$1" >&2; exit 1; }

[[ ${PORT:-} == 10000 ]] || fail 'Expected PORT=10000.'
[[ ${RENDER_EXTERNAL_HOSTNAME:-} =~ ^[a-z0-9-]+\.onrender\.com$ ]] || fail 'Expected the Render HTTPS hostname.'
: "${DB_USERNAME:?Database user missing}" "${DB_PASSWORD:?Database password missing}" "${DB_NAME:?Database name missing}"
: "${INTERNAL_DATABASE_URL:?Private database URL missing}" "${PENNYWISE_RSA_B64:?Missing signing key}"
# Keep the password out of the JDBC URL, Java arguments and Nginx environment.
endpoint=${INTERNAL_DATABASE_URL##*@}
endpoint=${endpoint%%/*}
[[ $endpoint =~ ^dpg-[a-z0-9-]+(:5432)?$ ]] || fail 'Expected a private Render Postgres hostname.'
[[ $DB_NAME =~ ^[a-zA-Z0-9_]+$ ]] || fail 'Invalid database name.'
unset INTERNAL_DATABASE_URL
export DB_URL="jdbc:postgresql://$endpoint/$DB_NAME?TimeZone=UTC"
export JWT_ISSUER="https://$RENDER_EXTERNAL_HOSTNAME" FRONTEND_ORIGIN="https://$RENDER_EXTERNAL_HOSTNAME"
export JWT_AUDIENCE=finance-api SECURE_COOKIES=true REFRESH_COOKIE_SAME_SITE=Lax
export SPRING_PROFILES_ACTIVE=container SERVER_ADDRESS=127.0.0.1 SERVER_PORT=8080
export SERVER_FORWARD_HEADERS_STRATEGY=framework
export SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE=4 SPRING_DATASOURCE_HIKARI_MINIMUMIDLE=1
export SERVER_TOMCAT_THREADS_MAX=24 SERVER_TOMCAT_THREADS_MINSPARE=2

runtime=$(mktemp -d /tmp/pennywise.XXXXXXXX)
cleanup() {
    trap - TERM INT EXIT
    if [[ -n ${proxy_pid:-} ]]; then kill -QUIT "$proxy_pid" 2>/dev/null || true; fi
    if [[ -n ${api_pid:-} ]]; then kill -TERM "$api_pid" 2>/dev/null || true; fi
    wait || true
    rm -rf -- "$runtime"
}
trap cleanup EXIT
trap 'exit 0' TERM INT
export JWT_PRIVATE_KEY_PATH="$runtime/jwt-private.pem" JWT_PUBLIC_KEY_PATH="$runtime/jwt-public.pem"
printf '%s' "$PENNYWISE_RSA_B64" | openssl base64 -d -A > "$JWT_PRIVATE_KEY_PATH"
unset PENNYWISE_RSA_B64
openssl pkey -in "$JWT_PRIVATE_KEY_PATH" -pubout -out "$JWT_PUBLIC_KEY_PATH"
sed "s/__HOST__/$RENDER_EXTERNAL_HOSTNAME/g" /app/nginx.conf > "$runtime/nginx.conf"
env -i PATH="$PATH" nginx -e stderr -t -c "$runtime/nginx.conf"
java -XX:+UseSerialGC -XX:ActiveProcessorCount=1 -XX:TieredStopAtLevel=1 -XX:+ExitOnOutOfMemoryError \
    -Xms48m -Xmx224m -Xss512k -Djava.security.egd=file:/dev/./urandom -jar /app/app.jar &
api_pid=$!
env -i PATH="$PATH" nginx -e stderr -c "$runtime/nginx.conf" -g 'daemon off;' &
proxy_pid=$!
wait -n "$api_pid" "$proxy_pid" || true
fail 'A demo process stopped.'
