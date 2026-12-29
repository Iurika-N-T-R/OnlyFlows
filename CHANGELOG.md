# Changelog — OnlyFlows

Tous les changements notables du projet sont documentés ici.
Format inspiré de [Keep a Changelog](https://keepachangelog.com/fr/1.0.0/).

---

## [0.89.1] — 2026-12-29 · Cocher sans ouvrir l'app

### Corrigé

- **Cocher une tâche depuis un widget n'ouvre plus l'app.** Quand OnlyFlows était déjà ouvert en arrière-plan, il passait au premier plan ; on reste maintenant sur l'écran d'accueil.
- **Ajout rapide et réglages des widgets** : même correction, on revient à l'écran d'accueil en les fermant.

---

## [0.89.0] — 2026-12-18 · 16 nouveaux widgets

### Ajouté

- **16 widgets de style iOS**, chacun dans le sélecteur avec son aperçu : Today (simple, détails, agenda), listes (compacte, détails, aperçu des listes), Inbox, Upcoming, Semaine, Priorités, Prochaine tâche, Projet, Objectifs, Minuteur, Compte à rebours, Ajout rapide.
- **Réglages dans chaque widget (⚙)** : période (cette semaine, 7 jours, mois, 3 mois, tout ; Today ou Today & Tomorrow), source (toutes les tâches ou un projet), priorités, détails des tâches, événements du calendrier, thème, et **taille du texte** (Normal à Énorme).
- **Dates en compte à rebours** : afficher « dans 3j » / « 2j de retard » au lieu de « 19 Dec ».
- **Widgets interactifs** : cocher une tâche, choisir un jour de la semaine, lancer/arrêter le minuteur, ajout rapide dans une liste, ouvrir une tâche, un événement ou un projet.
- **Événements du calendrier** dans Today, les listes, Upcoming et Semaine.

### Modifié

- Les anciens widgets s'appellent « Classic list » et « Classic countdown » et ont maintenant un aperçu.

---

## [0.88.2] — 2026-12-09 · Presse-papiers intelligent fiable

### Ajouté

- **Bouton Coller dans l'ajout rapide.** À côté du bouton d'agrandissement : lit le presse-papiers à la demande (JSON, CSV ou lignes), même si « Smart clipboard » est désactivé.
- **Aperçu avant import.** Fenêtre avec projets, listes et tâches (priorité, échéance, tags, sous-tâches), bouton « Edit » pour corriger le texte avant d'importer.
- **Bouton flottant d'import.** Quand un import est détecté, un bouton presse-papiers reste au-dessus du « + » jusqu'à l'import ou jusqu'à la copie d'autre chose.

### Corrigé

- **Détection automatique** (Android 10/11) : nouvelle tentative juste après le retour dans l'app, vérification pendant que l'app reste ouverte, et un import n'est plus marqué « déjà proposé » avant d'avoir été vu.
- **Tâche JSON seule** (`{"title": …}` sans liste `tasks`) : désormais détectée.

---

## [0.88.1] — 2026-12-08 · Tags, tablette et corrections

### Ajouté

- **Modifier un tag depuis une tâche.** Dans le sélecteur de tags d'une tâche, un crayon à côté de chaque tag permet de changer son nom, sa couleur et son dossier, sans passer par Settings → Tags.
- **Dossiers de tags vides.** Bouton « New folder » dans Tags : le dossier existe avant d'y glisser un tag. Il est gardé sur l'appareil ; il est synchronisé dès qu'il contient un tag.

### Corrigé

- **Tablette** : Retour ferme d'abord la tâche ouverte dans le panneau de droite au lieu de proposer de quitter l'app.
- **Clavier physique** : Ctrl+A, Ctrl+F… dans un champ texte font de nouveau « tout sélectionner », « rechercher »… au lieu d'ouvrir un autre écran.
- **Notes d'une tâche** : les listes (`- `, `1. `, `- [ ] `) se poursuivent aussi dans le champ Notes de la fiche, pas seulement dans l'éditeur de note.
- **Synchro LAN** : la recherche d'appareils ferme ses connexions (elles s'accumulaient).
- **Comptes à rebours** : le curseur ne saute plus pendant la saisie de la date.
- **Objectifs** : les entrées ne sont plus barrées.
- **Statistics** : les jours sans tâche terminée sont visibles et l'axe est daté.
- **Palettes** : les 9 couleurs tiennent toujours sur une ligne.
- « URL RSS » devient « RSS URL ».

---

## [0.88.0] — 2026-12-08 · Presse-papiers intelligent, navigation et sécurité des données

### Ajouté

