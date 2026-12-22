#!/usr/bin/env bash
# Exporte un site en version statique avec wget.
# Usage : ./export.sh <url> <dossier_sortie>

if [ $# -ne 2 ]; then
  echo "Usage : $0 <url> <dossier_sortie>" >&2
  exit 1
fi

URL="$1"
OUT="${2%/}"
MARQUEUR=".wp-statique"   # signale un dossier créé par ce script

command -v wget >/dev/null || { echo "Erreur : wget n'est pas installé." >&2; exit 1; }

# Sécurité : ne jamais écraser un dossier qui contient autre chose qu'un export.
case "$OUT" in
  ""|.|..) echo "Erreur : dossier de sortie invalide." >&2; exit 1 ;;
esac
if [ -e "$OUT" ] && [ ! -f "$OUT/$MARQUEUR" ] && [ -n "$(ls -A "$OUT" 2>/dev/null)" ]; then
  echo "Erreur : '$OUT' existe et n'est pas un ancien export." >&2
  exit 1
fi

# On télécharge dans un dossier temporaire : en cas d'échec, l'ancienne version reste.
mkdir -p "$(dirname "$OUT")" || exit 1
TMP="$(mktemp -d "$(dirname "$OUT")/.export.XXXXXX")" || exit 1
trap 'rm -rf "$TMP"' EXIT

echo "Export de $URL ..."
wget --mirror --page-requisites --convert-links --adjust-extension \
     --no-parent --no-host-directories --restrict-file-names=windows \
     --wait=0.2 --no-verbose --execute robots=off \
     --directory-prefix="$TMP" "$URL"
CODE=$?

# Code 8 = certaines pages en erreur (ex. 404) : on garde le reste.
if [ $CODE -ne 0 ] && [ $CODE -ne 8 ]; then
  echo "Échec (code wget $CODE). Ancienne version conservée." >&2
  exit 1
fi
if [ -z "$(find "$TMP" -name '*.html' -print -quit)" ]; then
  echo "Échec : aucune page HTML récupérée. Ancienne version conservée." >&2
  exit 1
fi

touch "$TMP/$MARQUEUR"
chmod 755 "$TMP"
rm -rf "$OUT"
mv "$TMP" "$OUT" || exit 1

[ $CODE -eq 8 ] && echo "Attention : certains liens sont en erreur (voir ci-dessus)."
echo "Terminé : $(find "$OUT" -type f ! -name "$MARQUEUR" | wc -l) fichiers dans '$OUT'."