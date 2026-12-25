#!/usr/bin/env bash
# Проходит по сайту как посетитель и как администратор.
# Запуск: bash .github/smoke-test.sh АДРЕС ПАРОЛЬ_АДМИНКИ
# Создаёт тестовый заказ, поэтому не запускайте на рабочем сайте.
set -euo pipefail

URL=$1
PASSWORD=$2
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

request() { curl -sS -b "$TMP/cookies" -c "$TMP/cookies" -o "$TMP/page" "$@"; }

fail() { echo "ОШИБКА: $1"; head -c 2000 "$TMP/page" 2>/dev/null || true; exit 1; }

# page ПУТЬ ТЕКСТ: страница открылась целиком и содержит текст
page() {
    local code
    code=$(request -w '%{http_code}' "$URL$1")
    [ "$code" = 200 ] || fail "$1 вернул код $code"
    grep -q "$2" "$TMP/page" || fail "на $1 нет текста «$2»"
    grep -q '</html>' "$TMP/page" || fail "$1 оборвалась на середине"
    echo "OK  $1"
}

# Токен CSRF с последней открытой страницы
csrf() { grep -o 'name="_csrf" value="[^"]*"' "$TMP/page" | head -1 | cut -d'"' -f4; }

# send ПУТЬ КУДА ПОЛЯ...: форма отправлена, сервер перенаправил куда надо
send() {
    local path=$1 expected=$2 token result args=()
    shift 2
    token=$(csrf) || fail "нет токена CSRF для $path"
    for field in "$@"; do args+=(--data-urlencode "$field"); done
    result=$(request -w '%{http_code} %{redirect_url}' --data-urlencode "_csrf=$token" "${args[@]}" "$URL$path")
    [[ "$result" == 302\ *"$expected"* ]] || fail "$path: ожидали переход на $expected, получили $result"
    echo "OK  отправка $path"
}

for i in $(seq 60); do
    [ "$(curl -s "$URL/health" || true)" = ok ] && break
    [ "$i" = 60 ] && fail "приложение не запустилось за 2 минуты"
    sleep 2
done

# Посетитель
page / "Каталог"
send /cart/add / productId=4 quantity=1
page /cart "Оформление заказа"
send /checkout /order-done "fullName=Проверка" email=ci@example.com phone= "city=Бишкек"
page /order-done "оформлен"

# Без входа админка закрыта
result=$(request -w '%{http_code} %{redirect_url}' "$URL/admin/customers")
[[ "$result" == 302\ */login* ]] || fail "админка открыта без пароля: $result"
echo "OK  админка закрыта"

# Администратор
page /login "Вход в админку"
send /login /admin/ username=admin "password=$PASSWORD"
page /admin/orders "Проверка"
page /admin/products "Чистый код"
page /admin/products/1 "Изменить товар"
page /admin/products/new "Новый товар"
page /admin/customers "ci@example.com"
page /admin/customers/1 "Изменить покупателя"
page "/admin/reports?minTotal=0" "Выручка по категориям"

echo "Всё работает"
