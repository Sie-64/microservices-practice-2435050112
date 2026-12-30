#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
umask 077
for tool in openssl jq; do
    command -v "$tool" >/dev/null || { echo "缺少 $tool" >&2; exit 1; }
done
[[ -f .env ]] || cp .env.example .env
tmp=$(mktemp .env.tmp.XXXXXXXX)
trap 'rm -f "$tmp"' EXIT
# Keep existing credentials and comments. Never execute the contents of .env.
awk -v mysql="$(openssl rand -hex 24)" -v jwt="$(openssl rand -hex 32)" \
    -v token="$(openssl rand -base64 32)" -v identity="$(openssl rand -hex 8)" \
    -v secret="$(openssl rand -hex 32)" '
BEGIN {
    defaults["MYSQL_ROOT_PASSWORD"]=mysql
    defaults["JWT_SECRET"]=jwt
    defaults["NACOS_AUTH_TOKEN"]=token
    defaults["NACOS_AUTH_IDENTITY_KEY"]="nacos-" identity
    defaults["NACOS_AUTH_IDENTITY_VALUE"]=secret
    defaults["NACOS_USERNAME"]="nacos"
    defaults["NACOS_PASSWORD"]=""
    defaults["NACOS_GROUP"]="COURSE_GROUP"
    defaults["NACOS_SERVER_ADDR"]="nacos:8848"
    defaults["NACOS_CONSOLE_URL"]="http://localhost:18080"
}
/^[A-Z_]+=/{
    key=substr($0,1,index($0,"=")-1)
    value=substr($0,index($0,"=")+1)
    seen[key]=1
    if ((key in defaults) && (value == "" || value ~ /^(""|\047\047|change_me|your_mysql_root_password_here|your_secure_password_here|your_secure_base64_token_here|replace_with_base64_secret|serverIdentity|security|replace_me|your_nacos_admin_password)$/))
        $0=key "=" defaults[key]
}
{print}
END { for (key in defaults) if (!(key in seen)) print key "=" defaults[key] }
' .env > "$tmp"
mv "$tmp" .env
echo "本地环境变量已准备，密钥仅保存在 .env。"