- **Presse-papiers intelligent.** Quand on revient dans l'app avec un JSON d'import OnlyFlows copié (réponse d'un assistant IA, fichier…), l'app propose de l'importer directement, avec le résumé de ce qu'il contient. Le JSON doit être valide et avoir la forme d'un import ; tout le reste est ignoré. Un même JSON n'est proposé qu'une fois. Le presse-papiers n'est lu que quand l'app a le focus, seulement s'il a changé, jamais s'il est marqué sensible (mots de passe). Désactivable dans Settings → Smart clipboard.
- **« When » : Tomorrow et Pick a date…** pour planifier une tâche un jour précis.
- **Duplicate** dans le menu ⋮ d'une tâche, **Archive** et **Delete** dans le menu ⋯ d'un projet.
- **« Undo »** après la suppression ou la duplication d'une tâche, sur l'écran suivant.
- **Mode sélection** : « Select all » et une croix pour quitter.
- **Objectifs** : un champ « Amount » à chaque entrée, qui fait avancer le compteur.
- **Impact « Medium ».**

### Modifié

- **Retour après un projet ouvert depuis le menu** : il ramène à Today au lieu de repasser par chaque projet ouvert avant.
- **Anytime / Someday** : une tâche de projet sans date va dans Anytime ; Someday ne contient plus que ce qu'on y met soi-même (avant, toute tâche de projet sans priorité tombait dans Someday).
- **Projet terminé** : quand toutes ses tâches sont cochées, l'app demande « Mark as done? » au lieu de le fermer d'office ; décocher une tâche lui rend son statut précédent.
- **Toucher une tâche ouvre toujours sa fiche** ; un chevron à part déplie les sous-tâches.
- **Un projet archivé** disparaît aussi de Today, Anytime, Upcoming et des widgets.
- **Upcoming** montre aussi les tâches de Today et celles planifiées avec « When ».
- **Un projet créé s'ouvre directement.**
- **Confirmation** avant de supprimer un tag utilisé, « Remove all », supprimer une section, archiver ou supprimer un projet, supprimer définitivement depuis la Corbeille.
- **Feuilles et formulaires** : toutes s'ouvrent en entier et défilent, le bouton reste au-dessus du clavier, la touche ✓ valide, le titre reçoit le focus ; les sous-tâches s'enchaînent avec Entrée.
- **Thème** : les feuilles Tags, Move et Date suivent le thème clair ; contours, chevrons et interrupteurs éteints plus lisibles ; pastilles de couleur nettes, sans halo.
- **Notes** : une liste continue après Entrée, « - [ ] » s'affiche comme une case.
- **Textes** : interface en anglais partout, dates localisées, « Area » pour les dossiers de projets, « Tomorrow » ou le jour au lieu de « 1d ».
- **Corbeille** : projet d'origine affiché, vrai bouton « Restore ».

### Corrigé

- **Une connexion LAN coupée faisait planter l'app** (« Broken pipe »).
- **L'ajout de plusieurs lignes depuis une liste** envoyait les tâches dans Inbox.
- **Un tag créé depuis une tâche** n'était pas appliqué.
- **Le glisser-déposer des tags** (ordre et dossier) n'était pas enregistré.
- **Supprimer un tag** le laissait accroché aux tâches.
- **Les entrées d'un objectif** ne faisaient pas avancer son compteur.
- **Le journal d'activité** affichait des identifiants internes et des statuts bruts.
- **Dates & Countdowns** : une date tapée à la main était refusée sans message ; les « / » s'ajoutent maintenant tout seuls.
- **Statistics** comptait une tâche cochée puis décochée.
- **La barre de notification** (retards, Undo) était cachée sous le contenu.

---

## [0.87.0] — 2026-11-18 · Synchronisation LAN chiffrée, données protégées

### Sécurité

- **La synchronisation LAN est chiffrée et réservée aux appareils appairés.** Jusqu'ici, n'importe quel appareil du même Wi-Fi pouvait lire toutes les données (`/delta`, `/attachment`) ou en écrire (`/apply`) sans code. À l'appairage, les deux appareils reçoivent désormais une clé AES-256 qui leur est propre. Chaque requête et chaque réponse est scellée avec elle (AES-GCM, chiffré et authentifié) sur un seul point d'entrée `/sync`, et une requête qui ne s'ouvre pas avec la clé d'un appareil appairé est refusée. Désappairer un appareil supprime sa clé : il est coupé immédiatement.
- **Les appareils déjà appairés doivent être appairés à nouveau** : ils n'ont pas de clé. Les deux appareils doivent être en 0.87.0.
- **L'interrupteur « LAN sync active » est respecté.** Le serveur, la découverte réseau et la synchronisation ne tournent que s'il est activé, et s'arrêtent dès qu'on le coupe. Générer un code ou appairer l'active.
- **Le code d'appairage est invalidé après 5 essais faux**, et dès qu'il a servi.
- **Le serveur limite** la taille des requêtes, le nombre de connexions simultanées et leur durée.
- **Une requête venue d'une adresse inconnue ne prend plus la place du premier appareil appairé.**

### Corrigé

- **Une mise à jour ne peut plus effacer la base.** Le repli destructif de Room (`fallbackToDestructiveMigration`) est retiré : une migration manquante échoue au lieu de tout supprimer. Avant chaque changement de schéma, la base est copiée dans `files/db-backup-v<ancienne version>/`.
- **L'envoi d'une modification vérifie la réponse de l'autre appareil** au lieu de la supposer réussie.
- README : version de la base, transfert des pièces jointes et rafraîchissement du widget mis à jour.

---

## [0.86.0] — 2026-11-02 · Listes en collections, terminées à la demande

### Modifié

- **Une liste est une collection.** Plus d'onglets Lists / Tasks / Archived / Comments : une seule page. Les sous-listes viennent en premier (« Lists » pour une liste de tâches, « Groups » pour une liste de notes), en grille décalée sur deux colonnes. Chaque carte montre son contenu : progression, premiers éléments ouverts à cocher directement, puis « +N » ; pour un groupe de notes, les titres des premières notes. Les éléments de la liste elle-même suivent sous `ITEMS · N` (ou `NOTES · N`). Une liste sans sous-liste s'ouvre directement sur ses éléments, avec un lien « + New list ». Archived et Comments passent dans le menu ⋯ et s'ouvrent en feuille. Les projets gardent leurs onglets.
- **Chip « Completed N »** à côté de Priority sur Today, Anytime, Someday et Inbox : les tâches terminées sont masquées, ou affichées en bas sous `COMPLETED · N`. Le choix est mémorisé par écran. Remplace le repli avec chevron. Priority et Completed passent avant les étiquettes pour rester visibles.
- **Citation du jour** : plus de boîte grise, une barre d'accent et le texte, l'auteur en dessous.
- **Saisie vocale retirée** de la feuille d'ajout, ainsi que la permission micro.

### Corrigé

- **Entrée (✓ du clavier) fermait la feuille d'ajout** au lieu d'enregistrer et de passer à l'élément suivant, sur tous les écrans.
- **Une tâche en retard cochée depuis Today disparaissait** au lieu d'aller dans les terminées.
- **Le badge de Today ignorait les tâches en retard** (« 1/1 » alors qu'il en restait quatre).
- **Anytime et Someday restaient blancs** quand toutes les tâches étaient terminées et masquées : le message vide s'affiche.

---

## [0.85.0] — 2026-11-02 · Smart add intégré, voix hors ligne

### Modifié

- **Smart add est intégré au champ d'ajout**, comme dans Todoist. Plus de feuille séparée ni de bouton ✨ : la phrase est lue pendant la frappe. Les mots compris (date, heure, « every Monday », `!!`) sont surlignés dans le titre, la chip de date et le drapeau de priorité se mettent à jour, et ces mots sont retirés du titre à l'enregistrement. Une date choisie à la main l'emporte ; le ✕ de la chip de date garde les mots dans le titre quand la lecture se trompe.
- **Phrases plus larges dans le même champ** : plusieurs lignes, « Ajoute lait, oeufs à ma liste de courses », « Create a project for my website », « Note: … », « Rappelle-moi de … ». La feuille montre alors une ligne par élément créé à la place des chips, et pose la question en chips si la phrase est ambiguë. « Keep as plain text » enregistre la phrase telle quelle, comme une seule tâche.
- **Saisie vocale 100 % sur l'appareil** : reconnaissance vocale hors ligne d'Android (Android 13+), sans fenêtre Google ni réseau. Le micro est masqué si le téléphone n'a pas de modèle vocal hors ligne. Le texte dicté va dans le titre et passe par la même lecture.
- **Feuille d'ajout** : la date rejoint la ligne des chips, à côté du projet ; le bouton Save devient un bouton rond ➤ ; Entrée enregistre et garde la feuille ouverte pour la tâche suivante (remplace l'icône « enregistrer et ajouter »). Plus aucune icône coupée en bout de ligne.

### Corrigé

- **Les tâches d'un projet supprimé apparaissaient encore dans le widget** (et dans Today, Anytime, Someday). Supprimer un projet n'effaçait que le projet : ses tâches restaient actives. Elles partent maintenant à la corbeille avec lui, y compris quand la suppression arrive d'un autre appareil par le LAN, et les tâches déjà orphelines sont nettoyées au démarrage.
- **Le widget ne se rafraîchissait pas** après la suppression d'un projet ou d'une section.
- **Le bouton ✕ de la feuille d'ajout était décalé** sous la première ligne du titre et laissait un vide en dessous.

### Technique

- `SmartAddSheet` supprimée ; `NaturalLanguage.highlight` donne les plages reconnues ; `ui/overlays/Dictation` (`createOnDeviceSpeechRecognizer`) ; permission `RECORD_AUDIO`.
- `SyncDao.softDeleteOfDeletedProjects` (s'appuie sur les tombstones `projects`).

---

## [0.84.0] — 2026-10-29 · Import, langage naturel et voix

### Ajouté

- **Import de fichiers** (Settings → « Import tasks, projects & lists », ou « Import file » dans Smart add). JSON, CSV / TSV, texte et Markdown. Reconnaît les tâches, projets, checklists (listes) et listes de notes, par leur type explicite ou leur forme. Rien n'est dupliqué : un projet, une section, une tâche ou une note dont le titre existe déjà est complété (date, priorité, description, éléments de checklist, étiquettes) au lieu d'être recréé. Un résumé indique ce qui a été créé, mis à jour ou ignoré. Les noms de champs et les valeurs sont acceptés en anglais ou en français, avec ou sans accents ; les CSV d'Excel en français (point-virgule, Windows-1252) sont lus correctement.
- **Smart add en langage naturel** (bouton ✨ de la feuille d'ajout). Une ligne par élément, en anglais ou en français : « Call John tomorrow at 9 AM », « Buy groceries every Monday », « Create a project for my website », « Ajoute lait, oeufs et pain à ma liste de courses », « Rappelle-moi de payer le loyer vendredi prochain ». Dates, heures, récurrence, rappels, #étiquettes et !priorité sont compris. Un aperçu montre ce qui sera créé ; une question n'apparaît que si la phrase est ambiguë (rappel sans heure, plusieurs listes au même nom).
- **Guide d'import pour débutants** (Settings → « Import guide & AI prompt »). Un texte prêt à copier dans ChatGPT, Claude ou Gemini pour qu'il transforme des notes en vrac en JSON importable, et un bouton « Coller et importer » qui importe sa réponse directement depuis le presse-papiers (les blocs ```json sont reconnus), sans fichier à enregistrer. Rappel des formats texte et CSV avec exemples.
- **Saisie vocale** (bouton 🎤 de la feuille d'ajout et de Smart add) : la reconnaissance vocale d'Android remplit le champ, modifiable avant d'ajouter, puis passe par le même moteur.

### Corrigé

- **Replier un dossier de la sidebar faisait sauter et chevaucher les éléments en dessous.** L'animation de position de la liste réordonnable se battait avec celle du repli. Elle ne joue plus que pendant un glisser-déposer, et les projets du dossier se replient en un seul bloc.
- **Les boutons + et ⋯ des sections n'étaient pas alignés à droite** : leur position dépendait de la longueur du titre.

### Modifié

- **Compteur des sections** : vert quand tout est fait, rouge quand une tâche non faite est en retard, gris sinon.

### Technique

- `domain/smartadd` (`NaturalLanguage`, brouillons), `data/smartadd` (`FileImporter`, `ContentWriter`), `ui/overlays/SmartAddSheet`.
- Reorderable 2.1.0 -> 2.4.3 (pour `animateItemModifier`).
- Premier test unitaire : `NaturalLanguageTest` (`./gradlew testDebugUnitTest`).

---

## [0.83.0] — 2026-10-10 · Palette synchronisée

### Ajouté

- **Les couleurs sauvegardées se synchronisent entre appareils.** Elles vivaient dans DataStore : une palette construite sur le téléphone n'existait pas sur la tablette. Elles deviennent une entité Room (`saved_colors`) et voyagent dans le delta LAN comme le reste. Le hex sert d'identifiant, donc la même couleur sauvegardée sur deux appareils est la même ligne et les deux palettes convergent au lieu d'accumuler des doublons. Les couleurs déjà enregistrées en 0.81.0 sont reprises automatiquement au premier lancement.
- **« Edit » dans le menu d'appui long d'une liste** de la sidebar, qui ouvre directement la feuille d'édition. Il fallait jusque-là ouvrir la liste puis passer par son menu ⋯.

### Corrigé

- **Le projet actif n'était jamais mis en surbrillance dans la sidebar.** La comparaison portait sur `destination.route`, qui vaut le motif `project/{projectId}` et jamais le chemin rempli : la condition était donc toujours fausse. Elle compare maintenant l'argument `projectId`.

### Technique

- Base de données v40 -> **v41** (`migration40to41`) : table `saved_colors`.
- `SavedColorRepository`, `SavedColorDao`, entrées `savedColors` dans `buildDelta` / `applyDelta` / `applyDelete`.
- `AppPreferences.savedColors` ne sert plus qu'à la reprise unique ; ses écritures sont supprimées.
- La route `ProjectDetail` prend un argument optionnel `edit`.

---

## [0.82.0] — 2026-10-10 · Icônes de listes

### Ajouté

- **Une liste ou une note porte désormais une icône ou un emoji.** Le champ était un simple texte étiqueté « Icon (emoji) » : il fallait passer par le clavier emoji du système et espérer. Un sélecteur à deux onglets le remplace — **Icons** (80 icônes en 8 catégories, avec recherche) et **Emoji** (80 emoji dans les mêmes catégories). Les icônes prennent la couleur de la liste et s'affichent à l'identique sur tous les appareils, ce que les emoji ne font pas puisqu'ils viennent de la police système.
- Aucune migration : une icône est stockée dans la colonne `iconEmoji` existante sous la forme `mi:<nom>`, donc elle se synchronise en LAN comme n'importe quel autre champ, et les emoji déjà posés continuent de s'afficher.
- Coût en taille : **+48 Ko**. `material-icons-extended` était déjà une dépendance du projet et R8 ne conserve que les icônes réellement référencées, donc rien de nouveau n'est embarqué.

### Modifié

- **`EmptyState` accepte une icône à la place d'un emoji.** L'état « journée terminée » de Today et l'état vide de Repeating utilisent maintenant une icône teintée par le thème.

---

## [0.81.1] — 2026-10-10 · Correctifs

### Corrigé

- **Le sélecteur de tags affichait « No tags yet » depuis Today.** `TodayViewModel` ne publiait que `derivedTags` — les tags portés par les tâches actuellement à l'écran, ce qui est juste pour la barre de filtres mais faux pour la feuille d'ajout, qui recevait la même liste. Une journée vide donnait donc zéro tag. L'état porte désormais `allTags` en plus, et c'est lui qui alimente la feuille. Rien à voir avec les dossiers de tags, le bug était antérieur et se déclenchait dès que Today était vide.
- **L'animation de la checkbox n'avait toujours pas le temps de jouer.** L'état optimiste ne suffisait pas : la ligne qui la contient quittait la liste immédiatement. `CompletionHold` retient désormais la ligne cochée 750 ms à sa position exacte (Today, Anytime, Someday). Le hold est déclenché par le callback de la checkbox et non déduit d'une ligne qui disparaît, pour qu'une suppression ou un déplacement ne laisse pas de ligne cochée fantôme.
- **Deux états de fin se superposaient sur Today** (« Nothing for today » et « All done for today »). Fusionnés en un seul, qui distingue une journée terminée d'une journée vide.
- **Emoji retirés des en-têtes « Completed » et « Won't do »**, ajoutés par erreur en 0.81.0.
- Le sélecteur de tags prend l'`imePadding`, le clavier ne recouvre plus la liste.

---

## [0.81.0] — 2026-10-10 · Couleurs, créneaux horaires, liste Repeating

### Ajouté

- **Une seule palette de couleurs pour les listes et les tags.** Trois strips codées en dur cohabitaient (12 couleurs pour les tags, 8 pour la création de liste, 8 pour l'édition de projet) : « le bleu » désignait trois bleus différents selon l'écran, et un projet ne pouvait pas recevoir la couleur d'un tag. `ColorPickerPanel` apporte 30 couleurs (10 teintes × 3 nuances — les nuances comptent plus que des teintes supplémentaires : douze couleurs saturées crient toutes aussi fort), un mixeur Teinte/Saturation/Luminosité sur rails dégradés, un champ hex, et une rangée « My colours » de 24 couleurs sauvegardées. Les couleurs sauvegardées sont locales à l'appareil (DataStore), pas synchronisées.
- **Liste « Repeating ».** Toutes les tâches récurrentes au même endroit, groupées par projet. Une règle de récurrence est un engagement pris une fois puis perdu de vue : elle ne refaisait surface que sous la forme de l'occurrence du moment, éparpillée entre Today et Upcoming. Accessible depuis la sidebar, masquable dans Réglages → Général.
- **Today se découpe par créneau horaire.** Les tâches sans heure ouvrent la liste sans en-tête, puis viennent This Morning (< 12 h), This Afternoon (12–18 h) et This Evening (≥ 18 h), chaque section nommée disparaît lorsqu'elle est vide. Un choix explicite « This Evening » l'emporte sur l'horloge : l'utilisateur a déjà dit quand il comptait s'y mettre.
- **Compteur sur les sections de checklist** d'une tâche, comme sur les sections de projet.

### Modifié

- **L'icône de récurrence passe devant le titre**, en couleur d'accent et en 15dp. C'était un glyphe gris de 13dp perdu parmi huit indicateurs en fin de ligne — « ça revient » était la seule chose sur la tâche qu'on ne pouvait pas voir d'un coup d'œil.
- **Feuille d'ajout réagencée.** Checkbox vide + titre + croix de fermeture sur la première ligne, notes alignées dessous, sous-tâches en cercles ouverts avec séparateurs (la même marque que la vraie checklist), et un pied séparé où les actions défilent à gauche pendant que le bouton **Save** reste épinglé à droite. Tous les boutons existants sont conservés.
- **Today : l'état de fin revient.** Il était supprimé dès qu'une tâche était cochée, ce qui laissait une unique ligne « Completed (n) » repliée flottant au milieu de l'écran. Dès qu'il n'y a plus rien en attente, l'état s'affiche et Completed / Won't do s'ouvrent d'eux-mêmes sous un en-tête simple.
- **Onglet Archived d'un projet : Restore prend la place de la checkbox.** Cocher une tâche archivée n'a aucun sens, et le bouton « Restore » détaché doublait la hauteur de chaque item. Même traitement pour la section « Won't do » de Today, dont la checkbox ne faisait rien.

### Corrigé

- **L'animation de la checkbox ne pouvait jamais jouer.** Elle était pilotée par `isCompleted`, et cocher une tâche retire sa ligne de la liste sur la frame même où le nouvel état arrive : le problème n'était pas l'absence d'animation mais l'absence de temps pour l'animer. La checkbox part désormais du tap et non de l'aller-retour base de données, avec un effet de squash-and-stretch sur 600 ms.

### Technique

- `Motion` (nouveau) : durées et easing partagés, tous branchés sur `rememberReducedMotion`.
- FAB : enfoncement à l'appui, icône qui pivote, apparition en scale+fade au lieu d'un retrait brutal du layout.
- Anneau de progression d'un projet : balaye vers son nouvel angle au lieu de sauter.
- `TaskItem` reçoit un `leadingAction` qui remplace la checkbox.
- `TaskDao.observeRecurringWithItems()` + `TaskRepository.observeRecurring()`.
- Pas de migration de base : aucun changement de schéma dans cette version.

---

## [0.80.0] — 2026-10-10 · Dossiers de tags, pièces jointes réelles, années visibles

### Ajouté

- **Dossiers de tags et ordre manuel.** `tags` gagne `groupName` (dossier, texte libre) et `sortOrder`. L'écran *Manage Tags* affiche les tags groupés par dossier, avec poignée de glissement : déposer un tag sous un autre en-tête le change de dossier et réécrit l'ordre. Chaque en-tête se renomme, et le vider dissout le dossier. Le sélecteur de tags reçoit une recherche (nom **et** dossier) et des dossiers repliables, ce qui le rend utilisable au-delà de quelques dizaines de tags.
- **Complétion `#tag` à la création.** Taper `#yo` dans le titre propose les tags correspondants en puces sous le champ, avec le nom du dossier en rappel ; si rien ne correspond, une puce *Create "yo"* crée le tag et l'attache. Le jeton `#…` est retiré du titre à la sélection. Seul un `#` en début de mot déclenche la complétion, pour ne pas réagir à `C#` ni aux URLs.
- **Badge de compteur sur les sections.** Chaque en-tête de section de projet porte une pastille `fait/total`, pleine et cochée quand tout est terminé. Les sections de checklist d'une tâche affichent le même compteur.
- **Séparateur d'année dans Upcoming.** La fenêtre couvre 14 jours en arrière et 365 en avant : sans repère, la liste était une suite indifférenciée de « 12 Jan ». Un titre d'année est émis à chaque changement, et l'en-tête de semaine ou de mois est réémis juste après.

### Corrigé

- **Un projet terminé n'accumule plus de retard.** `projects` gagne `completedAt`, posé par `updateStatus` au passage à DONE et effacé à la sortie. Le badge d'échéance affiche alors « Done 12 mai 2026 | 3 d late » en vert au lieu de compter indéfiniment les jours de retard contre une date dépassée depuis longtemps. La migration remplit `completedAt` avec `updatedAt` pour les projets déjà DONE.
- **Les pièces jointes étaient des liens, pas des fichiers.** La ligne ne stockait que l'URI du sélecteur : déplacer, renommer ou supprimer le fichier source cassait la pièce jointe, et rien ne pouvait être transmis à un autre appareil. Tout fichier choisi est désormais copié dans `filesDir/attachments/<id>/` (`AttachmentStore`) et servi aux autres applications via un `FileProvider`. Une copie qui échoue n'insère plus de ligne et affiche l'erreur. Les anciennes lignes continuent de s'ouvrir par leur URI d'origine.
- **Les pièces jointes se synchronisent.** Elles étaient absentes de `buildDelta` et d'`applyDelta` : seules les métadonnées partaient, et personne ne les lisait. Le serveur LAN expose `GET /attachment?id=`, qui diffuse les octets bruts ; à la réception, la ligne n'est écrite qu'une fois le fichier sur le disque, donc un transfert raté se rejoue au cycle suivant plutôt que de laisser une pièce jointe morte. La suppression propage aussi le fichier.
- **Les pièces jointes entrent dans la sauvegarde.** Le backup copiait le `.db` brut : restauré, chaque tâche portant un trombone s'ouvrait sur un fichier absent. L'archive est désormais un **ZIP** contenant la base *et* `filesDir/attachments`. La restauration reconnaît le format au nombre magique du fichier, donc les anciennes sauvegardes `.db` se restaurent toujours (sans pièces jointes, forcément). L'archive est décompressée dans un dossier temporaire et validée avant d'écraser quoi que ce soit, et les noms d'entrée sont bornés à la racine (zip slip).
- **Widget : année manquante et événements d'agenda absents.** Les dates étaient formatées en « d MMM », sans moyen de distinguer une échéance de l'an prochain ; l'année est maintenant ajoutée dès que la date n'est pas dans l'année en cours. Les lignes d'événement n'affichaient que l'heure ou « All day » : elles portent désormais leur date. Surtout, l'horizon des événements était de 30 jours alors que les tâches allaient bien au-delà, ce qui masquait silencieusement les anniversaires — il passe à 365 jours, comme l'écran Upcoming.
- **Événements « journée entière » perdus aux bornes de la plage.** `CalendarContract` stocke leur début à minuit UTC, ce qui peut tomber hors d'une fenêtre construite sur des minuits locaux. La requête prend un jour de marge de chaque côté et filtre après calcul de la date réelle.

### Technique

- Base de données v39 → **v40** (`migration39to40`) : `projects.completedAt`, `tags.groupName`, `tags.sortOrder`.
- `AttachmentStore` (nouveau) : copie, écriture d'octets reçus, suppression et URI `FileProvider` pour les pièces jointes.
- `AttachmentRepository` prend un `Context` et renvoie un `Boolean` depuis `add()`.
- `applyDelta` prend l'IP de l'émetteur, nécessaire pour aller chercher les fichiers joints.
- Format de sauvegarde : `onlyflows_backup_<ts>.db` → `onlyflows_backup_<ts>.zip` (`application/zip`).
- Suppression du bouchon mort `LanSyncWriter.copyAttachmentFile`.

---

## [0.79.0] — 2026-09-20 · Tags sélectionnés visibles à la création

### Ajouté

- **Les tags choisis s'affichent en puces à côté de la puce de projet**, sur la première ligne de la feuille de création. Ils n'étaient visibles nulle part avant l'enregistrement : il fallait ouvrir le détail de la tâche pour savoir ce qui avait été sélectionné. Chaque puce porte la couleur du tag et rouvre le sélecteur au toucher.

---

## [0.78.1] — 2026-09-20 · Les tags créés depuis l'Inbox restaient invisibles

### Corrigé

- **Un tag créé depuis l'Inbox ou l'ajout rapide global n'apparaissait jamais.** Il était pourtant bien écrit en base : `InboxScreen` et `MainActivity` ne passaient tout simplement pas le paramètre `tags` à l'AddTaskSheet, qui retombait sur `emptyList()`. La liste affichée était vide par construction, d'où l'impression que la création échouait. Les deux écrans fournissent désormais la liste, observée en direct.

---

## [0.78.0] — 2026-09-20 · Tags fonctionnels à la création

### Corrigé

- **Créer un tag depuis la feuille de création ne créait rien.** `TagsPickerModal` y était appelé avec `selectedTagIds = emptyList()`, `onToggleTag = {}` et **sans** `onCreateTag`, qui retombait donc sur sa valeur par défaut vide. Sélection, création et suppression étaient trois coquilles vides, et aucun tag n'était attaché à la tâche : `tagIds` ne figurait même pas dans le callback `onAdd`. Les quatre points de création transmettent désormais les tags jusqu'au repository.

### Modifié

- **Icône de rappel dans la barre d'outils**, colorée quand un rappel est en attente — comme l'icône de checklist. Elle remplace la puce de rappel.
- **La puce de date redescend dans la barre d'outils.** La ligne défile horizontalement : une puce et sept icônes dépassent 360dp, et c'est ce débordement qui rognait le dernier bouton.

---

## [0.77.2] — 2026-09-20 · Puces regroupées sur une ligne

### Corrigé

- **La feuille de création occupait trois lignes.** Séparer les puces des boutons d'action avait laissé la puce de projet sur sa propre ligne, la date sur une deuxième et les actions sur une troisième. Projet, date et rappel partagent désormais une seule ligne défilante, les actions occupent la suivante.

---

## [0.77.1] — 2026-09-20 · Un rappel ne force plus la tâche à « Today »

### Corrigé

- **Ajouter un rappel basculait la tâche sur « Today ».** La feuille posait la date du jour quand aucune n'était définie — utile tant que les rappels étaient relatifs à l'échéance, absurde depuis que « Exact date » leur donne leur propre instant. La tâche conserve désormais la planification choisie, même vide.
- **La rangée d'actions débordait.** Puces et boutons partageaient une seule ligne : dès qu'une puce de rappel apparaissait, le dernier bouton était rogné hors écran. Les puces occupent maintenant leur propre ligne, défilante horizontalement, et les actions la suivante.

---

## [0.77.0] — 2026-09-20 · Rappel posé sur place, et feuille « When? » complète

### Modifié

- **« + Add Reminder » pose le rappel sans quitter la feuille de création.** Il ouvrait jusqu'ici le détail de la tâche, parce que l'armement d'alarme n'existait que dans `TaskDetailViewModel`. Cette séquence — écrire le rappel, armer l'alarme, enregistrer la géofence, marquer `hasReminders` — est extraite dans `ReminderCreator`, appelé par les quatre points de création. Le détour par la navigation et le paramètre de route `openReminder` sont supprimés.
- Une puce affiche le rappel en attente dans la feuille de création : rien n'indiquait auparavant qu'il avait été enregistré, puisqu'il n'est écrit qu'à la sauvegarde de la tâche.
- **Le sélecteur de date passe en première ligne** de la feuille « When? », et **« Anytime »** rejoint les raccourcis.
- **« Exact date »** devient le mode par défaut de la section Custom du sélecteur de rappel.
- **Les heures de la feuille « When? » sont relabellisées** « From » / « To » sous « All day deadline ». Elles bornent l'échéance et n'ont rien à voir avec `startDate`/`startTime`, qui existent séparément sur la tâche — les appeler « Start » et « End » prêtait à confusion.

### Note

Les trois notions de date coexistent déjà dans le modèle, aucune migration n'était nécessaire : échéance (`dueDate` + `dueTime`/`endTime`), début planifié (`startDate` + `startTime`), le tout exposé dans le détail de la tâche.

---

## [0.76.0] — 2026-09-20 · Sélecteur de rappel : heure libre et date absolue

### Ajouté

- **Heure des préréglages ajustable.** Tous les raccourcis étaient figés à 9h00 en dur. Une ligne « Preset time » en tête les pilote désormais tous.
- **Mode « Exact date ».** La section Custom ne proposait que du relatif à l'échéance (« X jours avant ») : impossible de demander un rappel à une date et une heure précises. Un troisième mode ouvre un calendrier natif et fixe l'instant absolu, sans récurrence.

### Modifié

- **« Same day » devient « On the due date »**, et les autres libellés disent explicitement « before due » : rien n'indiquait par rapport à quoi ces délais étaient comptés.
- « Demain matin » (seul libellé français de l'écran) devient « Tomorrow ».

---

## [0.75.3] — 2026-09-20 · « + Add Reminder » visible et explicite

### Corrigé

- **Le bouton retombait sous la ligne de flottaison.** Placé tout en bas de la feuille, il passait hors écran dès qu'une date faisait apparaître les lignes All Day / Start / End. Il est remonté avec les raccourcis de date.
- **Il disparaissait tant que la tâche n'avait pas de titre.** Le callback était annulé sur `title.isBlank()`, donc le bouton s'évaporait sans explication si l'on ouvrait le sélecteur de date avant d'avoir saisi un nom. Il reste désormais affiché, grisé, et indique « name the task first ».

---

## [0.75.2] — 2026-09-20 · Heures en dialogue, Someday remonté

### Modifié

- **« Someday » passe au-dessus de « Pick a date »**, avec les autres raccourcis, au lieu d'être isolé sous le calendrier.
- **Les heures de début et de fin s'ouvrent dans un dialogue natif**, comme le calendrier. Le cadran était rendu directement dans la feuille, à côté d'un libellé « Start » : à l'étroit, il écrasait tout le reste. La feuille n'affiche plus qu'une ligne « Start 09:00 ».

---

## [0.75.1] — 2026-09-20 · Sélecteur de date utilisable

### Corrigé

- **« + Add Reminder » était hors écran.** Le `DatePicker` de Material 3, incrusté dans la feuille, la rendait plus haute que l'écran, et la colonne ne défilait pas : le bouton existait mais restait inatteignable. La feuille défile désormais.
- **La grille des années se dessinait par-dessus celle des jours.** Encastré dans cette feuille, le `DatePicker` superposait ses deux panneaux au lieu de les alterner. Le calendrier est maintenant un **dialogue natif** (`DatePickerDialog`) ouvert depuis une ligne « Pick a date », ce qui raccourcit aussi nettement la feuille.
- **L'heure de début et de fin se saisissait au clavier.** `TimeInput` (champs « Heure » / « Minute ») est remplacé par `TimePicker`, le cadran horaire natif.

---

## [0.75.0] — 2026-09-20 · Calendrier Material 3 et « This Evening » réparé

### Corrigé

- **« This Evening » était identique à « Today ».** Le raccourci se contentait de `selectedDate = LocalDate.now()` : ni groupe `THIS_EVENING`, ni heure. Il pose désormais le groupe, la date du jour et l'heure du soir configurée. Comme `AlarmReconciler` arme une alerte pour toute tâche ayant une date **et** une heure, la notification automatique en découle sans créer de `Reminder` en double.

### Ajouté

- **Heure du soir configurable** (Réglages → Notifications → This Evening), 18h00 par défaut, stockée dans `NotificationPreferences`.
- **Le calendrier du sélecteur de date est celui de Material 3.** Le composant maison (grille de mois écrite à la main, ~110 lignes) est remplacé par `DatePicker`, thémé pour la feuille sombre : navigation par année, saisie clavier et accessibilité viennent avec.

### Note

L'alerte automatique de « This Evening » part **avant** l'heure posée, du délai réglé dans « Alert before deadline » (30 min par défaut) — une heure du soir à 18h00 notifie donc à 17h30.

---

## [0.74.0] — 2026-09-20 · Heure à la création, et rappel enfin atteignable

### Corrigé

- **Choisir une date fermait la feuille avant qu'on puisse ajouter un rappel.** `DatePickerModal` a `showTimeOption = false` par défaut, et l'AddTaskSheet ne le passait pas : chaque clic sur un jour déclenchait immédiatement `fireResult` et refermait la feuille, rendant « + Add Reminder », situé en bas, inatteignable. Le drapeau est désormais actif à la création, la feuille reste ouverte et se valide par « Done ».
- `MainActivity` (ajout rapide global) imposait `scheduledGroup = if (projectId == null) group else null` et forçait la date du jour dès qu'un projet était choisi, écrasant le choix de l'utilisateur — même heuristique que celle déjà retirée de `TodayViewModel`.

### Ajouté

- **Heure d'échéance à la création d'une tâche.** Le même drapeau expose le choix « toute la journée » ou heure précise (avec heure de fin optionnelle), qui existait déjà mais n'était offert que dans le détail. `dueTime` et `endTime` sont transmis jusqu'au repository par les quatre points de création.

### Connu

- L'ajout rapide global de `MainActivity` ne passe pas `onTaskCreatedWithReminder` : « + Add Reminder » y reste masqué, faute d'un moyen de naviguer vers le détail depuis ce contexte.

---

## [0.73.1] — 2026-09-20 · Rappels aussi depuis les projets

### Corrigé

- **« + Add Reminder » était absent à la création d'une tâche depuis un projet.** `ProjectDetailScreen` ne transmettait pas `onTaskCreatedWithReminder`, si bien que le bouton — désormais masqué faute de destinataire — n'apparaissait que sur Inbox et Today. Les trois points de création se comportent maintenant pareil.

### Connu

- Sur tablette, le volet de détail projet passe `onTaskClick = { }` ([DetailPaneContent.kt:63](app/src/main/java/com/onlyflows/ui/layout/DetailPaneContent.kt#L63)) : ouvrir une tâche depuis un projet n'y fait rien, bug préexistant. Le renvoi vers les rappels y reste donc inactif lui aussi.

---

## [0.73.0] — 2026-09-20 · Les rappels fonctionnent à la création d'une tâche

### Ajouté

- **« + Add Reminder » fonctionne depuis la création d'une tâche** (Inbox et Today). Si aucune date n'est posée, la tâche reçoit **aujourd'hui** — un rappel a besoin d'un jour sur lequel s'accrocher. La tâche est créée puis son détail s'ouvre avec le sélecteur de rappel déjà affiché.
- La route `TaskDetail` accepte un paramètre optionnel `openReminder`, consommé par `TaskDetailScreen` au chargement.

### Corrigé

- **Le bouton « + Add Reminder » était mort hors de l'écran de détail.** `onAddReminder` n'était câblé que dans `TaskDetailScreen` ; ailleurs le bouton s'affichait quand même, appliquait une date nulle puis fermait la feuille — ce qui basculait la tâche en « Someday » sans jamais ouvrir de sélecteur. Il n'est plus rendu lorsqu'aucun appelant ne peut le traiter.

### Note d'implémentation

Le flux de création délègue au détail de tâche au lieu d'enregistrer le rappel lui-même : poser un rappel exige d'armer l'alarme via `ReminderScheduler` et d'enregistrer d'éventuelles géofences, ce que seul `TaskDetailViewModel` sait faire. Le dupliquer dans les trois ViewModels pouvant créer une tâche aurait triple l'endroit où une alarme peut être oubliée.

---

## [0.72.1] — 2026-09-20 · La date de création de tâche était purement décorative

### Corrigé

- **Toute date choisie à la création d'une tâche était silencieusement perdue.** Les trois écrans ouvrant l'AddTaskSheet (`InboxScreen`, `TodayScreen`, `ProjectDetailScreen`) ignoraient les paramètres `group` et `dueDate` du callback `onAdd` avec `_, _`, et aucun des trois événements `AddTask` ne les transportait. Le sélecteur affichait donc un choix qui n'était jamais enregistré. Les deux valeurs remontent désormais jusqu'au repository.
- **Le champ « When » affichait « Today » depuis l'Inbox.** `defaultGroup` valait `TaskGroup.TODAY` et son type non-nullable empêchait de représenter « pas de date ». Il est maintenant `TaskGroup?` à `null` par défaut : seul `TodayScreen` demande explicitement `TODAY`, et la puce affiche « No date ».
- **Effacer la date basculait la tâche en « Someday ».** `picked == null` était mappé sur `TaskGroup.SOMEDAY`. Someday redevient un choix délibéré de l'utilisateur, jamais une valeur de repli.
- `TodayViewModel.addTask()` n'impose plus son heuristique `scheduledGroup`/`dueDate` selon la présence d'un projet : le choix porté par la feuille fait foi.

### Modifié

- **Menus arrondis et teinte fixée** : les trois `DropdownMenu` de l'AddTaskSheet reçoivent `shape` (14dp au lieu du `CornerExtraSmall` de 4dp, qui jurait avec le reste) et `containerColor` explicites.
- **Icônes dans le sélecteur de projet** : seule l'entrée « Inbox » en portait une. Chaque projet affiche désormais son emoji, ou à défaut une icône déduite de son type (projet, liste, note) teintée à sa couleur.

---

## [0.72.0] — 2026-09-20 · Mouvement : navigation directionnelle et case à cocher animée

### Ajouté

- **Transitions de navigation directionnelles** : glissement d'un cinquième de largeur + fondu, vers la gauche à l'aller et vers la droite au retour. Déclarées une seule fois sur le `NavHost`, donc héritées par toutes les destinations. Auparavant aucune transition n'était déclarée et la navigation retombait sur le fondu par défaut de la bibliothèque, identique dans les deux sens — d'où l'absence de sensation d'avant/arrière.
- **Case à cocher animée** : la coche apparaît sur un ressort légèrement rebondissant pendant que la bordure vide s'efface, le fond se teinte en 180 ms. Un seul pilote d'animation pour les deux, pour qu'ils ne puissent pas se désynchroniser. C'est le geste le plus répété de l'app et il n'avait aucun retour visuel, seulement de l'haptique.
- **`rememberReducedMotion()`** ([Motion.kt](app/src/main/java/com/onlyflows/ui/theme/Motion.kt)) : lit `ANIMATOR_DURATION_SCALE` et neutralise toutes les animations ci-dessus quand l'utilisateur a désactivé les animations système. À rebrancher sur toute animation future.

### Corrigé

- **Cible tactile de la case à cocher** : 22dp, très en dessous du minimum de 48dp recommandé par Android. La zone de contact est maintenant une boîte de 48dp non rognée qui déborde le visuel sans occuper de place supplémentaire — aucun titre ni séparateur ne bouge.

---

## [0.71.1] — 2026-09-20 · Menus et popups déteintés en violet

### Corrigé

- **Tous les menus et popups s'affichaient sur un fond lavande** au lieu du gris neutre de l'app. `lightColorScheme`/`darkColorScheme` définissaient `surface` et `surfaceVariant`, mais aucun des tokens `surfaceContainer*`, `surfaceBright` ni `surfaceDim`. Non définis, ces tokens retombent sur la palette baseline de Material 3, qui est teintée violet — et c'est justement `surfaceContainer` que `DropdownMenu` utilise par défaut. Le contraste était particulièrement visible dans l'AddTaskSheet, qui force `containerColor = surface` (blanc) alors que son menu de projets s'ouvrait en lavande.
- Les sept tokens sont désormais définis sur les deux schémas, alignés sur la palette neutre existante (blanc → #E0E0E0 en clair, #10151C → #2A3344 en sombre). Corrige l'ensemble des menus, dropdowns et composants M3 de l'app, pas seulement celui de l'AddTaskSheet.

---

## [0.71.0] — 2026-09-20 · Agenda dans le widget + rafraîchissement fiable

### Ajouté

- **Les événements d'agenda apparaissent dans le widget** sur les filtres `TODAY` et `UPCOMING` (30 jours), intercalés chronologiquement avec les tâches. Pastille à la couleur du calendrier au lieu de la case à cocher, horaire en sous-ligne (« All day » pour les événements sur la journée). Les calendriers décochés dans Réglages → Calendrier sont respectés, et sans la permission `READ_CALENDAR` le widget se comporte comme avant.
- Toucher un événement l'ouvre dans l'application Agenda du système (`WidgetClickActivity.OPEN_EVENT`).

### Corrigé

- **Les widgets restaient figés tant qu'aucune tâche n'était modifiée** : le seul mécanisme d'auto-rafraîchissement était une alarme `AlarmManager.set()` (inexacte, `RTC`) auto-chaînée toutes les 10 s. Dès que l'app quittait le bucket « Active » de l'App Standby, Android différait ces alarmes de plusieurs minutes à plusieurs heures — d'où un rafraîchissement apparemment aléatoire. En Doze (écran éteint) elle ne partait pas du tout, et la chaîne étant à maillon unique, un seul déclenchement manqué (Doze, process tué par l'OEM, reboot) la tuait définitivement : seule une édition de tâche pouvait la relancer.
- **Le widget ne basculait pas de jour à minuit** : les filtres `TODAY`/`UPCOMING` et la coloration « en retard » sont dérivés de `LocalDate.now()` au moment du build, sans aucun déclencheur au changement de date. Il fallait ouvrir l'app pour voir les tâches du jour.

### Modifié

- Alarme de rafraîchissement unique et partagée par les deux widgets (`WidgetUpdater.scheduleNextRefresh`), en `setExactAndAllowWhileIdle` avec repli inexact — elle survit au Doze. Elle se déclenche au plus tôt entre **minuit** (bascule de jour) et **+15 min** (filet de sécurité), au lieu d'un sondage toutes les 10 s.
- Nouveau `WidgetRefreshReceiver` déclaré au manifeste : reconstruit les widgets et ré-arme l'alarme sur `DATE_CHANGED`, `TIME_SET`, `TIMEZONE_CHANGED`, `BOOT_COMPLETED` et `MY_PACKAGE_REPLACED` — la chaîne ne peut plus rester morte après un reboot ou une mise à jour.
- `updatePeriodMillis` passé de `0` à 30 min sur les deux widgets : filet système supplémentaire, qui ne réveille jamais l'appareil.
- Les tâches du widget sont désormais triées par date **et heure** d'échéance (au lieu de la date seule), pour que les événements d'agenda s'intercalent au bon endroit.

---

## [0.70.1] — 2026-07-08 · Statut des alarmes à jour après édition locale

### Corrigé

- **La notification de statut ne bougeait pas après une édition locale** : régler une heure d'échéance/début armait bien l'alarme, mais le compteur ne se rafraîchissait qu'au démarrage, au boot ou après un delta sync. La réconciliation est maintenant aussi déclenchée par chaque mutation de tâche (même hook que le rafraîchissement des widgets, fire-and-forget, sérialisée par mutex).

---

## [0.70.0] — 2026-07-08 · Notification à l'heure de début

### Ajouté

- **Heure de début (`startTime`) sur les tâches** (migration 38→39, non destructive, synchronisée LAN) : le picker de date de début propose maintenant une heure optionnelle, affichée dans la ligne « Start Date » du détail.
- **Alerte « Starts now »** : notification à l'heure de début exacte (alarme `start_<taskId>`, même canal que l'alerte d'échéance). Armée à l'édition, portée sur l'occurrence suivante des tâches récurrentes, réarmée par la réconciliation.

### Corrigé

- La réconciliation n'armait les alertes d'échéance que pour **3 tâches max** (requête `LIMIT 3` héritée du brief quotidien) — nouvelle requête sans limite couvrant échéances et débuts.
- La notification de statut compte maintenant « time alerts » (échéances + débuts).

---

## [0.69.2] — 2026-07-08 · Notification de statut persistante

### Ajouté

- **Notification persistante « Reminders active »** (silencieuse, importance minimale) : affiche le nombre de rappels armés, l'état des alarmes exactes (✓ ou ⚠ avec l'action à faire) et l'heure du dernier check. Mise à jour à chaque réconciliation (démarrage, boot, delta LAN sync). Preuve visible que le système de notifications est vivant ; désactivable via le canal « Notification status ».

---

## [0.69.1] — 2026-07-08 · Notifications fiables (réconciliation des alarmes)

### Corrigé

- **Les notifications mouraient silencieusement** — cause racine : les alarmes `AlarmManager` sont volatiles (effacées par force-stop, tueurs de batterie OEM, redémarrage) et rien ne les réarmait. Nouveau `AlarmReconciler` idempotent qui réarme tout depuis la DB (rappels, rappels de checklist, imminence, brief quotidien, récap hebdo, geofences), appelé au démarrage de l'app, au boot et après chaque delta LAN sync.
- **Rappels reçus via LAN sync jamais armés** : `applyDelta` écrivait les rappels en DB sans jamais poser d'alarme — un rappel créé sur l'autre appareil ne sonnait jamais ici. Chaque complétion récurrente synchronisée tuait aussi le rappel local (nouvelle ligne, aucune alarme). Corrigé via réconciliation post-delta (uniquement quand le delta a réellement écrit). Les suppressions distantes annulent maintenant l'alarme fantôme.
- **Un tir manqué tuait définitivement un rappel récurrent** : `scheduledAt` restait dans le passé, exclu de `getFutureReminders()` pour toujours. La réconciliation fait avancer les rappels récurrents en retard sur leur prochaine occurrence valide.
- **BootReceiver bloqué sur le premier rappel** : `observeById().collect { return@collect }` ne termine jamais un Flow Room — seul le premier rappel était réarmé après un boot, puis le receiver était tué (timeout goAsync). Remplacé par un appel au réconciliateur.

---

## [0.69.0] — 2026-07-08 · Widget Countdown (Date Tracker)

### Ajouté

- **Nouveau widget 2×2 « Countdown »** : carte affichant le compte à rebours d'un Date Tracker au choix — gros compteur de jours en gras au centre, unité (« days left » / « days ago » / « today! 🎉 ») en dessous, titre (emoji + nom) en bas. Sélection du tracker au placement (reconfigurable par appui long) : trackers de la liste + compteurs intégrés **Fin de mois** et **Fin d'année**. Thème System/Light/Dark comme le widget existant. Trackers annuels et anniversaires comptent vers la prochaine occurrence. Auto-refresh ~10 s (même alarme auto-chaînée) + rebuild sur mutations et après LAN sync.

---

## [0.68.0] — 2026-07-03 · Les rappels suivent les tâches récurrentes

### Ajouté

- **Rappels reportés sur l'occurrence suivante** : compléter (ou abandonner) une tâche récurrente déplace maintenant ses rappels sur la nouvelle occurrence, décalés du même delta que l'échéance (un rappel à 09:00 reste à 09:00 le nouveau jour). Avant, le rappel mourait avec la première occurrence — une seule notification puis plus rien. Les rappels géolocalisés suivent aussi (le geofence, indexé par lieu, reste valide). L'alerte d'imminence (N min avant l'échéance) est réarmée sur la nouvelle occurrence. Fin de récurrence : alarmes annulées et rappels supprimés proprement.
- L'écran de détail ne supprime plus les rappels quand on complète une tâche **récurrente** (comportement conservé pour les tâches simples).

---

## [0.67.0] — 2026-07-03 · Objectifs périodiques + objectifs fiables partout + widget auto-refresh

### Ajouté

- **Réinitialisation périodique des objectifs** : la fréquence (DAILY/WEEKLY/MONTHLY/YEARLY) n'était qu'un libellé — un objectif quotidien atteint restait complété pour toujours. Nouveau champ `periodStart` (migration 37→38, non destructive, synchronisé) : le compteur et l'état complété se réinitialisent au changement de période (minuit / lundi / 1er du mois / 1er janvier), vérifié à l'ouverture des écrans Goals et avant chaque incrément lié à une tâche. ONCE ne se réinitialise jamais ; les objectifs existants sont ancrés sur la période courante sans perte de compteur.

### Corrigé

- **Progression des objectifs sur tous les chemins de complétion** : la mise à jour des objectifs liés vivait uniquement dans l'écran de détail de tâche. Compléter depuis Today/Inbox/Anytime/Someday/Upcoming/Projet, le widget, une notification, l'auto-complétion par checklist ou une **tâche récurrente** ne comptait pas. La logique est déplacée dans `TaskRepository` (`setCompleted` + `completeRecurring`) — chaque complétion incrémente, chaque dé-complétion décrémente, avec garde anti double-comptage sur les appels idempotents.
- **Action « Done » d'une notification sur une tâche récurrente** : marquait la tâche complétée sans créer l'occurrence suivante ni journaliser. Le widget et les notifications passent maintenant par un `complete()` unique du repository qui respecte la récurrence.
- **Limite d'occurrences (endCount) respectée partout** : le contrôle vivait uniquement dans l'écran de détail — compléter une récurrente limitée depuis une liste, le widget ou une notification créait une occurrence au-delà de la limite. Déplacé dans `completeRecurring()` ; la dernière occurrence est maintenant archivée avec son journal « Done » quel que soit l'écran.
- **Widget : rafraîchissement automatique** (~10 s, alarme auto-chaînée inexacte) — couvre le passage de date (retards) et tout chemin sans événement.
- **Widget : rafraîchi après réception d'un delta LAN sync** — les écritures distantes contournent les repositories et ne déclenchaient jamais la mise à jour du widget.

---

## [0.66.0] — 2026-07-02 · Listes en cartes + notes v2 + kanban recentré

### Ajouté

- **Vue projet en onglets** partout : Tasks/Lists/Notes · Archived (n) · Comments (n) — infos et filtre fixés au-dessus, commentaires en panneau messagerie avec saisie en bas.
- **Listes de listes en cartes** : grille adaptative (2 colonnes téléphone, 3/4 tablette), **couverture d'image synchronisée** (stockée dans l'entité, redimensionnée ~600 px), compteur d'items par carte, carte « + » pour créer une liste (appui long sur une carte → définir/retirer la couverture).
- **Notes v2** : groupes de notes (cartes, comme les listes), épingler (tri en tête + icône), archiver/restaurer (onglet Archived), affichage **masonry** (2 colonnes mobile, adaptatif tablette).
- **Markdown complet dans les notes** : blocs de code ```, listes numérotées, citations >, puces imbriquées, liens, titres #–######, ***gras italique***, tableaux, sélection/copie du texte en mode lecture.
- **Écran Projects repensé** : kanban recentré (colonne active au milieu, voisines visibles sur les bords), glisser-déposer des cartes entre statuts (vibration à la prise), échéance sur chaque carte (« No deadline » sinon), vue liste en cartes de statut repliables avec hiérarchie dossier → projet → sous-listes, rangée de stats (compteur par statut), commutateur Board/List flottant en bas, **icônes de statut** (fin des emojis), vue/colonne/repli **persistants**.

### Corrigé

- Alignement des badges/icônes sur la première ligne du titre (ligne de la checkbox) quand le titre passe sur 2 lignes.
- Menu ⋮ des notes aligné en haut de la carte, pas centré.
- Base : migrations 35→37 non destructives (couverture, épingle/archive de note) — données conservées.

---

## [0.65.0] — 2026-07-02 · Journal des récurrentes + widget fiable + grand nettoyage

### Ajouté

- **Journal de suivi des tâches récurrentes** : à chaque complétion/abandon, un commentaire automatique « 🔁 Done — 2 Jul 2026 » (ou Abandoned) est ajouté. L'historique complet des commentaires est copié sur la nouvelle occurrence — le journal reste donc visible sur la tâche vivante, et se synchronise comme n'importe quel commentaire. Fin de récurrence : le journal reste sur la dernière occurrence archivée.
- **Icônes de propriétés dans les listes** : goal, impact, difficulté, date de début, commentaires et suivi du temps sont maintenant visibles sur les lignes de tâches (avant : uniquement dans le détail). Le badge de date affiche la plage horaire début–fin.

### Corrigé

- **Widget — rafraîchissement** : le widget se met à jour après *toutes* les mutations (récurrente complétée, déplacement, suppression, corbeille, étoile, réordonnancement, checklist…) et pas seulement création/édition/complétion simple. Rebind des listes ajouté pour les appareils < Android 12.
- **Widget — détails** : la ligne détail affiche projet, tags et indicateurs de propriétés, plus seulement « date · heure »; visible aussi pour les tâches sans date.
- **Sync** : la dernière complétion/abandon d'une récurrence arrivée à son terme n'était jamais synchronisée (return prématuré).

### Supprimé / Technique

- Suppression du stack Syncthing mort (~1 000 lignes, remplacé par LAN sync depuis longtemps), du worker no-op replanifié toutes les 15 min, des docs obsolètes (doc.md, docs/SYNC.md, docs/ARCHITECTURE.md) et des logs JVM traqués (~46 000 lignes).
- Dépendances retirées : appcompat, adaptive-layout, adaptive-navigation.
- Renommages : fichiers `*RepositoryImpl.kt` → `*Repository.kt`, paramètre `syncthingWriter` → `lanSyncWriter`; MockData réduit à l'usage réel des previews.

## [0.61.0] — 2026-06-30 · App Wear OS (montre) + pont téléphone

### Ajouté

- **Application Wear OS** (`:wear`) inspirée de Tasks.org, branchée sur le système OnlyFlows :
  - Liste de tâches (cartes, complétion, retards en rouge, ajout vocal), sélecteur de liste/filtre (listes intelligentes + projets), édition de tâche (titre vocal, terminée, priorité), réglages.
  - **Rafraîchissement live** : le téléphone notifie la montre à chaque changement.
  - **File hors-ligne** : tâches créées sans le téléphone, synchronisées au retour de connexion.
  - **3 complications** : nombre de tâches actives, progression du jour, ajout rapide.
- **Pont téléphone** : `OnlyFlowsWearService` répond aux requêtes de la montre (getTasks / getLists / getTask / saveTask / complete / getTaskCount) via le Wear Data Layer (MessageClient), en lisant les repos Room existants.

### Technique

- Transport identique à Tasks.org (Data Layer), sans gRPC/protobuf/Hilt : JSON `org.json` + `MessageClient.sendRequest`.

---

## [0.60.0] — 2026-06-30 · Déplacer une tâche (List) + quick-add widget enrichi

### Ajouté

- **Propriété « List » dans le détail de tâche** : la ligne est désormais toujours affichée (avant : masquée si la tâche n'avait pas de projet). Une tâche de l'Inbox peut donc être déplacée vers n'importe quelle liste/projet ou groupe (Today/Anytime/Someday) via le SmartMoveSheet existant.
- **Quick-add widget enrichi** : en plus du titre, choix de **Quand** (Inbox/Today/Anytime/Someday), **Priorité** (Aucune/Basse/Moyenne/Haute) et **Tags** (multi-sélection). La destination par défaut suit le filtre du widget.

---

## [0.59.0] — 2026-06-30 · Nouveau widget (RemoteViews classique, technique Tasks.org)

### Ajouté

- **Widget liste de tâches** reconstruit en RemoteViews classique (`AppWidgetProvider` + `RemoteViewsCompat.setRemoteAdapter` / `RemoteCollectionItems`, sans `RemoteViewsService`). Plus robuste que Glance pour une liste défilante.
- **Filtre** : Today / Anytime / Inbox / Upcoming / Someday / Toutes + projets (écran de config, affiché à la pose et via ⚙).
- **Ajout rapide** sans ouvrir l'app (popup flottante → Inbox).
- **Compléter une tâche** depuis le widget (case à cocher, gère la récurrence).
- **Détails** (date · heure), **retards en rouge**, **thème** (système/clair/sombre), **rafraîchissement auto** à chaque mutation de tâche.

### Technique

- Clics via `setPendingIntentTemplate` + `setOnClickFillInIntent` → activité dispatcher transparente.
- Préférences par widget (SharedPreferences clé `appWidgetId`).
- Ajout dépendance `androidx.core:core-remoteviews:1.1.0`.

---

## [0.58.3] — 2026-06-30 · Widget reconstruit selon les bonnes pratiques Glance officielles

### Corrigé

- **Widget à moitié affiché (root cause)** : `widget_info.xml` n'avait pas d'`android:initialLayout`. Ajout de `@layout/glance_default_loading_layout` (layout de chargement fourni par glance-appwidget) — exigé par la doc, sans lui le widget reste vide jusqu'à un update manuel.

### Modifié

- **Widget reconstruit selon la doc Glance** : `provideGlance` charge les données via `withContext(Dispatchers.IO)` puis `provideContent { GlanceTheme(colors) { … } }`.
- **GlanceTheme (glance-material3)** remplace les couleurs faites main et les drawables de fond ; réutilise les `ColorScheme` clair/sombre de l'app. Thème : suit le système ou force clair/sombre ; retards via `GlanceTheme.colors.error`.
- `SizeMode.Exact`, `actionStartActivity`/`actionRunCallback`, fond via `widgetBackground` + `cornerRadius`.

### Supprimé

- Ancien `OnlyFlowsWidget.kt` (réécrit) et 5 drawables de widget inutilisés.

---

## [0.58.2] — 2026-06-30 · Widget simplifié — quick-add en popup + chooser/réglages en dialog

### Ajouté

- **Ajout rapide sans ouvrir l'app** : le bouton + ouvre une popup flottante (titre → Ajouter) qui crée la tâche dans l'Inbox et se referme, sans entrer dans l'application.

### Modifié

- **Widget allégé** : suppression de la rangée de tris (Date/Priorité/Tag/None). Tri par défaut = date d'échéance.
- **Chooser & réglages en dialog flottant** : la pastille de filtre et l'écran de réglages s'affichent en popup par-dessus l'écran d'accueil au lieu d'un écran plein style « app ».

### Supprimé

- Code mort : `SetSortCallback`, préférence `sortBy`, `keyAddTask`, `priorityRank`, couleurs de chips inutilisées.

---

## [0.58.1] — 2026-06-30 · Fix widget — bouton + (ajout tâche) + sélecteur de filtre

### Corrigé

- **Bouton + du widget** : lançait `MainActivity` sans extra, le flux d'ajout de tâche ne se déclenchait jamais. Passe désormais `EXTRA_ADD_TASK` → ouvre l'ajout de tâche.
- **Choix du filtre** : la pastille cyclait d'un cran par tap (impossible de choisir une liste précise). Elle ouvre maintenant un sélecteur (Toutes / Today / Anytime / Inbox / Upcoming / Someday + projets/sections) — on tape, ça s'applique et se ferme. Réglages (détails / groupe priorité / thème) sur le même écran ; bouton ⚙ retiré (redondant).

---

## [0.58.0] — 2026-06-30 · Widget Glance — filtres listes intelligentes + réglages + retards en rouge

### Ajouté

- **Filtres widget** : la pastille de scope cycle désormais sur les listes intelligentes (All / Today / Anytime / Inbox / Upcoming / Someday) en plus des projets/sections, via les flows DAO existants.
- **Réglages widget** (bouton ⚙ → `WidgetConfigActivity`) : Afficher les détails, Grouper par priorité, Thème (Système / Clair / Sombre).
- **Groupe par priorité** : en-têtes High / Medium / Low / None dans la liste du widget.

### Modifié

- **Thème widget** : la préférence `theme` (définie mais ignorée) est maintenant appliquée (FOLLOW / LIGHT / DARK).

### Corrigé

- **Tâches en retard** : titre affiché en rouge dans le widget quand la date d'échéance est dépassée.

---

## [0.57.0] — 2026-06-30 · Sidebar « Show more » + Archivé en section + alignement TaskItem

### Ajouté

- **Section « Archivé »** : les projets archivés ont désormais leur propre écran (`ArchivedScreen`), accessible comme les autres sections (Trash, Inbox…) au lieu d'un dropdown inline dans la sidebar. Tap ouvre le projet, l'icône désarchive.

### Modifié

- **Sidebar épurée** : seuls Inbox / Today / Upcoming / Anytime / Someday / Logbook restent visibles en haut. Projects, Goals, RSS, Date Tracker, Trash et Archivé sont repliés dans un dropdown « Show more » sous Logbook.

### Corrigé

- **Alignement TaskItem** : badges (récurrence, note, rappel, deadline, checklist) centrés verticalement sur le titre au lieu de flotter au-dessus de la checkbox et du titre.

---

## [0.55.5] — 2026-06-06 · Fix migration DB 30→31

### Corrigé

- **Crash au démarrage** : migration Room 30→31 manquante — `fallbackToDestructiveMigration()` ignoré quand des migrations explicites existent. Ajout de `Migration(30, 31)` avec `ALTER TABLE reminders ADD COLUMN recurrenceType`.

---

## [0.55.4] — 2026-06-06 · Fix rappels récurrents + bouton rappel + navigation backstack

### Corrigé

- **Rappels récurrents** : les rappels quotidiens/hebdomadaires se reprogramment automatiquement après affichage si la tâche n'est pas complétée. Nouveau champ `recurrenceType` persisté en DB (v31), alarmes désormais keyed par `reminderId` (était `taskId`). `BootReceiver` et `ToggleComplete` mis à jour en conséquence.
- **Bouton "Définir ce rappel" toujours grisé** : `persoTarget` était `null` quand la tâche n'avait pas de deadline. Remplacé par un fallback "N jours/semaines à partir d'aujourd'hui".
- **BackStack écrans racines** : `popUpTo(Int)` (API Navigation Fragments, silencieusement no-op en Navigation Compose) remplacé par `popUpTo(findStartDestination().id)` + `saveState`/`restoreState`.

---

## [0.55.2] — 2026-05-15 · Fix widget boutons — clickable premier dans la chaîne

### Corrigé

- **Root cause réel des boutons morts** : dans Glance/RemoteViews, `.clickable()` doit être le **premier** modifier de la chaîne — s'il est après `.background()` / `.padding()`, la vue englobante absorbe l'event et le click n'est jamais reçu. Chaque élément cliquable du widget avait clickable EN DERNIER.
- **Header Box overlay** remplacé par un `Row` — la deuxième Box full-width interceptait silencieusement tous les taps destinés à la scope pill en dessous.

---

## [0.55.1] — 2026-05-15 · Fix widget boutons silencieusement supprimés par R8

### Corrigé

- **ProGuard** — règle `ui.widgets.**` (ancienne tentative) corrigée en `ui.widget.**` ; les `ActionCallback` étaient silencieusement supprimés par R8 en release → aucun bouton ne répondait
- **`@Keep`** ajouté sur `ToggleTaskCallback`, `SetScopeCallback`, `SetSortCallback`
- Règle explicite `-keep class * implements ActionCallback` ajoutée

---

## [0.55.0] — 2026-05-15 · Widget écran d'accueil

### Ajouté

- **Widget Glance 2×2** — widget redimensionnable affichant les tâches actives sur l'écran d'accueil
  - Sélecteur de portée : All / Projet / Section (tap pour cycler)
  - Filtre de tri : Date / Priority / Tag / None
  - Liste scrollable de tâches avec titre, étiquette projet/section, date, heure et indicateur de priorité
  - Bouton `[+]` pour ouvrir l'application
  - Tap sur une tâche → marque comme complétée (avec gestion correcte de la récurrence)
- **Thème** : suit automatiquement le thème système (clair / sombre), zéro coin dur
- **Auto-refresh sans latence** : Room Flow → `updateAll` déclenché à chaque mutation de tâche
- **Récurrence** : le widget appelle `completeRecurring()` au lieu de `setCompleted()` — la prochaine occurrence est correctement créée

---

## [0.50.3] — 2026-05-02 · Correctifs sync Syncthing — mises à jour manquantes

### Corrigé

- **Task** — `setDependsOn`, `setGoals`, `setScheduledGroup` : écriture Syncthing ajoutée après mise à jour DAO
- **Task** — `abandonRecurring` : la nouvelle occurrence et ses items de checklist sont maintenant écrits dans Syncthing ; l'occurrence archivée est également mise à jour
- **Task** — `reorderTasks` : chaque tâche réordonnée est maintenant synchronisée
- **Project** — `archive` / `unarchive` : l'entité est relue puis écrite dans Syncthing après la mise à jour `isArchived`
- **Goal** — `setProgress`, `setCompleted` : écriture Syncthing ajoutée après mise à jour DAO
- **GoalLog** — `setStarred` : écriture Syncthing ajoutée après mise à jour DAO

---

## [0.50.2] — 2026-05-02 · Correctifs sync Syncthing — suppressions manquantes

### Corrigé

- **Syncthing sync — suppressions** — plusieurs types d'entités n'étaient pas correctement propagés lors d'une suppression :
  - `DateTracker` — tombstone Room manquant (`deleted_entities` non alimenté)
  - `ChecklistItem` — tombstone Room manquant
  - `Reminder` (suppression en cascade par tâche) — aucune tombstone fichier ni Room
  - `Attachment` (suppression en cascade par tâche) — aucune tombstone fichier ni Room
  - `TimeEntry` (suppression en cascade par tâche) — aucune tombstone fichier ni Room
  - Tag (suppression groupée `deleteUnused`) — aucune tombstone fichier ni Room
- **Commentaires** — la modification d'un commentaire (`edit`) mettait à jour Room mais pas le fichier JSON Syncthing ; le fichier est désormais réécrit immédiatement.

---

## [0.50.1] — 2026-05-02 · Correctif filtre priorité Today

### Corrigé

- **Filtre priorité Today** — le menu déroulant de priorité disparaissait quand aucune tâche du jour n'avait de tag. La barre de filtres est maintenant toujours affichée ; les chips de tags s'affichent dynamiquement.

---

## [0.50.0] — 2026-05-02 · Archive, filtres dynamiques Today, badge compteur

### Ajouté

- **Archive** — action « Archive » dans le menu contextuel (appui long) de la sidebar pour les types LIST, NOTE et PROJECT. Les éléments archivés disparaissent de la liste active et apparaissent dans une section « Archived (N) » pliable en bas de la sidebar.
- **Restauration d'archive** — bouton « Restore » (icône Unarchive) sur chaque élément archivé pour le remettre dans la liste active.
- **Badge compteur Today** — le titre de la vue Today affiche désormais un badge `complétées/total` (ex. `3/10`) identique aux badges des projets.

### Amélioré

- **Filtres de tags Today** — les chips de filtrage n'affichent plus tous les tags de la base de données : seuls les tags présents sur les tâches visibles du jour (Today + Evening + Overdue) sont proposés. Les filtres actifs qui ne correspondent plus à aucune tâche visible sont automatiquement purgés.

---

## [0.44.0] — 2026-04-25 · Widget Month — navigation mois + headers français

### Amélioré

- **Widget Month** — navigation mois avec boutons `<` / `>` (mois précédent / suivant).
- **Widget Month** — en-têtes jours de la semaine français, lundi en premier : L M M J V S D.
- **Widget Month** — titre du mois en bleu (`AccentBlue`), jour sélectionné en cercle bleu.
- **Widget Month** — couleurs des projets affichées dans la liste des tâches.

---

## [0.43.0] — 2026-04-25 · Widget Clock + Liste

### Ajouté

- **Widget Clock + Liste** — widget rectangulaire 4×2 : horloge numérique (heure + date) à gauche, liste de tâches configurable à droite.
- Badge rouge pour les tâches en retard (overdue), compteur total gris.
- Cercles colorés par projet dans la liste des tâches.
- Config : choix de la liste affichée (Aujourd'hui / Demain / Inbox / Upcoming / Anytime / Someday).

---

## [0.42.0] — 2026-04-25 · Widget Liste — redesign complet

### Amélioré

- **Widget Liste** — nom du projet affiché à droite de chaque tâche (gris, 11sp).
- **Widget Liste** — header : titre `▾` cliquable ouvrant la config + bouton `⋮`.
- **Widget Liste** — `WidgetConfig` étendu : `tagFilter`, `plusDestination` (Today/Inbox), `checkboxAction` (Compléter / Basculer priorité).
- **Widget Config** — interface Things 3 : trois lignes cliquables groupées (Liste / Bouton + / Case à cocher) avec pickers.
- **TogglePriorityCallback** — action de checkbox alternative : bascule priorité HIGH ↔ NONE.

---

## [0.41.1] — 2026-04-25 · Sidebar — visibilité sections (Général > Sidebar)

### Corrigé

- **Sidebar — visibilité** — les toggles sont déplacés dans Général > Sidebar (ils étaient dans les Paramètres principaux et cassaient le scroll).

---

## [0.41.0] — 2026-04-25 · Sidebar — sections masquables + QuoteCard améliorée

### Ajouté

- **Sidebar — sections masquables** — Projects, Goals, RSS, Dates & Comptes, Trash peuvent être masqués/affichés via Paramètres > Général > Sidebar. Persisté dans DataStore.

### Corrigé

- **QuoteCard** — suppression du bouton ✕ (la carte disparaissait définitivement après un tap). La carte est maintenant permanente (nouvelle citation à chaque lancement).
- **QuoteCard position** — déplacée juste au-dessus des tâches (après les filtres/stats), pas sous le titre.

---

## [0.40.0] — 2026-04-25 · QuoteCard dans Projects, ProjectDetail, Logbook

### Ajouté

- **QuoteCard** dans ProjectsScreen (après le sélecteur de vue), ProjectDetailScreen (entre les stats et le filtre), LogbookScreen (sous le header).

---

## [0.32.0] — 2026-04-21 · Bug Fixes + UX Improvements + Collapsible Sections

### Corrigé

- **Commentaires disparaissent** — les commentaires étaient observés dans une coroutine séparée de `loadTask`, créant une condition de course. Fusion dans le même `combine` pour des mises à jour atomiques.
- **Statut projet non synchronisé** — `updateStatus()` ne déclenchait pas `syncthingWriter.writeProject()`. Corrigé.
- **Tâche "Won't do" non synchronisée** — `abandonTask()` manquait un appel `syncWrite(id)`. Corrigé.
- **Réordonnancement de sections non synchronisé** — `section.copy(sortOrder = index)` conservait l'ancien `updatedAt`, forçant le remote à ignorer le changement. Corrigé via `copy(updatedAt = LocalDateTime.now())` dans le repository.
- **Bouton checklist dans AddTask non fonctionnel** — le `onClick` était vide. Implémenté : éditeur inline de checklist dans la fiche de création de tâche.

### Ajouté

- **Sections collapsibles** — tap sur le titre d'une section pour replier/déplier ses tâches. Chevron animé.
- **Sélecteur de section dans TaskDetail** — nouvelle ligne "Section" dans les propriétés d'une tâche (si le projet a des sections).
- **Masquer/afficher les tâches terminées** — nouveau menu "Masquer terminées / Afficher terminées" dans le `...` du projet.

### Amélioré

- **Commentaires triés du plus récent au plus ancien** (DESC).
- **Saisie de commentaire + clavier** — `imePadding()` sur la LazyColumn + scroll automatique vers le bas à chaque nouveau commentaire.
- **Tri auto — tâches terminées en bas** — le comparateur de tri automatique place désormais les tâches `isCompleted` en fin de section.

---

## [0.31.0] — 2026-04-20 · Tags Manager + Bug Fixes

### Ajouté

- **Tags Manager** — nouvel écran accessible via Paramètres → Tags. Permet de créer, renommer, recolorer et supprimer des tags. Bouton "Remove unused" pour nettoyer les tags non utilisés d'un seul tap.
- **Système de couleur des tags** — police vive (colorHex pleine opacité), fond semi-transparent (12 % / 18 % dark), bordure légère (30 % / 45 % dark). Fonctionne en light et dark mode.
- **TagChip cohérent** — tous les affichages de tags (TaskItem, TagsPickerModal, TagsScreen) utilisent le même composant `TagChip` avec le nouveau système de couleur.
- **Log persistant** — les logs sont maintenant écrits dans `filesDir/logs/app.log` (max 1 Mo) ; les crashs en arrière-plan sont conservés après redémarrage.

### Corrigé

- **Suppression de section → tâches orphelines** — supprimer une section ne supprimait que la section (les tâches gardaient leur `projectId` et réapparaissaient dans Anytime/Someday). Corrigé : les tâches sont maintenant soft-deleted avec la section.
- **Statut "Won't do" non synchronisé** — la requête `updateStatus` n'incluait pas `updatedAt`, la sync ignorait le changement. Corrigé.
- **Menu "..." de section à gauche** — le `DropdownMenu` était ancré au coin supérieur gauche de la Row complète. Corrigé via un slot `menuContent` wrappant uniquement le bouton.
- **Bouton "Today" / "Someday" sans effet** — dans `AddTaskSheet`, `onDateSelected` ne mettait pas à jour `group`. "Someday" appelait `onDismiss()` sans `fireResult`. Les deux corrigés.
- **Ouvrir une tâche immédiatement après création** — ajout d'un bouton `OpenInFull` dans `AddTaskSheet` : sauvegarde la tâche et navigue directement vers son détail.

---

## [0.25.0] — 2026-04-16 · UI Bug Fixes — Dark Mode + QuickFind Date Search

### Corrigé

- **Tag badges (dark mode)** — les badges de tags utilisaient `isSystemInDarkTheme()` directement, ignorant le réglage Light/Dark de l'app. Corrigé via `FlowColors.tagChipBg/Fg` injecté par le système de thème.
- **Badges de date `[Today]` / `[5d]` (dark mode)** — couleurs de fond hardcodées en clair (ex. `0xFFF0F4F8`) rendues illisibles en dark mode. Ajout de variantes sombres par état (`DateBadgeOverdueDarkBg/Fg`, `DateBadgeTodayDarkBg/Fg`, `DateBadgeFutureDarkBg/Fg`) dans `FlowColors`.
- **Texte heure événement (dark mode)** — la couleur hex brute du calendrier (ex. bleu marine) appliquée au texte `"21:00-23:59"` devenait illisible en fond sombre. Corrigé avec `lerp(indicatorColor, Color.White, 0.45f)` en dark mode ; la barre colorée garde la couleur d'origine.
- **QuickFind — recherche par date `"17 Apr"` toujours vide** — `LocalDate::from` échouait silencieusement faute de champ année dans le format. Corrigé en extrayant `MONTH_OF_YEAR` + `DAY_OF_MONTH` via `ChronoField` puis en construisant `LocalDate.of(year, month, day)`.
- **QuickFind — `"Cette semaine"` / `"This week"` / `"Ce mois"` sans résultat** — ces mots-clés résolvaient vers une date unique (ex. le lundi), donc la requête SQL cherchait `dueDate = lundi` au lieu d'une plage. Corrigé avec une sealed class `DateQuery` (Single / Range) et une nouvelle méthode `searchByDateRange(start, end)` dans le DAO et le repository.
- **QuickFind — frappe anticipée non supportée** — il fallait saisir le mot en entier pour voir les résultats. Ajout du prefix-matching sur les mots-clés relatifs (min. 2 caractères) : `"auj"` → aujourd'hui, `"dem"` → demain, `"cette"` → cette semaine, `"ce m"` → ce mois, etc.
- **Navigation — retour depuis Today sans confirmation** — appuyer sur Retour depuis l'écran racine quittait l'app silencieusement. Ajout d'un `BackHandler` avec dialog de confirmation `"Quitter OnlyFlows ?"`.

### Ajouté

- **`DateQuery` (sealed class)** — `Single(date)` pour les dates ponctuelles, `Range(start, end)` pour les plages (semaine, mois, semaine N).
- **`TaskDao.searchByDateRange` / `searchByDateRangeWithItems`** — nouvelle requête Room `dueDate >= :start AND dueDate <= :end OR startDate >= :start AND startDate <= :end`.
- **`TaskRepository.searchByDateRange`** — nouvelle méthode dans l'interface et l'implémentation.
- **QuickFind header de plage** — affiche `"16 Apr – 22 Apr 2026"` avec sous-titre `"Show all tasks in this period"` pour les résultats de semaine/mois.
- **Mots-clés FR/EN supplémentaires** — `hier` / `yesterday`, `ce mois-ci`, prefix-matching sur tous les mots-clés relatifs.

---

## [0.24.0] — 2026-04-16 · LAN Sync — Device Authorization

### Ajouté

- **Whitelist d'appareils de confiance** — chaque appareil maintient une liste `trusted_device_ids` (DataStore JSON). Seuls les appareils explicitement autorisés peuvent synchroniser des données.
- **`SyncPreferences`** — nouveaux champs `trustedDeviceIds: Flow<Set<String>>` + méthodes `addTrustedDevice()`, `removeTrustedDevice()`, `isTrusted()`.
- **`SyncServer`** — intercepteur sur toutes les routes sauf `/ping` : vérifie l'en-tête `X-Device-Id` dans la whitelist, retourne **HTTP 403** si absent ou non autorisé. La découverte (ping) reste publique.
- **`SyncClient`** — envoie `X-Device-Id: <thisDeviceId>` sur chaque requête via `defaultRequest`.
- **`SyncRepositoryImpl`** — `syncWithPeer()` abandonne immédiatement si le pair n'est pas dans la whitelist.
- **`SyncOrchestrator`** — la synchronisation automatique (découverte + périodique 30 s) ne déclenche que pour les pairs de confiance.
- **UI (`SyncSettingsScreen`)** — liste des appareils mise à jour :
  - Pair non autorisé : icône cadenas ouvert (gris) + bouton **"Autoriser"**
  - Pair autorisé : icône cadenas fermé (vert) + bouton **"Sync"** + bouton **"Révoquer"** (rouge)
  - En-tête : `"Appareils détectés (N) — X autorisé(s)"`
- **`SyncViewModel`** — `trustedDeviceIds: Set<String>` dans `SyncUiState` + actions `trustDevice()` / `untrustDevice()`.

---

## [0.23.0] — 2026-04-16 · LAN Sync with Conflict Resolution + Attachment File Sync

### Ajouté

- **Synchronisation LAN peer-to-peer** — découverte automatique via Android NSD (`_onlyflows._tcp`), serveur HTTP embarqué Ktor CIO (port 47120), synchronisation bidirectionnelle Last-Write-Wins basée sur `updatedAt`.
- **`updatedAt`** ajouté sur 8 entités Room : `ChecklistItem`, `Section`, `Tag`, `Folder`, `SavedLocation`, `Reminder`, `TimeEntry`, `Attachment` (+ `syncedFrom: String?` sur `Attachment`).
- **`SyncMetaEntity`** (`sync_meta`) — curseur de dernière synchronisation par pair.
- **`DeletedEntityEntity`** (`deleted_entities`) — registre des suppressions (tombstones) ; les suppressions propagées ne peuvent pas être ressuscitées.
- **`SyncDao`** — upserts, requêtes `changedSince`, `maxUpdatedAt`, gestion tombstones, `updateAttachmentUri`.
- **`SyncPreferences`** — `deviceId` (UUID stable), `deviceName`, `syncEnabled`, `syncPort`, `syncAttachments`, `maxAttachmentSizeMb`.
- **`LanDiscoveryManager`** — enregistre et découvre les services NSD ; expose `StateFlow<List<PeerInfo>>`.
- **`SyncServer`** — routes : `GET /ping`, `GET /manifest`, `POST /pull`, `GET /files/{id}` (streaming via ContentResolver).
- **`SyncClient`** — client Ktor CIO ; `ping`, `fetchManifest`, `pull`, `downloadFile`.
- **`ConflictResolver`** — LWW pur : tombstone > entité récente > entité ancienne.
- **`SyncRepositoryImpl`** — session complète : ping → manifest → tombstones → pull delta → résolution conflits → téléchargement pièces jointes → mise à jour curseur.
- **`AttachmentSyncer`** — télécharge les fichiers dans `getExternalFilesDir("attachments")/sync/`, respecte le toggle et la limite de taille.
- **`SyncOrchestrator`** — `SupervisorJob + Dispatchers.IO` ; sync au peer-discovery + périodique 30 s.
- **`SyncForegroundService`** — maintient le serveur Ktor actif en arrière-plan avec notification persistante.
- **`SyncSettingsScreen`** / **`SyncViewModel`** — toggle on/off, nom de l'appareil, statut sync, toggle pièces jointes, limite de taille, liste des pairs découverts.
- **DB version 23 → 24** (`fallbackToDestructiveMigration`).
- **Permissions** `AndroidManifest` : INTERNET, ACCESS_WIFI_STATE, CHANGE_WIFI_MULTICAST_STATE, FOREGROUND_SERVICE, FOREGROUND_SERVICE_DATA_SYNC, READ_MEDIA_*.
- **Dépendances** : Ktor 2.3.12 (server-cio, client-cio, content-negotiation, serialization-json), kotlinx-serialization-json 1.7.3, plugin `kotlin.serialization`.

---

## [0.22.1] — 2026-04-16 · Bug fixes (5)

### Corrigé

- **Bug 1 — Tag badges ignoraient le thème de l'app** : `Theme.kt` — ajout de `tagChipBg`, `tagChipFg` et `isDark` dans `FlowColors`, renseignés correctement dans les branches light/dark ; `TaskItem.kt` — `TagChip` lit désormais `MaterialTheme.flowColors.tagChipBg/Fg` au lieu d'appeler `isSystemInDarkTheme()` directement.
- **Bug 2 — Texte de l'heure illisible en mode sombre** : `AgendaCard.kt` — en mode sombre, la couleur du texte de l'heure est `lerp(indicatorColor, Color.White, 0.45f)` ; la barre de couleur garde la teinte d'origine, seul le texte est éclairci.
- **Bug 3 — La recherche "16 Apr" / "16 Avr" ne retournait aucun résultat** : `QuickFindViewModel.kt` — correction de la logique de capitalisation : chaque token alphabétique est capitalisé individuellement ("16 apr" → "16 Apr") au lieu de mettre en majuscule le premier caractère de la chaîne entière (qui était un chiffre, donc rien ne changeait).
- **Bug 4 — Dates relatives en langage naturel non reconnues** : `QuickFindViewModel.kt` — détection de mots-clés au début de `tryParseDate()` : `aujourd'hui`/`today`, `demain`/`tomorrow`, `hier`/`yesterday`, `cette semaine`/`this week`, `ce mois`/`this month`.
- **Bug 5 — Retour sur Today quittait l'app silencieusement** : `TodayScreen.kt` — ajout d'un second `BackHandler(enabled = true)` affichant un `AlertDialog("Quitter OnlyFlows ?")` ; le premier handler (désélection) garde la priorité car il est enregistré en premier.

---

## [0.22.0] — 2026-04-15 · Deprecation fixes + Performance pass

### Modifié

- **`@Immutable`** ajouté sur tous les modèles domaine (`Task`, `Project`, `Section`, `Tag`, `Reminder`, `ChecklistItem`, `Folder`, `Comment`, `Attachment`, `TimeEntry`, `Note`, `AgendaEvent`, `CalendarAccount`, `RecurrenceRule`, `SavedLocation`, `ActionLog`, `StatusLogEntry`, `FilterPreset`, `ProjectTaskProgress`) → Compose peut maintenant sauter les recompositions inutiles.
- **`SimpleDateFormat` / `java.util.Date` supprimés** dans `BackupManager` et `BackupSettingsScreen` → remplacés par `DateTimeFormatter` / `LocalDateTime` / `Instant` (`java.time.*`), thread-safe.
- **Filtres mémoïsés** dans `AnytimeScreen`, `TodayScreen`, `InboxScreen` — les blocs `state.tasks.filter{}` sont maintenant dans `remember(...)` et ne recalculent que si leurs entrées changent.
- **Boucle ticker infinie corrigée** (`ProjectDetailViewModel`) — le `while(true)` tournait en permanence même sans timer actif (fuite CPU/mémoire) ; remplacé par un `collectLatest` sur `activeProjectEntry` qui ne tick que pendant l'exécution d'un chrono.
- **`distinctUntilChanged()`** ajouté sur les chaînes `combine(...)` dans `TodayViewModel`, `InboxViewModel`, `ProjectsViewModel` → évite les mises à jour d'état redondantes.
- **Indices Room** ajoutés sur `tasks` (`projectId`, `scheduledGroup`, `dueDate`, `isCompleted`, `deletedAt`, indices composites) → requêtes filtrées 10–100× plus rapides ; DB version 22 → **23**.
- **Requêtes N+1 éliminées** (`TaskRepositoryImpl`) — les 14 patterns `flatMapLatest + combine` (1 requête par tâche pour ses items de checklist) remplacés par des méthodes `@Transaction @Relation` Room → 50 tâches = 2 requêtes au lieu de 51.
- **Fan-out de flows par projet supprimé** (`ProjectsViewModel`) — les `2 × N` observers live (un `COUNT` complété + un `COUNT` total par projet) remplacés par une seule requête agrégée `GROUP BY projectId` → 100+ observers → 1 pour 50 projets.

---

## [0.21.0] — 2026-04-15 · Location-based reminders (GPS offline)

### Ajouté

- **`SavedLocationEntity`** — entité Room `saved_locations` (`id`, `label`, `latitude`, `longitude`, `radiusMeters`).
- **`SavedLocationDao`** — `observeAll`, `getAll`, `getById`, `insert`, `delete`.
- **`SavedLocationRepository`** + **`SavedLocationRepositoryImpl`** — couche domaine + implémentation.
- **`SavedLocation`** — modèle domaine dans `Models.kt`.
- **`GeofenceManager`** — wraps Android `GeofencingClient` (offline GPS) : `register(locationId, lat, lng, radius)` ENTER transition, `unregister`, `unregisterAll`.
- **`GeofenceReceiver`** — `BroadcastReceiver` qui reçoit les événements geofence et poste une notification de rappel pour chaque reminder lié à la location.
- **`LocationsSettingsScreen`** — nouvel écran `settings/locations` : liste des locations sauvegardées, FAB → dialog d'ajout (label + lat/lng + rayon), suppression avec désenregistrement du geofence.
- **Permissions** — `ACCESS_FINE_LOCATION` + `ACCESS_BACKGROUND_LOCATION` dans `AndroidManifest.xml` ; flow de demande de permission dans `LocationsSettingsScreen`.
- **Entrée "Locations"** dans `SettingsScreen` (icône `LocationOn`).
- **Location picker dans `ReminderPickerSheet`** — dropdown des locations sauvegardées (affiché uniquement si ≥ 1 location existe) ; sélectionner une location enregistre un geofence au moment de la sauvegarde du rappel.
- Route `Screen.LocationsSettings` câblée dans `AppNavigation`.

### Modifié

- **`ReminderEntity`** — champ `locationId: String? = null` ajouté ; `toDomain()` / `toEntity()` mis à jour.
- **`Reminder`** — champ `locationId: String? = null` ajouté.
- **`TaskDetailEvent.AddReminder`** — paramètre `locationId: String? = null` ajouté.
- **`TaskDetailViewModel`** — `locationRepo` + `geofenceManager` injectés ; enregistre le geofence à l'ajout du rappel si `locationId` renseigné.
- **`BootReceiver`** — ré-enregistre les geofences des reminders avec `locationId` au démarrage.
- **`AppContainer`** — `savedLocationRepository`, `geofenceManager` ajoutés ; dépendance Gradle `play-services-location:21.3.0`.
- **`AppDatabase`** — version 21 → **22** (`SavedLocationEntity` + `savedLocationDao()`).

---

## [0.20.0] — 2026-04-15 · Logbook étendu — Journal d'actions

### Ajouté

- **`ActionLogEntity`** — entité Room `action_log` (`id`, `actionType`, `entityId`, `entityType`, `label`, `extra`, `occurredAt`).
- **`ActionLogDao`** — `insert`, `observeAll`, `observeByEntity`, `deleteOlderThan`.
- **`ActionLogRepository`** + **`ActionLogRepositoryImpl`** — couche domaine + implémentation.
- **`ActionType`** enum — `TASK_CREATED`, `TASK_COMPLETED`, `TASK_UNCOMPLETED`, `TASK_ARCHIVED`, `TASK_DELETED`, `TASK_RESTORED`, `TIMER_STARTED`, `TIMER_STOPPED`, `PROJECT_STATUS_CHANGED`, `COMMENT_ADDED`.
- **`ActionLog`** — modèle domaine dans `Models.kt`.
- **Instrumentation des repositories** — chaque action significative écrit une entrée dans `action_log` :
  - `TaskRepositoryImpl` : create, complete/uncomplete, archive/restore, soft-delete, restore from trash.
  - `TimeEntryRepositoryImpl` : timer start, timer stop (avec durée en `extra`).
  - `ProjectRepositoryImpl` : changement de statut.
  - `CommentRepositoryImpl` : commentaire ajouté.
- **Onglet "Journal" dans `LogbookScreen`** — `TabRow` avec deux onglets : **Archived** (existant, inchangé) + **Journal** (log chronologique groupé par jour, icône+libellé par type d'action).

### Modifié

- **`LogbookUiState`** — champs `journalEntries: List<ActionLog>`, `selectedTab: Int` ajoutés.
- **`LogbookViewModel`** — collecte `actionLogRepo.observeAll()` en plus des archives ; `selectTab()`.
- **`AppContainer`** — `actionLogRepository` instancié ; injecté dans `TaskRepositoryImpl`, `TimeEntryRepositoryImpl`, `ProjectRepositoryImpl`, `CommentRepositoryImpl`.
- **`AppDatabase`** — version 20 → **21** (`ActionLogEntity` + `actionLogDao()`).

---

## [0.19.0] — 2026-04-15 · Temps total projet — réactif + ticker live

### Ajouté

- **`TimeEntryDao.observeByProject()`** — variante Flow de `getByProject()` ; Room émet automatiquement à chaque insert/update/delete dans `time_entries` pour les tâches du projet.
- **`TimeEntryRepository.observeByProject()`** — interface + implémentation (`map { toDomain() }`).

### Modifié

- **`ProjectDetailViewModel`** :
  - Remplace le chargement one-shot `getTotalSecondsForProject()` par une collecte réactive de `observeByProject()` : le total se met à jour immédiatement lorsqu'un chronomètre démarre ou s'arrête depuis n'importe quel écran.
  - Ajoute un **ticker 1 s** en `init {}` (même pattern que `TaskDetailViewModel`) : `totalTrackedSeconds = totalCompletedSeconds + elapsed` tant qu'une entrée active existe.
  - `totalCompletedSeconds` et `activeProjectEntry` préservés dans le `combine` collect pour ne pas être écrasés par les mises à jour du graphe de tâches.
- **`ProjectDetailUiState`** : nouveaux champs `totalCompletedSeconds: Long` et `activeProjectEntry: TimeEntry?`.

---

## [0.18.0] — 2026-04-15 · Démarrer le minuteur depuis la sélection multiple

### Ajouté

- **"Démarrer le minuteur" dans `BulkMoreSheet`** — option visible uniquement lorsqu'une seule tâche est sélectionnée (garde `selectedCount == 1` déjà en place dans le composant). Stoppe tout `TimeEntry` actif pour la tâche, crée un nouvel entry, puis quitte le mode sélection.
- **`BulkMoreSheet` câblé dans tous les écrans de tâches** :
  - **Today** — `onTrackTask` désormais transmis (était silencieusement ignoré, callback null).
  - **Inbox** — même correction, `onTrackTask` branché sur `StartTimerForSelected`.
  - **Anytime** — intégration complète : `showBulkMore: Boolean` dans l'état, événements `ShowBulkMore / HideBulkMore / BulkStar / BulkSetPriority / BulkAddTag / BulkSchedule / StartTimerForSelected`, `BulkMoreSheet` rendu, `onMore` câblé dans `SelectionBar`.
  - **Someday** — même intégration qu'Anytime.
  - **ProjectDetail** — `onMore = { /* TODO */ }` remplacé, `showBulkMore` ajouté à l'état, tous les handlers câblés ; utilise le `timeRepo` déjà présent dans le ViewModel.

### Modifié

- Label "Track task — Start timer" renommé en **"Démarrer le minuteur"** (cohérence française avec le reste de l'UI).
- `TimeEntryRepository` injecté dans `TodayViewModel`, `InboxViewModel`, `AnytimeViewModel`, `SomedayViewModel` (déjà présent dans `ProjectDetailViewModel`).

---

## [0.17.0] — 2026-04-15 · Écran À propos · Paramètres généraux

### Ajouté

- **`AboutAppScreen`** — écran accessible depuis `Paramètres → À propos` (`settings/about`) : version de l'app, description, stack technique, mentions légales / licences open-source.
- **`GeneralSettingsScreen`** — écran `settings/general` avec deux réglages persistés en DataStore :
  - **Format d'heure 24 h / 12 h** — bascule AM/PM ; appliqué à tous les affichages d'heure dans l'app (rappels, créneau horaire, TimerRow…).
  - **URLs cliquables dans les notes** — active ou désactive la détection et le rendu des liens hypertexte dans les champs `note` de tâche et de projet.
- Route `Screen.About` et `Screen.GeneralSettings` câblées dans `AppNavigation`.
- Entrées correspondantes dans `SettingsScreen`.

---

## [0.16.0] — 2026-04-14 · Bugfixes — rendu tâches + delete soft + indicateur note

### Corrigé

- **`observeToday()` — tâches invisibles avec deadline passée** — La query SQL incluait `AND (dueDate IS NULL OR dueDate >= :today)` qui excluait silencieusement toute tâche ayant `scheduledGroup = TODAY/THIS_EVENING` **et** une deadline antérieure à aujourd'hui. Ces tâches disparaissaient de la vue Today sans atterrir nulle part si elles étaient aussi complétées. Condition supprimée : le `scheduledGroup` est le seul critère de routing Today.
  - Fichier : `data/local/dao/TaskDao.kt` — `observeToday()`
- **Multi-sélection delete (Today / Someday / Anytime) — suppression définitive au lieu de Trash** — Les trois ViewModels appelaient `taskRepo.deleteAll()` (hard delete) au lieu de `taskRepo.softDelete()`. Les tâches supprimées via la `SelectionBar` étaient effacées de la base de données sans passer par la Corbeille, rendant tout restore impossible. Corrigé par `ids.forEach { taskRepo.softDelete(it) }` — cohérent avec Inbox, ProjectDetail et les swipe-to-delete des mêmes écrans.
  - Fichiers : `ui/screens/today/TodayViewModel.kt`, `ui/screens/someday/SomedayViewModel.kt`, `ui/screens/anytime/AnytimeViewModel.kt`
- **`hasNote` jamais mis à jour — indicateur note toujours absent** — `TaskEntity.toDomain()` copiait `hasNote = hasNote` depuis la valeur stockée en base, sans jamais la recalculer. Saisir ou effacer une note ne mettait pas à jour le flag, donc l'icône note sur `TaskItem` ne s'affichait jamais. Corrigé en calculant `hasNote = note.isNotBlank()` à chaque lecture.
  - Fichier : `data/local/entity/TaskEntity.kt` — `toDomain()`

---

## [0.15.0] — 2026-04-10 · Pièces jointes

### Ajouté

- **Pièces jointes** — section "Pièces jointes" dans `TaskDetailScreen` entre les rappels et le chronomètre :
  - Sélecteur système (`ActivityResultContracts.OpenDocument`) → permission persistante via `takePersistableUriPermission`.
  - Métadonnées extraites via `ContentResolver` (nom, taille, type MIME).
  - Affichage par ligne : icône contextuelle selon le type (image, vidéo, audio, PDF, archive, texte), nom, taille formatée.
  - Tap sur un fichier → `Intent.ACTION_VIEW` avec `FLAG_GRANT_READ_URI_PERMISSION`.
  - Bouton ✕ par pièce jointe + bouton "Ajouter une pièce jointe" quand la liste n'est pas vide.
  - Indicateur 📎 sur `TaskItem` quand `task.hasAttachments = true`.
- **`AttachmentEntity`** — entité Room `attachments` (`id`, `taskId`, `fileName`, `mimeType`, `uri`, `fileSize`, `createdAt`).
- **`AttachmentDao`** — `observeByTask`, `insert`, `delete`, `deleteByTask`, `countByTask`.
- **`AttachmentRepository`** + **`AttachmentRepositoryImpl`** — couche domaine + implémentation.
- **`Attachment`** — modèle domaine dans `Models.kt`.
- `Task.hasAttachments: Boolean` — flag persisté en DB, mis à jour à l'ajout/suppression.
- `TaskDetailEvent.AddAttachment`, `TaskDetailEvent.DeleteAttachment` — nouveaux événements.
- `TaskDetailUiState.attachments: List<Attachment>` + `TaskDetailViewModel.loadAttachments(taskId)`.
- `TaskDetailEvent.Delete` — supprime aussi les pièces jointes via `attachmentRepo.deleteByTask`.

### Modifié

- `AppDatabase` — version 18 → **19** (`AttachmentEntity` + `attachmentDao()`).
- `TaskEntity` — champ `hasAttachments: Boolean = false` ajouté dans `toDomain()` / `toEntity()`.
- `AppContainer` — `attachmentRepository: AttachmentRepository` ajouté.
- `loadTask()` dans `TaskDetailViewModel` — `attachments` préservé dans le `collect` (même pattern que `comments`/`reminders`).

---

## [0.14.0] — 2026-04-10 · Icône adaptative V3 · Sons & notifications

### Ajouté

- **Icône adaptative V3** — refonte complète de `ic_launcher_foreground.xml` :
  - Fond blanc (`#FCFDFD`) couvrant tout le viewport 155×155, logo découpé en `fillType="evenOdd"` (fond gradient bleu visible à travers).
  - Courbe S bleue (`#3D8EF0`), accent droit (`#254572`), zone de remplissage (`#3272E3`), arc bas (`#254572`).
  - `ic_launcher_background.xml` — dégradé bleu linéaire `#3D8EF0 → #2669D5` (inchangé depuis V1).
  - `ic_launcher_monochrome.xml` — chemins blanc pour icônes thématiques Android 13.
- **`NotificationSettingsScreen`** — nouvel écran de paramètres notification (`settings/notifications`) :
  - Bandeau rouge tappable si les notifications sont désactivées système → ouvre `ACTION_APP_NOTIFICATION_SETTINGS`.
  - Toggle **Son** (icône VolumeUp) — sélectionne entre canal `onlyflows_reminders` (son système) et `onlyflows_reminders_silent`.
  - Toggle **Vibration** — `longArrayOf(0, 250, 100, 250)` ou `longArrayOf(0)`.
  - Toggle **Contourner DND** — ajoute `CATEGORY_ALARM` sur la notification.
  - Lien vers les paramètres notification système.
- **`NotificationPreferences`** — `DataStore` avec `soundEnabled`, `vibrationEnabled`, `bypassDnd` (défauts : true / true / false). Méthode `snapshot()` pour lecture synchrone hors Flow.
- **Deux canaux de notification** — `onlyflows_reminders` (IMPORTANCE_HIGH, son + vibration) et `onlyflows_reminders_silent` (IMPORTANCE_LOW). Sélection au moment de la notification selon la préférence son.
- Route `Screen.NotificationSettings` câblée dans `AppNavigation`.
- Entrée "Sons & notifications" dans `SettingsScreen` (icône `NotificationsNone`).

### Modifié

- `ReminderReceiver` — lit les préférences via `notifPrefs.snapshot()` dans un bloc `goAsync()` + coroutine. Applique son/vibration/DND avant de poster la notification.
- `ReminderReceiver.ensureChannels(context)` — remplace `createNotificationChannel()` dans `OnlyFlowsApp`.
- `BootReceiver` — utilise `reminderRepo.getFutureReminders()` (table `reminders`) au lieu du champ `reminderAt` sur la tâche.
- `AndroidManifest.xml` — permissions `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` + `WAKE_LOCK` ajoutées.
- `MainActivity` — `requestBatteryOptimizationExemption()` remplace `requestExactAlarmsIfNeeded()` (plus agressive).

---

## [0.13.0] — 2026-04-10 · Reminders multiples · AlarmManager fix · Notification pipeline

### Ajouté

- **Reminders multiples** — une tâche peut avoir N rappels (remplacement du champ `reminderAt: LocalDateTime?` par une table dédiée) :
  - `ReminderEntity` / `ReminderDao` / `ReminderRepository` / `ReminderRepositoryImpl` — couche complète.
  - `RemindersMetaSection` dans `TaskDetailScreen` — liste de rappels (format `EEE, d MMM · HH:mm`), bouton ✕ par rappel, bouton "Add reminder" en bas, état vide = MetaRow tappable.
  - `TaskDetailEvent.AddReminder(at)` + `TaskDetailEvent.DeleteReminder(id)` — remplacent `SetReminder`.
  - `Task.hasReminders: Boolean` — flag maintenu à jour (true si ≥ 1 rappel, false après suppression du dernier).
  - Indicateur 🔔 sur `TaskItem` quand `task.hasReminders = true`.
- **`ReminderPickerSheet`** — shortcuts "Dans 1 minute (test)", "Ce soir · 18:00" + date+heure custom. Bannière d'avertissement sur API 31+ sans permission `SCHEDULE_EXACT_ALARM`.
- **`DatePickerModal` — bouton "Add Reminder" fonctionnel** — callback `onAddReminder` : sauvegarde d'abord la date puis ouvre le `ReminderPickerSheet`.
- **Exemption battery optimization** — `requestBatteryOptimizationExemption()` dans `MainActivity` : invite l'utilisateur à exempter l'app d'optimisation batterie (Android Doze).

### Modifié

- **`ReminderScheduler`** — logique AlarmManager corrigée :
  - API ≥ 31 : `canScheduleExactAlarms()` → `setExactAndAllowWhileIdle` ou fallback `setAndAllowWhileIdle`.
  - API < 31 : `setExactAndAllowWhileIdle` directement (permission non requise).
  - Try/catch `SecurityException` avec fallback.
  - Logs `Log.d/w/e` à chaque étape.
- **`ReminderReceiver.completeTask`** — coroutine protégée par `goAsync()` + `pendingResult.finish()` en `finally`.
- **`TaskDetailViewModel.loadTask()`** — `_uiState.update { current -> newState.copy(comments = current.comments, reminders = current.reminders) }` pour ne pas écraser les listes chargées séparément.
- `AppDatabase` — version 16 → 17 (table `reminders`) → 18 (champ `hasReminders` sur `tasks`).
- `Task` — `reminderAt: LocalDateTime?` supprimé, `hasReminders: Boolean` ajouté.
- `MockData`, `TodayViewModel` — références à `reminderAt` nettoyées.

---

## [0.12.0] — 2026-04-03 · Convert task → Project · AddTask priority picker

### Ajouté

- **Convert Task → Project** — menu `⋯` dans la `TopBar` de `TaskDetailScreen` → "Convert to Project" :
  - Crée un `Project` avec le titre, la note et la `dueDate` de la tâche source.
  - Convertit chaque item de la checklist en tâche dans le nouveau projet (avec `isCompleted` conservé).
  - Supprime la tâche originale.
  - Navigue automatiquement vers le `ProjectDetailScreen` du projet créé.
- **AddTask — priority picker** — le bouton flag (🔴/🟠/🔵/⬜) dans `AddTaskSheet` ouvre un `DropdownMenu` pour choisir la priorité avant d'envoyer la tâche. La priorité sélectionnée est transmise aux événements `AddTask` de Inbox, Today et ProjectDetail.
- `TaskDetailEvent.ConvertToProject` — nouvel événement dans `TaskDetailViewModel`.
- `TaskDetailUiState.convertedProjectId: String?` — déclenche la navigation via `LaunchedEffect` dans `TaskDetailScreen`.
- `onConverted: (String) -> Unit` — nouveau callback sur `TaskDetailScreen`, câblé dans `AppNavigation`.

### Modifié

- `AddTaskSheet.onAdd` — signature étendue : `(title, group, dueDate, priority: TaskPriority)`.
- `InboxEvent.AddTask`, `TodayEvent.AddTask`, `ProjectDetailEvent.AddTask` — champ `priority: TaskPriority` ajouté.
- `InboxViewModel`, `TodayViewModel`, `ProjectDetailViewModel` — transmettent la priorité lors de l'insertion de la tâche.

---

## [0.11.0] — 2026-04-03 · Inbox multi-sélection · Upcoming drag · Anytime/Someday redesign

### Ajouté

- **Anytime redesigné** — affiche : ① les tâches **appartenant à un projet**, sans date, avec priorité (auto) ; ② toute tâche **explicitement déplacée** (`scheduledGroup = ANYTIME`). Les tâches standalone (Inbox) n'y apparaissent que via move manuel. Tri par priorité décroissante.
- **Someday redesigné** — affiche : ① les tâches **appartenant à un projet**, sans date, sans priorité (auto) ; ② toute tâche **explicitement déplacée** (`scheduledGroup = SOMEDAY`). Même règle : pas d'auto-transfer depuis l'Inbox.
- **SmartMoveSheet** (`overlays/SmartMoveSheet.kt`) — nouveau composant de déplacement unifié pour Inbox / Anytime / Someday :
  - Options rapides en haut : ✨ Anytime, 🌊 Someday, 📥 Inbox (selon contexte)
  - La vue courante est masquée (ex: depuis Anytime, Anytime n'apparaît pas)
  - Puis liste de projets avec drill-down vers les sections (identique à `MoveTaskSheet`)
- **Multi-sélection Anytime & Someday** — long-press → mode sélection, `SelectionBar` (Move / Delete / More), `BackHandler` pour désélectionner
- **Upcoming — drag-to-reschedule** — long-press sur une tâche → glisser vers une autre date. Sur le relâché, détecte le `DayHeader` le plus proche et met à jour `dueDate` via `RescheduleTask` event.
- `TaskDao.observeAnytime()` — query SQL dédiée : `projectId IS NULL AND dueDate IS NULL AND isCompleted = 0 AND (scheduledGroup = 'ANYTIME' OR (priority != 'NONE' AND scheduledGroup IS NULL))`
- `TaskDao.observeSomeday()` — query SQL dédiée : similaire pour `priority = 'NONE'`
- `TaskDao.setScheduledGroup(id, group, now)` — `UPDATE` ciblé sur `scheduledGroup`
- `TaskRepository.observeAnytime()`, `observeSomeday()`, `setScheduledGroup()` — ajoutés à l'interface et à `TaskRepositoryImpl`
- `UpcomingEvent.RescheduleTask(taskId, newDate)` — déclenche `taskRepo.update(task.copy(dueDate = newDate))`

### Modifié

- **Inbox** — query mise à jour : `WHERE projectId IS NULL AND scheduledGroup IS NULL AND isCompleted = 0`. Les tâches déjà routées vers Today/Anytime/Someday n'encombrent plus l'Inbox.
- **Badge Inbox sidebar** — count mis à jour : ne compte plus les tâches avec `scheduledGroup` défini.
- **Inbox SelectionBar** — `MoveTaskSheet` remplacé par `SmartMoveSheet` (inclut Anytime et Someday comme destinations).
- `InboxEvent.MoveSelected` — signature étendue : `(scheduledGroup: TaskGroup?, projectId: String?, sectionId: String?)`.
- `AnytimeViewModel` et `SomedayViewModel` — entièrement réécrits : utilisent les nouvelles queries `observeAnytime()`/`observeSomeday()`, observent les projets pour le MoveSheet, multi-sélection complète.
- `UpcomingScreen` — `SwipeableTaskItem` remplacé par `TaskItem` + `ReorderableItem` + `longPressDraggableHandle` pour le drag. `localItems` miroir de `state.items` pour les animations de drag visuelles.

---

## [0.10.0] — 2026-04-03 · Task interdépendante (DB + UI complet)

### Ajouté

- **`Task.dependsOnTaskId: String?`** — nouveau champ nullable en base (Room v10). Une tâche peut bloquer sur la complétion d'une autre.
- **TaskDetailScreen — "Dépend de"** — `MetaRow` tappable ouvrant `DependencyPickerSheet` : liste searchable de toutes les tâches, coche sur la sélection courante, option "Supprimer la dépendance".
- **TaskDetailScreen — "Interdépendant de"** — section read-only listant les tâches qui dépendent de la tâche courante (arrows ↳ + titre).
- **`DependencyPickerSheet`** — bottom sheet avec champ de recherche ; le titre de la tâche bloquante s'affiche en rouge dans la `MetaRow` si elle n'est pas encore complétée.
- **Badge 🔒 sur `TaskItem`** — icône cadenas affichée dans les indicateurs (collapsed mode) si `task.dependsOnTaskId != null`.
- `TaskDetailUiState` — ajout de `blockingTask: Task?`, `dependingTasks: List<Task>`, `allTasks: List<Task>`, `showDependencyPicker: Boolean`.
- `TaskDetailEvent.SetDependsOn`, `ShowDependencyPicker`, `HideDependencyPicker` — nouveaux événements.
- `TaskDao.observeAnytime()` — observé via `flatMapLatest` + checklist combine dans `loadTask()`.
- `TaskDao.observeDependents(taskId)` — renvoie les tâches dont `dependsOnTaskId = taskId`.
- `TaskDao.setDependsOn(id, dependsOnId, now)` — `UPDATE` ciblé.
- `TaskRepository.observeAll()`, `observeDependents()`, `setDependsOn()` — ajoutés à l'interface.
- `TaskRepositoryImpl.observeAll()`, `observeDependents()`, `setDependsOn()` — implémentés.
- `loadTask()` dans `TaskDetailViewModel` — étendu à un `combine` 4 sources : task, tags, dependingTasks, allTasks, avec `flatMapLatest` sur projectFlow + blockingFlow.

### Modifié

- **Room DB version** : 9 → 10 (ajout colonne `dependsOnTaskId` sur `tasks`, `fallbackToDestructiveMigration`).
- `TaskEntity` — champ `dependsOnTaskId: String? = null` ajouté dans `toDomain()` et `toEntity()`.

---

## [0.9.0] — 2026-03-30 · Upcoming scroll infini · QuickFind date FR/EN · Projects rename

### Ajouté

- **Upcoming — scroll infini** — fenêtre `today − 14j → today + 365j`, liste plate `UpcomingItem` (WeekHeader / MonthHeader / DayHeader / TaskRow / EmptyDay / DaySpacer) calculée dans `recompute()`.
- **Upcoming — mode semaine / mois** — toggle dans le menu 3-dot de la TopBar (pas d'encombrement des actions) ; checkmark sur le mode actif.
- **Upcoming — bouton Today** — `IconButton` toujours visible dans la TopBar → `listState.scrollToItem(todayItemIndex)`.
- **Upcoming — auto-scroll** — `LaunchedEffect(state.isLoading)` → scroll au chargement initial.
- **QuickFind — recherche date naturelle FR + EN** — formats supportés : `dd/MM`, `dd/MM/yyyy`, `semaine N` / `week N`, `d MMM`, `MMM d`, `d MMMM`, `MMMM d` (locales FR + EN avec normalisation des mois français).
- **`DateResultsScreen`** — écran dédié listé via `Screen.DateResults.createRoute(date)` ; affiche toutes les tâches pour une date donnée avec `SwipeableTaskItem`.
- **`DateResultsViewModel`** — charge `taskRepo.searchByDate(date)` + tags.
- `QuickFindOverlay` — `DateShortcutRow` en tête des résultats si une date est parsée (icône calendrier + "Show all tasks on this date").

### Modifié

- **"Kanban" → "Projects"** — label sidebar `AppSidebar` + titre TopBar `KanbanScreen` renommés ; route `Screen.Kanban` conservée.
- `UpcomingViewModel` — entièrement réécrit ; `allTasks` / `allTags` locaux + `recompute()` ; événements `GoToToday` (no-op VM), `ToggleViewMode`.
- `UpcomingScreen` — entièrement réécrit ; `rememberLazyListState` + `rememberCoroutineScope` ; `DropdownMenu` 3-dot.
- `QuickFindViewModel.tryParseDate()` — étendu avec regex numériques + normaliseur FR → EN.
- `AppNavigation` — ajout route `DateResults` avec `navArgument("date")`.
- `AdaptiveAppLayout` — câblage `onDateClick` → `Screen.DateResults`.

---

## [0.8.0] — 2026-03-28 · Swipe gestes · Récurrence exécution · Kanban moves · Cross-section drag

### Ajouté

- **`SwipeableTaskItem`** — composable wrappant `SwipeToDismissBox` (`@ExperimentalMaterial3Api`) :
  - Swipe droit (StartToEnd) → `onToggleComplete`, snap-back automatique.
  - Swipe gauche (EndToStart) → `AlertDialog` de confirmation avant suppression.
  - Désactivé quand `isSelectionMode = true`.
  - Utilisé dans Inbox, Today, Upcoming, Someday, Anytime, DateResults.
- **`AddTaskSheet` — bouton submit** — `IconButton` (Send) à droite de l'icône flag, activé uniquement si le titre n'est pas vide.
- **Kanban — déplacer un projet entre colonnes** — menu `MoreVert` sur chaque `KanbanCard` (board) et `ProjectListRow` (liste) → `DropdownMenu` avec les autres statuts ; event `onStatusChange` propagé jusqu'au `KanbanViewModel`.
- **ProjectDetail — cross-section drag fix** — le `LazyColumn` rend désormais `localItems` (et non `displayItems`) ; les items filtrés sont masqués inline par `return@items` ; la callback de drag n'exige plus `toItem is PdItem.TaskRow`, ce qui permet le passage par-dessus les headers.

### Modifié

- `completeRecurring` câblé dans tous les ViewModels qui gèrent `ToggleComplete` (Today, Inbox, Upcoming, Someday, Anytime, ProjectDetail, TaskDetail).
- `KanbanScreen` — ajout `onStatusChange: (String, ProjectStatus) -> Unit` jusqu'aux feuilles `KanbanCard` et `ProjectListRow`.
- `ProjectDetailScreen` — `visibleTaskIds` / `visibleSectionIds` pour le filtrage inline.

---

## [0.7.0] — 2026-03-27 · QuickFind popup flottant

### Ajouté

- **QuickFind popup flottant** — overlay `Dialog` sur l'écran courant (marges 16 dp h / 52 dp v, coins arrondis, ombre portée).
- Résultats groupés : **Projects**, **Tags** (préfixe `#`), **Tasks** (flag priorité), **On X date**.
- Recherche par date — patterns `d MMM`, `MMM d`, `d MMMM`, etc. (locale EN).
- "Show all →" par section (max 3 résultats en popup) → `QuickFindScreen` pleine page.
- Focus automatique + bouton Cancel / Clear.
- `TaskDao.searchByDate(date: String)`, `TaskRepository.searchByDate(date: LocalDate)`.

### Modifié

- `QuickFindViewModel` — `tagResults`, `dateResults`, `hasMore*`, `parsedDate` ; max 3 par section.
- `AdaptiveAppLayout` — `showQuickFind` géré localement.

---

## [0.6.0] — 2026-03-27 · Priorité, Récurrence, QuickFind, Rappels

### Ajouté

- **Priorité** — flag coloré 🔴/🟠/🔵 sur `TaskItem` + `PriorityPickerSheet` dans `TaskDetailScreen`.
- **Start Date** — `startDate: LocalDate?` sur `Task` + MetaRow + date picker.
- **Récurrence** — `RecurrenceRule` (type, interval, jours, basis, skip weekends) + `RecurrencePickerSheet` + badge `0× done / 0× abandoned`.
- **Reminders** — `reminderAt: LocalDateTime?` + `ReminderPickerSheet` (shortcuts + custom date+heure).
- **Date sur items checklist** — `dueDate: LocalDate?` sur `ChecklistItem`, badge rouge si en retard.
- **QuickFind fonctionnel** — requêtes Room réelles, debounce 200ms, sections Projects/Tasks.
- DB version : 5 → 6.

---

## [0.5.0] — 2026-03-27 · Kanban, filtres et métadonnées

### Ajouté

- **Vue Kanban** — Board (4 colonnes) + List toggle ; cartes avec pie chart, badge tâches, deadline.
- **Tags toujours visibles** dans `TaskItem`.
- **Filtres rapides ProjectDetail** — tags + priorité cumulatifs.
- **Bouton "Add Section +"** dans ProjectDetail.
- **Badge deadline inline** — `X d left / X d overdue / Y days elapsed`.
- **`StatusLogEntity`** — historique des changements de statut projet.
- DB version : 4 → 5.

---

## [0.4.0] — 2026-03-27 · Projets enrichis & Sidebar fonctionnelle

### Ajouté

- **Statut de projet** + auto-statut (DONE si 100% complété).
- **Deadline projet** avec countdown coloré.
- **`ProjectEditSheet`** — édition titre, note, couleur, deadline.
- **Créer projet / folder** depuis la sidebar.
- DB version : 3 → 4.

---

## [0.3.0] — 2026-03-27 · Interactions & Comportements

### Ajouté

- **Section "Completed"** repliable (Today + ProjectDetail).
- **Auto-complétion par checklist** (800 ms délai de transition).
- **Mode sélection multiple** — long press, cercle de sélection, `BackHandler`.
- **Drag-to-reorder** sans handle explicite (long press).
- **Tri automatique Today** — dueDate → reminder → étoilé → sortOrder.

---

## [0.2.0] — 2026-03-26 · TaskItem enrichi + Sidebar v2

### Ajouté

- **TaskItem fold/unfold**, badge checklist, indicateurs collapsed.
- **Drag-to-reorder ProjectDetail** — `sh.calvin.reorderable`.
- **Sidebar v2** — `+` par folder, `+ New Group`, persistance DataStore, badges dual.
- **`SelectionBar`** — Move / Delete / More.

---

## [0.1.0] — 2026-03-26 · Scaffold initial

### Ajouté

- Architecture data / domain / ui, UDF pattern.
- Room avec entités Task, ChecklistItem, Project, Section, Tag, Folder.
- Navigation, layout adaptatif, MockData, thème dark.
- Écrans Today, Inbox, Upcoming, ProjectDetail, TaskDetail, Sidebar v1.
