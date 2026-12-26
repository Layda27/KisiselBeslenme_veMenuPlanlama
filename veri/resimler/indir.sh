#!/bin/sh
# Besin ve menü fotoğraflarını Wikimedia Commons'tan indirir (serbest lisanslı).
# Fotoğrafların sahipleri ve lisansları kaynaklar.txt içinde.
# Çalıştırma (proje klasöründe): sh veri/resimler/indir.sh
# Yeniden çalıştırılırsa yalnızca eksik olanları indirir.
cd "$(dirname "$0")" || exit 1
toplam=0; eksik=0
while IFS='|' read -r ad dosya lisans sahip; do
  [ -z "$ad" ] && continue
  toplam=$((toplam + 1))
  case "$dosya" in *.png) hedef="$ad.png" ;; *) hedef="$ad.jpg" ;; esac
  [ -s "$hedef" ] && continue
  genislik=500; [ "$ad" = "kapak" ] && genislik=1280
  if curl -fsSL --retry 4 --retry-delay 3 -A "BeslenmeOgrenciProjesi/1.0 (universite odevi)" \
      -o "$hedef.indiriliyor" "https://commons.wikimedia.org/wiki/Special:FilePath/$dosya?width=$genislik"; then
    mv "$hedef.indiriliyor" "$hedef"; echo "tamam   $ad"
  else
    rm -f "$hedef.indiriliyor"; eksik=$((eksik + 1)); echo "OLMADI  $ad"
  fi
  sleep 1
done < kaynaklar.txt
echo "Bitti: $toplam fotoğraftan $((toplam - eksik)) tanesi hazır."
