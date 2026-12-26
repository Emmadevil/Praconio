# Praconio
Ceci est un analyseur de journaux multithread, principalement basé sur la programmation concurrente et les api NIO. C'est un programme qui analyse les journaux d'activité d'une application web avec chaque ligne du fichier representant une activité réalisé par un utilisateur. 

Concrétement l'applicaion permet de :
 - Lire un fichier de journaux.
 - Analyser ses lignes.
 - Détecter les données incorrectes.
 - Traiter les lignes en parallèle.
 - Produire les statistiques sur les utilisateurs et leurs activités.

Le format de base pour un fichier de journaux est : DateHeure|Utilisateur|Action|DuréeEnMillisecondes.

Les actions autorisées sont : LOGIN, SEARCH, PURCHASE, LOGOUT.

Sur les statistiques, le programme : 
 - Affiche le nombre de ligne valide et invalide.
 - Calcule la durée total des ativités de chaque utilisateur.
 - Calcule la durée moyenne des activités pour chaque action.
 - Détermine l'activité la plus longue.
 - Affiche le nombre d'activité par action, classé par ordre décroissant du nombre d'activités, puis par ordre alphabétique de l'action en cas d'égalité. 
