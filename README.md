<div align="center">

<img src="docs/media/icon.svg" width="96" alt="Icône de Flashdate">

# Flashdate

**Une photo de ta galerie, trois roues, trois essais. Devine quand elle a été prise.**

[![Version](https://img.shields.io/github/v/release/zoltex999/flashdate?label=version&color=FF4F8A)](https://github.com/zoltex999/flashdate/releases)
![Android 10+](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white)
![Hors ligne](https://img.shields.io/badge/hors%20ligne-100%25-black)

<table>
<tr>
<td width="25%"><img src="docs/media/home.png" alt="Accueil : le nombre de photos jouables, le dernier score et la moyenne"></td>
<td width="25%"><img src="docs/media/guess.png" alt="Une partie : la photo, les roues jour, mois et année, et l'indice trop tôt"></td>
<td width="25%"><img src="docs/media/reveal.png" alt="La révélation : la vraie date tamponnée sur la photo et le score sur 100"></td>
<td width="25%"><img src="docs/media/stats.png" alt="Les stats : parties, meilleur score, écart moyen et répartition des scores"></td>
</tr>
</table>

</div>

## Pourquoi

Tu as des milliers de photos et tu ne sais plus si ce barbecue date de 2019 ou de 2021. Flashdate en tire une au hasard et te fait deviner la date. Ça ravive des souvenirs et c'est plus dur qu'on croit.

## Ce qu'il y a dedans

- 🎯 **Trois essais** : après chaque essai, un indice TROP TÔT ou TROP TARD. Tu gardes ton score ou tu retentes, avec une pénalité.
- 🧮 **Un score sur 100** : plus tu es proche, plus tu marques. Le bon mois et la bonne année rapportent des bonus, et seule la date exacte vaut 100.
- 🕰️ **Les vieilles photos d'abord** : le tirage les favorise et évite de reproposer la même période.
- 🧹 **Que des vraies photos** : seulement celles qui ont une date EXIF et un appareil photo. Les captures d'écran, les images WhatsApp et les doublons sont écartés.
- 📊 **Stats et historique** : moyenne, meilleur score, écart moyen, tes meilleures années.
- 🌍 **Trois langues** : français, English, Deutsch.
- 🔒 **Rien ne sort du téléphone** : aucune permission Internet, aucun compte, aucune copie de tes photos.

## Installer

1. Télécharge `Flashdate.apk` depuis la [dernière release](https://github.com/zoltex999/flashdate/releases/latest) sur ton téléphone (Android 10 ou plus).
2. Ouvre-le et autorise l'installation quand Android le demande.
3. Choisis ta langue, donne accès à tes photos, et joue.

Pour mettre à jour, installe la nouvelle version par-dessus : tes parties sont gardées. L'app ne se met jamais à jour toute seule.

## Compiler

Il faut le JDK 17 ou plus récent et le SDK Android 37.2.

```powershell
.\gradlew.bat assembleRelease
```

Le build release lit `keystore.properties` à la racine (voir `keystore.properties.example`) et refuse de se signer sans lui. Garde toujours le même keystore et augmente `versionCode` pour qu'une mise à jour s'installe par-dessus. Pour un build de test : `.\gradlew.bat assembleDebug`.

## Comment ça marche

L'app lit MediaStore et indexe dans une base Room locale les photos qui ont une date `DateTimeOriginal`. Elle regroupe les rafales prises à moins de 10 minutes d'intervalle et filtre les quasi-doublons par dHash. Il faut au moins 15 photos jouables. Le score additionne une proximité de 70 points au maximum, qui diminue avec l'écart en jours et tolère d'autant plus d'écart que la photo est vieille, plus 20 points pour la bonne année et 10 pour le bon mois.
