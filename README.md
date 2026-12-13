<div align="center">

<img src="docs/media/icon.svg" width="96" alt="Icône de Flashdate">

# Flashdate

**Un jeu Android™ qui tire une photo de la galerie et fait deviner sa date de prise de vue.**

Une photo est tirée au hasard dans la galerie, puis sa date se retrouve avec trois roues, en trois essais au plus, pour un score sur 100. Sans compte, sans publicité : les photos restent sur l'appareil.

[![Version](https://img.shields.io/github/v/release/zoltex999/flashdate?label=version&color=FF4F8A)](https://github.com/zoltex999/flashdate/releases)
![Android 10+](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?logo=jetpackcompose&logoColor=white)
![Hors ligne](https://img.shields.io/badge/hors%20ligne-100%25-black)
[![Licence](https://img.shields.io/badge/licence-PolyForm%20NC-lightgrey)](LICENSE.md)

<br>
<a href="https://github.com/zoltex999/flashdate/releases/latest/download/Flashdate.apk"><img src="docs/install.svg" width="350" alt="Installer Flashdate"></a>
<br>

<img src="docs/media/store/strip.png" width="100%" alt="Dater les photos de la galerie en trois essais, un indice plus récente ou plus ancienne après chaque essai, et un score sur 100 selon l'écart avec la date réelle">

</div>

## Fonctionnalités

<table>
<tr><td width="56" align="center"><img src="docs/media/icons/attempts.svg" width="32" alt=""></td><td><b>Trois essais</b><br>Après chaque essai, le joueur garde son score ou retente avec une pénalité : ×0,85 au deuxième essai, ×0,7 au troisième.</td></tr>
<tr><td width="56" align="center"><img src="docs/media/icons/hint.svg" width="32" alt=""></td><td><b>Indice sans ambiguïté</b><br>PLUS RÉCENTE ou PLUS ANCIENNE indique où se situe la photo par rapport à la date proposée.</td></tr>
<tr><td width="56" align="center"><img src="docs/media/icons/score.svg" width="32" alt=""></td><td><b>Score sur 100</b><br>Une part de proximité selon l'écart en jours, plus un bonus pour le bon mois et pour la bonne année. Seule la date exacte vaut 100.</td></tr>
<tr><td width="56" align="center"><img src="docs/media/icons/history.svg" width="32" alt=""></td><td><b>Tirage pondéré</b><br>Les photos anciennes sortent plus souvent, et les périodes déjà jouées récemment sont évitées.</td></tr>
<tr><td width="56" align="center"><img src="docs/media/icons/camera.svg" width="32" alt=""></td><td><b>Vraies photos uniquement</b><br>Seules les photos avec une date EXIF et un appareil sont retenues. Les captures d'écran, les images de messageries et les doublons sont exclus.</td></tr>
<tr><td width="56" align="center"><img src="docs/media/icons/stats.svg" width="32" alt=""></td><td><b>Statistiques et historique</b><br>Moyenne, meilleur score, écart médian, meilleures années.</td></tr>
<tr><td width="56" align="center"><img src="docs/media/icons/language.svg" width="32" alt=""></td><td><b>Trois langues</b><br>Français, anglais et allemand.</td></tr>
</table>

## Confidentialité

<img src="docs/media/icons/lock.svg" width="44" alt="" align="left">

Aucun compte, aucune publicité, aucune télémétrie et aucune permission Internet. Les photos sont uniquement lues sur le téléphone, jamais copiées ni envoyées : l'index (date, dimensions, dossier, empreinte d'image) et l'historique des parties restent dans une base locale, exclue de la sauvegarde Android. Permissions demandées : accès aux photos, complet ou limité aux photos choisies, et vibration.

## Installation

1. Télécharger `Flashdate.apk` depuis la [dernière release](https://github.com/zoltex999/flashdate/releases/latest) sur le téléphone (Android 10 ou plus récent).
2. Ouvrir le fichier et autoriser l'installation quand Android le demande.
3. Choisir la langue, puis autoriser l'accès aux photos.

Une nouvelle version s'installe par-dessus la précédente sans perte de données. L'app ne se met jamais à jour automatiquement.

## Compilation

Prérequis : JDK 17 ou plus récent et SDK Android 37.2.

```powershell
.\gradlew.bat assembleRelease
```

Le build release lit `keystore.properties` à la racine (voir `keystore.properties.example`) et échoue sans ce fichier. Pour qu'une mise à jour s'installe par-dessus, il faut conserver le même keystore et augmenter `versionCode`. Pour un build de test : `.\gradlew.bat assembleDebug`.

## Stack technique

Kotlin, Jetpack Compose, Navigation Compose, Room, Coil, AndroidX ExifInterface, Kotlin Coroutines.

## Licences

Code sous [licence PolyForm Noncommercial 1.0.0](LICENSE.md) : utilisation, modification et partage libres, sauf à des fins commerciales. Polices [Big Shoulders Display](app/src/main/res/raw/ofl_big_shoulders_display.txt) et [Inter Tight](app/src/main/res/raw/ofl_inter_tight.txt) sous SIL Open Font License 1.1.

Android est une marque de Google LLC.

Le robot Android est reproduit ou modifié à partir d'un travail créé et partagé par Google, et utilisé selon les termes de la licence [Creative Commons 3.0 Attribution](https://creativecommons.org/licenses/by/3.0/).
