# Flashdate

Flashdate tire une photo de ta galerie et tu dois deviner quand elle a été prise : jour, mois et année, avec trois roues. Tu as 3 essais maximum, et tu obtiens un score sur 100.

L'app est 100 % hors ligne. Elle ne déclare pas la permission INTERNET, ne copie aucune photo et n'envoie rien : l'index et l'historique restent dans une base Room sur le téléphone, et la sauvegarde Android est désactivée.

## Installation sur un téléphone Android

### Avec un câble USB

1. Active les options de développement : Paramètres > À propos du téléphone > Informations sur le logiciel, puis tape 7 fois sur Numéro de version.
2. Dans Paramètres > Options de développement, active le Débogage USB.
3. Branche le téléphone au PC et accepte l'empreinte RSA qui s'affiche sur l'écran.
4. Depuis le dossier du projet, dans PowerShell :

```powershell
adb install -r Flashdate.apk
```

### Sans câble

1. Copie `Flashdate.apk` sur le téléphone (Drive, clé USB, Quick Share…).
2. Ouvre-le dans l'app Mes fichiers.
3. Autorise « Installer des applis inconnues » pour Mes fichiers quand Android le demande, puis installe.

### Recompiler l'APK

Il faut le JDK 17 ou plus récent et le SDK Android (plateforme 37.2). Si `JAVA_HOME` pointe vers un JDK cassé, donne-lui une valeur juste pour la session :

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.12.8-hotspot"
```

```powershell
.\gradlew.bat assembleRelease
```

L'APK est produit dans `app\build\outputs\apk\release\app-release.apk`. Le build release lit `keystore.properties` à la racine (voir `keystore.properties.example`) et échoue sans lui. Il ne se signe jamais avec la clé debug.

Pour qu'une mise à jour s'installe par-dessus l'ancienne version sans perte de données, garde toujours le même keystore et augmente `versionCode` dans `app/build.gradle.kts`. L'app ne se met jamais à jour toute seule : on installe la nouvelle version à la main.

Pour un build de test : `.\gradlew.bat assembleDebug`. Un APK debug ne s'installe pas par-dessus un APK release, ni l'inverse.

## Permissions

| Permission | Pourquoi |
|---|---|
| `READ_MEDIA_IMAGES` | Lire les photos de la galerie (Android 13 et plus) |
| `READ_MEDIA_VISUAL_USER_SELECTED` | Accès limité aux photos que tu choisis (Android 14 et plus) |
| `READ_EXTERNAL_STORAGE` | Lire les photos sur Android 12 et moins |
| `VIBRATE` | Retour haptique des roues et du score |

Si tu refuses l'accès, l'écran « PAS D'ACCÈS AUX PHOTOS » ouvre les réglages de l'app. En accès limité, tu peux continuer avec les photos choisies ou en autoriser d'autres.

## Quelles photos sont tirées

- Seulement les photos locales de MediaStore qui ont une date EXIF `DateTimeOriginal` et une marque ou un modèle d'appareil (HEIC compris).
- Exclues d'office : PNG, GIF, WebP, et les dossiers Screenshots, Screen recordings, Download, WhatsApp, Telegram, Snapchat, Instagram, Messenger. Les dates avant 1990 ou dans le futur sont ignorées.
- Les photos prises à moins de 10 minutes d'écart forment un moment : seule la plus grande résolution est gardée. Les quasi-doublons d'une même journée (dHash 64 bits, distance de Hamming ≤ 8) sont filtrés.
- Le tirage favorise les vieilles photos : poids = min(âge en jours / 90, 40)^0,6. Il évite les répétitions : ×0,25 si le mois et l'année sont ceux d'une des 10 dernières parties, ×0,5 si l'année est celle de la partie précédente, ×0,3 si la photo a été jouée dans les 20 dernières parties. Jamais la même photo deux fois de suite.
- Il faut au moins 15 photos éligibles pour jouer.

## Réglages

- **Albums** : active ou coupe chaque dossier qui contient des photos éligibles.
- **Âge minimum** : 1 mois, 3 mois (par défaut), 6 mois, 1 an ou 2 ans.
- **Vibrations** : coupe le retour haptique.
- **Indices** : coupe les indices entre les essais.
- **Langue** : English, Deutsch ou Français.
- **Tout effacer** : supprime l'historique et les stats, et remet les réglages par défaut (la langue est gardée).

## Langue

Au premier lancement, l'app demande la langue : English (par défaut), Deutsch ou Français. Elle se change ensuite dans les réglages.

## Le score

Après chaque essai, un seul indice s'affiche pour la date entière : TROP TÔT si ta date est avant la vraie, TROP TARD si elle est après. À la révélation, la ligne sous le score rappelle l'indice de chaque essai.

Le score additionne une part de proximité et deux bonus :

```
T = âge_jours × 0,3, borné entre 60 et 1 460
proximité = 70 × e^(−écart_jours / T)
bonne année = +20
bon mois = +10 (même mois, quelle que soit l'année)
score = round(proximité + bonus), plafonné à 99
```

Seule la date exacte vaut 100. Plus la photo est vieille, plus la tolérance est grande. Le bon mois compte même si l'année est fausse : reconnaître un Noël ou un été rapporte déjà des points.

| Photo | Ta date | Score |
|---|---|---|
| 3 mois | 7 jours d'écart, même mois | 92 |
| 1 an | 30 jours d'écart, même mois | 83 |
| 1 an | 30 jours d'écart, mois voisin | 73 |
| 8 ans | 30 jours d'écart, même mois | 98 |
| 8 ans | un an d'écart, même mois | 56 |
| 8 ans | un an d'écart, autre mois | 46 |
| 1 an | 400 jours d'écart, autre mois | 2 |

Après un essai, tu peux garder le score ou retenter. Pénalité selon l'essai gardé : ×1 au premier, ×0,85 au deuxième, ×0,7 au troisième. Le troisième essai est final, et une date exacte termine la partie tout de suite avec 100.
