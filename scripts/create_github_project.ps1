<#
.SYNOPSIS
    Crée automatiquement les 11 Labels, les 4 Milestones (Sprints) et les 42 Issues GitHub
    pour le mini-projet IIT "Gestion des stages et du suivi des étudiants".

    Équipe :
      - SSR / MVC / Thymeleaf       : Mahdi Zouari (@mahdizouari)
      - API REST / DTO / CSR        : Youssef Trabelsi (@yousseftrabelsii)
      - Métier / JPA / Docker       : Yassine Guermazi (@YassineGuermazi)

.DESCRIPTION
    Fonctionne selon deux modes :
      1. Via GitHub CLI (`gh`) si installé et connecté (`gh auth login`).
      2. Sans `gh`, directement via l'API REST GitHub en passant `-Token "ghp_..."`.

.EXAMPLE
    .\scripts\create_github_project.ps1 -Repo "YassineGuermazi/gestion-stages" -Mahdi "mahdizouari" -Youssef "yousseftrabelsii" -Yassine "YassineGuermazi"

.EXAMPLE
    .\scripts\create_github_project.ps1 -Repo "YassineGuermazi/gestion-stages" -Token "ghp_xxxx" -Mahdi "mahdizouari" -Youssef "yousseftrabelsii" -Yassine "YassineGuermazi"
#>

param(
    [Parameter(Mandatory = $true)]
    [string]$Repo,                       # Ex: "YassineGuermazi/gestion-stages"
    [Alias("E1")] [string]$Mahdi   = "mahdizouari",      # Pseudo GitHub de Mahdi Zouari (SSR)
    [Alias("E2")] [string]$Youssef = "yousseftrabelsii", # Pseudo GitHub de Youssef Trabelsi (REST/CSR)
    [Alias("E3")] [string]$Yassine = "YassineGuermazi",  # Pseudo GitHub de Yassine Guermazi (Core/Docker)
    [string]$Token = ""                  # Optionnel : GitHub PAT si `gh` n'est pas installé
)

$ErrorActionPreference = "Stop"

$hasGh = $null -ne (Get-Command gh -ErrorAction SilentlyContinue)
$useRestApi = -not [string]::IsNullOrWhiteSpace($Token)

if (-not $hasGh -and -not $useRestApi) {
    Write-Error @"
GitHub CLI ('gh') n'est pas installé et aucun paramètre -Token n'a été fourni.
Choisissez l'une des deux options :
  Option A : winget install --id GitHub.cli   puis   gh auth login
  Option B : Relancez avec -Token "ghp_VOTRE_PERSONAL_ACCESS_TOKEN" (scope 'repo')
"@
    exit 1
}

$apiHeaders = @{}
if ($useRestApi) {
    $apiHeaders = @{
        "Authorization"        = "Bearer $Token"
        "Accept"               = "application/vnd.github+json"
        "X-GitHub-Api-Version" = "2022-11-28"
    }
    Write-Host "Mode détecté : API REST GitHub (via Token)" -ForegroundColor Yellow
} else {
    Write-Host "Mode détecté : GitHub CLI (gh)" -ForegroundColor Yellow
}

function Invoke-GitHubRest {
    param(
        [string]$Method,
        [string]$Endpoint,
        [hashtable]$Body = $null
    )
    $uri = "https://api.github.com/$Endpoint"
    if ($null -ne $Body) {
        $json = $Body | ConvertTo-Json -Depth 5
        $bytes = [System.Text.Encoding]::UTF8.GetBytes($json)
        return Invoke-RestMethod -Method $Method -Uri $uri -Headers $apiHeaders -Body $bytes -ContentType "application/json; charset=utf-8"
    } else {
        return Invoke-RestMethod -Method $Method -Uri $uri -Headers $apiHeaders
    }
}

Write-Host "`n=== 1. Création des 11 Labels sur $Repo ===" -ForegroundColor Cyan
$labels = @(
    @{ name="mahdi-zouari-ssr";             color="1D76DB"; desc="Mahdi Zouari (@mahdizouari) : SSR, Thymeleaf et contrôleurs MVC" },
    @{ name="youssef-trabelsi-rest-csr";    color="7057FF"; desc="Youssef Trabelsi (@yousseftrabelsii) : API REST, DTO et interface CSR" },
    @{ name="yassine-guermazi-core-docker"; color="0E8A16"; desc="Yassine Guermazi (@YassineGuermazi) : Entités JPA, Services, Repositories et Docker" },
    @{ name="setup";                  color="BFD4F2"; desc="Initialisation et configuration du projet" },
    @{ name="security";               color="B60205"; desc="Sécurité Spring Security (JWT, CSRF, RBAC, BCrypt, Guards)" },
    @{ name="feature";                color="0075CA"; desc="Nouvelle fonctionnalité métier ou technique" },
    @{ name="test";                   color="FBCA04"; desc="Tests unitaires, persistance et intégration" },
    @{ name="docker";                 color="0052CC"; desc="Conteneurisation Docker et Docker Compose" },
    @{ name="uml-docs";               color="D4C5F9"; desc="Diagrammes UML, rapport et vidéo" },
    @{ name="priority:high";          color="D93F0B"; desc="Priorité haute (chemin critique)" },
    @{ name="priority:medium";        color="FBCA04"; desc="Priorité moyenne" }
)

foreach ($l in $labels) {
    if ($useRestApi) {
        try {
            Invoke-GitHubRest -Method "POST" -Endpoint "repos/$Repo/labels" -Body @{
                name        = $l.name
                color       = $l.color
                description = $l.desc
            } | Out-Null
            Write-Host "  [OK] Label créé : $($l.name)"
        } catch {
            Write-Host "  [SKIP] Label déjà existant : $($l.name)" -ForegroundColor DarkGray
        }
    } else {
        gh label create $l.name --repo $Repo --color $l.color --description $l.desc --force | Out-Null
        Write-Host "  [OK] Label : $($l.name)"
    }
}

Write-Host "`n=== 2. Création des 4 Milestones (Sprints - Approche 1 par couches) ===" -ForegroundColor Cyan
$milestones = @(
    @{ title="Sprint 1 : Socle, PostgreSQL & Couche Métier / Persistance"; desc="Initialisation Spring Boot (Maven), Docker PostgreSQL, 9 entités JPA (8 métier + Utilisateur), repositories, tous les services métier, socle Spring Security 6 (RBAC, BCrypt, double SecurityFilterChain), DataInitializer et tests @DataJpaTest/unitaires." },
    @{ title="Sprint 2 : API REST & Interface CSR (Angular)";              desc="CORS, GlobalRestExceptionHandler, Swagger/OpenAPI, tous les contrôleurs REST/DTO/Mappers, authentification JWT + Guards/Interceptor Angular, application Angular complète (Admin, Enseignant, Étudiant), tests MockMvc REST et collection Postman." },
    @{ title="Sprint 3 : Interface Web SSR (Spring MVC & Thymeleaf)";      desc="Layout/fragments Thymeleaf Bootstrap 5, gestion erreurs MVC (400/403/404/500), Login SSR + protection CSRF + sec:authorize, vues et contrôleurs MVC complets (Admin, Enseignant, Étudiant) et tests MockMvc MVC." },
    @{ title="Sprint 4 : Docker Production, UML, Rapport & Vidéo";         desc="Dockerfiles multi-stage (Spring Boot + Angular Nginx), docker-compose.yml prod, polish CSR Docker, diagrammes UML commentés, rapport 15-20p, release v1.0.0 et vidéo." }
)

$milestoneNumbers = @{}

if ($useRestApi) {
    $existing = Invoke-GitHubRest -Method "GET" -Endpoint "repos/$Repo/milestones?state=all"
    foreach ($em in $existing) {
        $milestoneNumbers[$em.title] = $em.number
    }
    foreach ($m in $milestones) {
        if ($milestoneNumbers.ContainsKey($m.title)) {
            Write-Host "  [SKIP] Milestone déjà existant : $($m.title)" -ForegroundColor DarkGray
        } else {
            $created = Invoke-GitHubRest -Method "POST" -Endpoint "repos/$Repo/milestones" -Body @{
                title       = $m.title
                description = $m.desc
                state       = "open"
            }
            $milestoneNumbers[$m.title] = $created.number
            Write-Host "  [OK] Milestone créé : $($m.title)"
        }
    }
} else {
    foreach ($m in $milestones) {
        try {
            gh api "repos/$Repo/milestones" -f title="$($m.title)" -f description="$($m.desc)" -f state="open" | Out-Null
            Write-Host "  [OK] Milestone : $($m.title)"
        } catch {
            Write-Host "  [SKIP] Milestone peut-être déjà existant : $($m.title)" -ForegroundColor DarkGray
        }
    }
}

function New-ProjectIssue {
    param(
        [string]$Title,
        [string]$Milestone,
        [string]$MemberName,
        [string]$OwnerRole,
        [string[]]$IssueLabels,
        [string]$Branch,
        [string]$Deps,
        [string[]]$Criteria
    )

    $criteriaMd = ($Criteria | ForEach-Object { "- [ ] $_" }) -join "`n"
    $body = @"
## Contexte & Périmètre
- **Responsable** : $MemberName — $OwnerRole
- **Branche Git recommandée** : ``$Branch``
- **Dépendances** : $Deps

## Critères d'acceptation (DoD)
$criteriaMd
- [ ] Pull Request ouverte vers ``develop`` avec revue de code validée par un autre membre
"@

    $assignee = switch ($OwnerRole) {
        "SSR & Interface Web"          { $Mahdi }
        "API REST & CSR"               { $Youssef }
        "Métier, Persistance & Docker" { $Yassine }
        default                     { "" }
    }

    if ($useRestApi) {
        $payload = @{
            title     = $Title
            body      = $body
            labels    = $IssueLabels
            milestone = $milestoneNumbers[$Milestone]
        }
        if (-not [string]::IsNullOrWhiteSpace($assignee)) {
            $payload["assignees"] = @($assignee)
        }
        Invoke-GitHubRest -Method "POST" -Endpoint "repos/$Repo/issues" -Body $payload | Out-Null
    } else {
        $argsList = @(
            "issue", "create",
            "--repo", $Repo,
            "--title", $Title,
            "--milestone", $Milestone,
            "--body", $body
        )
        foreach ($lbl in $IssueLabels) {
            $argsList += @("--label", $lbl)
        }
        if (-not [string]::IsNullOrWhiteSpace($assignee)) {
            $argsList += @("--assignee", $assignee)
        }
        & gh @argsList | Out-Null
    }

    Write-Host "  [OK] $Title ($MemberName)"
}

Write-Host "`n=== 3. Création des 42 Issues GitHub (14 par membre) ===" -ForegroundColor Cyan
$s1 = "Sprint 1 : Socle, PostgreSQL & Couche Métier / Persistance"
$s2 = "Sprint 2 : API REST & Interface CSR (Angular)"
$s3 = "Sprint 3 : Interface Web SSR (Spring MVC & Thymeleaf)"
$s4 = "Sprint 4 : Docker Production, UML, Rapport & Vidéo"

# ---------------- LOT 1 (#1 - #9) ----------------

New-ProjectIssue -Title "[S1] Initialiser le dépôt GitHub, le projet Spring Boot (Maven) et les packages" `
    -Milestone $s1 -MemberName "Yassine Guermazi" -OwnerRole "Métier, Persistance & Docker" -IssueLabels @("yassine-guermazi-core-docker","setup","priority:high") `
    -Branch "setup/s1-init-project" -Deps "Aucune" `
    -Criteria @(
        "Projet Spring Boot (Maven, Java 21) configuré avec Web, Data JPA, Security, Thymeleaf (thymeleaf-extras-springsecurity6), Validation, OpenAPI, H2 et driver PostgreSQL",
        "Arborescence des packages séparée par couche (entity, repository, service, security, security.jwt, dto, mapper, controller.mvc, controller.api, exception, config)",
        "Branches main et develop initialisées + .gitignore et templates GitHub ajoutés"
    )

New-ProjectIssue -Title "[S1] Configurer Docker Compose de dev (PostgreSQL) et les profils Spring (dev/docker)" `
    -Milestone $s1 -MemberName "Yassine Guermazi" -OwnerRole "Métier, Persistance & Docker" -IssueLabels @("yassine-guermazi-core-docker","docker","priority:high") `
    -Branch "feature/s1-docker-db-config" -Deps "#1" `
    -Criteria @(
        "docker-compose.yml démarre la base de données (PostgreSQL) avec volume persistant",
        "application.yml configuré avec profils dev et docker",
        "Spring Boot se connecte à la base sans erreur au démarrage"
    )

New-ProjectIssue -Title "[S1] Modéliser les entités JPA, relations, repositories et interfaces Services squelettes" `
    -Milestone $s1 -MemberName "Yassine Guermazi" -OwnerRole "Métier, Persistance & Docker" -IssueLabels @("yassine-guermazi-core-docker","feature","priority:high") `
    -Branch "feature/s1-jpa-entities-repos" -Deps "#2" `
    -Criteria @(
        "Les 8 entités JPA (Etudiant, Enseignant, Entreprise, Stage, EtapeProgression, ReunionSuivi, Observation, Livrable) et leurs enums sont créées",
        "Les JpaRepository correspondants sont créés",
        "Les interfaces *Service squelettes sont poussées pour débloquer Mahdi et Youssef",
        "Un DataInitializer insère un jeu de données minimal au démarrage"
    )

New-ProjectIssue -Title "[S3] Créer le layout Thymeleaf global, les fragments réutilisables et la navigation" `
    -Milestone $s3 -MemberName "Mahdi Zouari" -OwnerRole "SSR & Interface Web" -IssueLabels @("mahdi-zouari-ssr","feature","priority:high") `
    -Branch "feature/s3-thymeleaf-layout" -Deps "#1" `
    -Criteria @(
        "Fragments header, navbar, sidebar, footer et alerts créés dans templates/fragments/",
        "Page d'accueil / présentant l'accès aux 3 espaces (Administrateur, Enseignant, Étudiant)",
        "Design cohérent avec Bootstrap 5 (ou CSS dédié) dans static/"
    )

New-ProjectIssue -Title "[S3] Mettre en place la gestion globale des erreurs SSR et les pages d'erreur" `
    -Milestone $s3 -MemberName "Mahdi Zouari" -OwnerRole "SSR & Interface Web" -IssueLabels @("mahdi-zouari-ssr","feature","priority:medium") `
    -Branch "feature/s3-ssr-error-handling" -Deps "#4" `
    -Criteria @(
        "ControllerAdvice dédié aux vues MVC implémenté",
        "Pages 404.html, 400.html et 500.html stylisées avec lien retour",
        "Gestion standardisée des messages flash (succès/erreur) via RedirectAttributes"
    )

New-ProjectIssue -Title "[S4] Rédiger le Chapitre 1 du rapport (Cahier des charges) et le diagramme Use Case" `
    -Milestone $s4 -MemberName "Mahdi Zouari" -OwnerRole "SSR & Interface Web" -IssueLabels @("mahdi-zouari-ssr","uml-docs","priority:medium") `
    -Branch "docs/s4-rapport-ch1-usecase" -Deps "Aucune" `
    -Criteria @(
        "Contexte, objectifs, 3 acteurs, exigences fonctionnelles et non fonctionnelles rédigés",
        "Diagramme de cas d'utilisation UML généré et accompagné de son commentaire justificatif"
    )

New-ProjectIssue -Title "[S2] Configurer l'API REST : CORS, GlobalRestExceptionHandler, Swagger/OpenAPI" `
    -Milestone $s2 -MemberName "Youssef Trabelsi" -OwnerRole "API REST & CSR" -IssueLabels @("youssef-trabelsi-rest-csr","setup","priority:high") `
    -Branch "feature/s2-rest-contracts-swagger" -Deps "#3" `
    -Criteria @(
        "RestControllerAdvice retournant un format ApiError unifié (400 validation, 404, 409, 500)",
        "Configuration CORS autorisant les appels depuis le frontend CSR",
        "Swagger UI accessible sur /swagger-ui.html"
    )

New-ProjectIssue -Title "[S2] Initialiser le projet frontend CSR Angular, le routage et le client HTTP" `
    -Milestone $s2 -MemberName "Youssef Trabelsi" -OwnerRole "API REST & CSR" -IssueLabels @("youssef-trabelsi-rest-csr","setup","priority:high") `
    -Branch "feature/s2-csr-angular-setup" -Deps "#1, #7" `
    -Criteria @(
        "Projet CSR initialisé dans frontend-csr/ (Angular)",
        "Navigation configurée entre les espaces Admin, Enseignant et Étudiant",
        "Client HTTP centralisé (baseURL + gestion des erreurs) vérifié sur un endpoint test"
    )

New-ProjectIssue -Title "[S4] Rédiger le Chapitre 2 (Architecture logicielle) et le diagramme de paquetages UML" `
    -Milestone $s4 -MemberName "Youssef Trabelsi" -OwnerRole "API REST & CSR" -IssueLabels @("youssef-trabelsi-rest-csr","uml-docs","priority:medium") `
    -Branch "docs/s4-rapport-ch2-packages" -Deps "#1" `
    -Criteria @(
        "Style architectural en couches et cohabitation SSR/CSR justifiés",
        "Découpage logique et physique détaillé",
        "Diagramme de paquetages UML produit et accompagné d'un commentaire explicatif"
    )

# ---------------- LOT 2 (#10 - #18) ----------------

New-ProjectIssue -Title "[S1] Implémenter les services métier CRUD (Étudiants, Enseignants, Entreprises)" `
    -Milestone $s1 -MemberName "Yassine Guermazi" -OwnerRole "Métier, Persistance & Docker" -IssueLabels @("yassine-guermazi-core-docker","feature","priority:high") `
    -Branch "feature/s1-service-admin-crud" -Deps "#3" `
    -Criteria @(
        "Services CRUD complets pour Etudiant, Enseignant et Entreprise",
        "Vérification d'unicité (matricule, email) avec exceptions métier dédiées",
        "Protection contre la suppression d'une entité liée à un stage actif"
    )

New-ProjectIssue -Title "[S1] Implémenter le service métier de gestion des stages et d'affectation" `
    -Milestone $s1 -MemberName "Yassine Guermazi" -OwnerRole "Métier, Persistance & Docker" -IssueLabels @("yassine-guermazi-core-docker","feature","priority:high") `
    -Branch "feature/s1-service-affectation" -Deps "#10" `
    -Criteria @(
        "Création/modification d'un stage (étudiant, entreprise, sujet, dates)",
        "Affectation et réaffectation d'un enseignant encadrant à un étudiant/stage",
        "Validation métier empêchant deux stages actifs simultanés pour un même étudiant"
    )

New-ProjectIssue -Title "[S1] Implémenter les requêtes JPA et le service de statistiques des stages" `
    -Milestone $s1 -MemberName "Yassine Guermazi" -OwnerRole "Métier, Persistance & Docker" -IssueLabels @("yassine-guermazi-core-docker","feature","priority:medium") `
    -Branch "feature/s1-service-statistiques" -Deps "#11" `
    -Criteria @(
        "Requêtes agrégées : totaux globaux, stages par statut, stages par entreprise, charge par enseignant",
        "Calcul de la progression moyenne globale des stages"
    )

New-ProjectIssue -Title "[S3] Développer les vues Thymeleaf & MVC : CRUD Étudiants et Enseignants" `
    -Milestone $s3 -MemberName "Mahdi Zouari" -OwnerRole "SSR & Interface Web" -IssueLabels @("mahdi-zouari-ssr","feature","priority:high") `
    -Branch "feature/s3-ssr-etudiants-enseignants" -Deps "#4, #5, #10" `
    -Criteria @(
        "Pages liste, recherche, ajout, modification et suppression pour /admin/etudiants et /admin/enseignants",
        "Validation @Valid + BindingResult affichant les erreurs par champ"
    )

New-ProjectIssue -Title "[S3] Développer les vues Thymeleaf & MVC : CRUD Entreprises d'accueil" `
    -Milestone $s3 -MemberName "Mahdi Zouari" -OwnerRole "SSR & Interface Web" -IssueLabels @("mahdi-zouari-ssr","feature","priority:high") `
    -Branch "feature/s3-ssr-entreprises" -Deps "#4, #5, #10" `
    -Criteria @(
        "Pages liste, détail, ajout, modification et suppression pour /admin/entreprises",
        "Validation des formulaires et alertes flash fonctionnelles"
    )

New-ProjectIssue -Title "[S3] Développer les vues Thymeleaf & MVC : Affectations et Dashboard Statistiques" `
    -Milestone $s3 -MemberName "Mahdi Zouari" -OwnerRole "SSR & Interface Web" -IssueLabels @("mahdi-zouari-ssr","feature","priority:high") `
    -Branch "feature/s3-ssr-affectation-stats" -Deps "#4, #11, #12" `
    -Criteria @(
        "Interface SSR de création de stage et d'affectation enseignant-étudiant sur /admin/stages",
        "Page /admin/statistiques affichant les indicateurs KPI et répartitions"
    )

New-ProjectIssue -Title "[S2] Développer les endpoints REST, DTO et Mappers CRUD Admin" `
    -Milestone $s2 -MemberName "Youssef Trabelsi" -OwnerRole "API REST & CSR" -IssueLabels @("youssef-trabelsi-rest-csr","feature","priority:high") `
    -Branch "feature/s2-rest-admin-crud" -Deps "#7, #10" `
    -Criteria @(
        "Endpoints /api/etudiants, /api/enseignants et /api/entreprises complets",
        "DTO de requête/réponse découplés des entités + validation @Valid",
        "Codes HTTP 200, 201, 204, 400, 404 respectés et documentés dans Swagger"
    )

New-ProjectIssue -Title "[S2] Développer les endpoints REST & DTO : Stages, Affectations et Statistiques" `
    -Milestone $s2 -MemberName "Youssef Trabelsi" -OwnerRole "API REST & CSR" -IssueLabels @("youssef-trabelsi-rest-csr","feature","priority:high") `
    -Branch "feature/s2-rest-stages-stats" -Deps "#7, #11, #12" `
    -Criteria @(
        "Endpoints /api/stages et /api/stages/{id}/affecter opérationnels",
        "Endpoint GET /api/statistiques exposant StatistiquesDTO"
    )

New-ProjectIssue -Title "[S2] Développer les pages CSR Angular du module Administrateur pédagogique" `
    -Milestone $s2 -MemberName "Youssef Trabelsi" -OwnerRole "API REST & CSR" -IssueLabels @("youssef-trabelsi-rest-csr","feature","priority:high") `
    -Branch "feature/s2-csr-admin-module" -Deps "#8, #16, #17" `
    -Criteria @(
        "Vues CSR CRUD Étudiants, Enseignants et Entreprises connectées à l'API REST",
        "Écran d'affectation Enseignant-Étudiant et Dashboard Statistiques opérationnels"
    )

# ---------------- LOT 3 (#19 - #30) ----------------

New-ProjectIssue -Title "[S1] Implémenter le service métier Enseignant : étudiants affectés et réunions de suivi" `
    -Milestone $s1 -MemberName "Yassine Guermazi" -OwnerRole "Métier, Persistance & Docker" -IssueLabels @("yassine-guermazi-core-docker","feature","priority:high") `
    -Branch "feature/s1-service-reunions" -Deps "#11" `
    -Criteria @(
        "Récupération des stages/étudiants affectés à un enseignant",
        "CRUD des réunions de suivi (date, lieu/lien, ordre du jour, compte-rendu, statut)"
    )

New-ProjectIssue -Title "[S1] Implémenter le service métier : observations et validation des étapes de progression" `
    -Milestone $s1 -MemberName "Yassine Guermazi" -OwnerRole "Métier, Persistance & Docker" -IssueLabels @("yassine-guermazi-core-docker","feature","priority:high") `
    -Branch "feature/s1-service-observations-validation" -Deps "#19" `
    -Criteria @(
        "Création et consultation des observations et recommandations par stage",
        "Validation ou renvoi à correction d'une étape de progression",
        "Recalcul automatique de stage.progressionGlobale lors des validations"
    )

New-ProjectIssue -Title "[S1] Implémenter le service métier Étudiant : stage, avancement et livrables" `
    -Milestone $s1 -MemberName "Yassine Guermazi" -OwnerRole "Métier, Persistance & Docker" -IssueLabels @("yassine-guermazi-core-docker","feature","priority:high") `
    -Branch "feature/s1-service-etudiant-suivi" -Deps "#20" `
    -Criteria @(
        "Consultation complète du stage d'un étudiant",
        "Déclaration d'avancement (pourcentage 0-100 + description + soumission d'étape)",
        "Ajout, consultation et suppression des informations/liens de livrables"
    )

New-ProjectIssue -Title "[S1] Enrichir le jeu de données réaliste (DataInitializer) et règles d'intégrité" `
    -Milestone $s1 -MemberName "Yassine Guermazi" -OwnerRole "Métier, Persistance & Docker" -IssueLabels @("yassine-guermazi-core-docker","feature","priority:medium") `
    -Branch "feature/s1-data-integrity" -Deps "#21" `
    -Criteria @(
        "Jeu de données complet couvrant plusieurs stages, étapes, réunions, observations et livrables",
        "Idempotence du DataInitializer vérifiée sur plusieurs redémarrages"
    )

New-ProjectIssue -Title "[S3] Développer les vues Thymeleaf & MVC Enseignant : étudiants affectés et détail suivi" `
    -Milestone $s3 -MemberName "Mahdi Zouari" -OwnerRole "SSR & Interface Web" -IssueLabels @("mahdi-zouari-ssr","feature","priority:high") `
    -Branch "feature/s3-ssr-enseignant-etudiants" -Deps "#4, #19" `
    -Criteria @(
        "Liste des étudiants affectés à l'enseignant avec barre de progression",
        "Page détail du suivi d'un stage regroupant étapes, réunions, livrables et observations"
    )

New-ProjectIssue -Title "[S3] Développer les vues Thymeleaf & MVC Enseignant : réunions, observations et validations" `
    -Milestone $s3 -MemberName "Mahdi Zouari" -OwnerRole "SSR & Interface Web" -IssueLabels @("mahdi-zouari-ssr","feature","priority:high") `
    -Branch "feature/s3-ssr-enseignant-actions" -Deps "#20, #23" `
    -Criteria @(
        "Formulaires SSR de planification/édition des réunions et ajout d'observations",
        "Actions de validation / demande de correction des étapes avec rafraîchissement de la progression"
    )

New-ProjectIssue -Title "[S3] Développer les vues Thymeleaf & MVC Étudiant : fiche stage et observations" `
    -Milestone $s3 -MemberName "Mahdi Zouari" -OwnerRole "SSR & Interface Web" -IssueLabels @("mahdi-zouari-ssr","feature","priority:high") `
    -Branch "feature/s3-ssr-etudiant-stage" -Deps "#4, #21" `
    -Criteria @(
        "Page /etudiant/{id}/stage présentant entreprise, encadrant, dates, progression et réunions",
        "Section dédiée aux observations et recommandations de l'encadrant"
    )

New-ProjectIssue -Title "[S3] Développer les vues Thymeleaf & MVC Étudiant : avancement et dépôt de livrables" `
    -Milestone $s3 -MemberName "Mahdi Zouari" -OwnerRole "SSR & Interface Web" -IssueLabels @("mahdi-zouari-ssr","feature","priority:high") `
    -Branch "feature/s3-ssr-etudiant-avancement-livrables" -Deps "#21, #25" `
    -Criteria @(
        "Formulaire de déclaration d'avancement sur les étapes du stage",
        "Formulaire de dépôt d'informations/liens vers livrables avec validation URL et liste des dépôts"
    )

New-ProjectIssue -Title "[S2] Développer les endpoints REST & DTO Enseignant (suivi, réunions, observations, validation)" `
    -Milestone $s2 -MemberName "Youssef Trabelsi" -OwnerRole "API REST & CSR" -IssueLabels @("youssef-trabelsi-rest-csr","feature","priority:high") `
    -Branch "feature/s2-rest-enseignant" -Deps "#7, #19, #20" `
    -Criteria @(
        "Endpoints /api/enseignants/{id}/stages, /api/stages/{id}/reunions, /api/stages/{id}/observations, /api/etapes/{id}/valider",
        "DTO dédiés, validations et documentation Swagger complets"
    )

New-ProjectIssue -Title "[S2] Développer les endpoints REST & DTO Étudiant (stage, avancement, livrables)" `
    -Milestone $s2 -MemberName "Youssef Trabelsi" -OwnerRole "API REST & CSR" -IssueLabels @("youssef-trabelsi-rest-csr","feature","priority:high") `
    -Branch "feature/s2-rest-etudiant" -Deps "#7, #21" `
    -Criteria @(
        "Endpoints /api/etudiants/{id}/stage, /api/etapes/{id}/avancement et /api/stages/{id}/livrables",
        "Gestion propre des erreurs métier (400/404) vérifiée via Swagger"
    )

New-ProjectIssue -Title "[S2] Développer l'interface CSR Angular Enseignant (étudiants, réunions, observations, validations)" `
    -Milestone $s2 -MemberName "Youssef Trabelsi" -OwnerRole "API REST & CSR" -IssueLabels @("youssef-trabelsi-rest-csr","feature","priority:high") `
    -Branch "feature/s2-csr-enseignant" -Deps "#8, #27" `
    -Criteria @(
        "Tableau de bord Enseignant CSR listant les stagiaires affectés",
        "Gestion dynamique des réunions, observations et validation d'étapes via appels HTTP"
    )

New-ProjectIssue -Title "[S2] Développer l'interface CSR Angular Étudiant (stage, avancement, livrables, observations)" `
    -Milestone $s2 -MemberName "Youssef Trabelsi" -OwnerRole "API REST & CSR" -IssueLabels @("youssef-trabelsi-rest-csr","feature","priority:high") `
    -Branch "feature/s2-csr-etudiant" -Deps "#8, #28" `
    -Criteria @(
        "Espace Étudiant CSR affichant les informations du stage et les observations encadrant",
        "Formulaires interactifs de déclaration d'avancement et de dépôt de livrables"
    )

# ---------------- LOT 4 (#31 - #42) ----------------

New-ProjectIssue -Title "[S1] Écrire les tests de persistance (@DataJpaTest) et tests unitaires des services" `
    -Milestone $s1 -MemberName "Yassine Guermazi" -OwnerRole "Métier, Persistance & Docker" -IssueLabels @("yassine-guermazi-core-docker","test","priority:high") `
    -Branch "feature/s1-tests-persistence-services" -Deps "#22, #40" `
    -Criteria @(
        "Tests @DataJpaTest sur les relations JPA et requêtes statistiques",
        "Tests unitaires des règles métier critiques (affectation, calcul progression, validation)",
        "mvn test passe à 100 %"
    )

New-ProjectIssue -Title "[S4] Finaliser Docker (Dockerfile multi-stage, docker-compose.yml prod & README)" `
    -Milestone $s4 -MemberName "Yassine Guermazi" -OwnerRole "Métier, Persistance & Docker" -IssueLabels @("yassine-guermazi-core-docker","docker","priority:high") `
    -Branch "feature/s4-docker-final" -Deps "#30, #31, #37" `
    -Criteria @(
        "Dockerfile multi-stage optimisé pour Spring Boot + Dockerfile Nginx pour Angular CSR",
        "docker compose up --build démarre db (healthcheck), backend et frontend sans erreur",
        "Procédure complète d'installation documentée dans README.md"
    )

New-ProjectIssue -Title "[S4] Produire UML Persistance/Métier & Déploiement + rédiger Chapitre 6 (Tests & Déploiement)" `
    -Milestone $s4 -MemberName "Yassine Guermazi" -OwnerRole "Métier, Persistance & Docker" -IssueLabels @("yassine-guermazi-core-docker","uml-docs","priority:high") `
    -Branch "docs/s4-uml-rapport-ch6" -Deps "#31, #32" `
    -Criteria @(
        "Diagramme de classes couches Persistance/Métier et Diagramme de déploiement Docker commentés",
        "Chapitre 6 complet : stratégie de tests, résultats, configuration Docker et guide d'installation"
    )

New-ProjectIssue -Title "[S2] Écrire les tests d'intégration API REST (MockMvc) et collection Postman" `
    -Milestone $s2 -MemberName "Youssef Trabelsi" -OwnerRole "API REST & CSR" -IssueLabels @("youssef-trabelsi-rest-csr","test","priority:high") `
    -Branch "feature/s2-tests-rest-api" -Deps "#16, #17, #27, #28, #41" `
    -Criteria @(
        "Tests MockMvc sur les endpoints clés (cas nominaux 200/201 + JWT 401/403 + erreurs 400/404)",
        "Collection Postman exportée dans docs/postman_collection.json avec Bearer auth"
    )

New-ProjectIssue -Title "[S4] Produire UML couche REST/DTO & Séquence CSR + rédiger Chapitre 4 (REST/CSR)" `
    -Milestone $s4 -MemberName "Youssef Trabelsi" -OwnerRole "API REST & CSR" -IssueLabels @("youssef-trabelsi-rest-csr","uml-docs","priority:high") `
    -Branch "docs/s4-uml-rapport-ch4-rest" -Deps "#30, #34" `
    -Criteria @(
        "Diagramme de classes couche REST/DTO et Diagramme de séquence d'un scénario CSR commentés",
        "Chapitre 4 (partie endpoints REST, DTO, validation et gestion des erreurs JSON) rédigé"
    )

New-ProjectIssue -Title "[S4] Polir l'interface CSR Angular, vérifier le fonctionnement sous Docker et préparer la démo" `
    -Milestone $s4 -MemberName "Youssef Trabelsi" -OwnerRole "API REST & CSR" -IssueLabels @("youssef-trabelsi-rest-csr","feature","priority:medium") `
    -Branch "feature/s4-polish-csr-demo" -Deps "#32" `
    -Criteria @(
        "Aucune erreur console navigateur ni problème CORS en environnement Docker",
        "UI responsive et captures d'écran propres générées pour le rapport"
    )

New-ProjectIssue -Title "[S3] Écrire les tests contrôleurs MVC (MockMvc) et polir l'interface SSR Thymeleaf" `
    -Milestone $s3 -MemberName "Mahdi Zouari" -OwnerRole "SSR & Interface Web" -IssueLabels @("mahdi-zouari-ssr","test","priority:high") `
    -Branch "feature/s3-tests-polish-ssr" -Deps "#13, #14, #15, #24, #26, #42" `
    -Criteria @(
        "Tests MockMvc (@WithMockUser, csrf()) vérifiant les routes MVC, noms de vues, attributs de modèle, validations formulaires et rejet 403 sans CSRF",
        "Harmonisation visuelle et navigation vérifiée sur toutes les pages Thymeleaf"
    )

New-ProjectIssue -Title "[S4] Produire UML couche MVC & Séquence SSR + rédiger Chapitres 4 (SSR) et 5 (GitHub)" `
    -Milestone $s4 -MemberName "Mahdi Zouari" -OwnerRole "SSR & Interface Web" -IssueLabels @("mahdi-zouari-ssr","uml-docs","priority:high") `
    -Branch "docs/s4-uml-rapport-ch4-ch5" -Deps "#26, #37" `
    -Criteria @(
        "Diagramme de classes couche MVC et Diagramme de séquence d'un scénario SSR commentés",
        "Chapitre 4 (partie SSR) et Chapitre 5 (organisation GitHub, branches, PR, résolution de conflit) rédigés"
    )

New-ProjectIssue -Title "[S4] Assembler le rapport final (15-20 pages), créer la release v1.0.0 et tourner la vidéo" `
    -Milestone $s4 -MemberName "Mahdi Zouari (+ Youssef & Yassine)" -OwnerRole "SSR & Interface Web" -IssueLabels @("mahdi-zouari-ssr","uml-docs","priority:high") `
    -Branch "docs/s4-final-delivery" -Deps "#6, #9, #33, #35, #36, #38" `
    -Criteria @(
        "Rapport PDF finalisé (15-20 pages hors annexes) avec tous les diagrammes commentés",
        "PR finale develop -> main mergée et tag Git v1.0.0 publié",
        "Vidéo de présentation (6-8 min) enregistrée à trois et vérifiée"
    )


New-ProjectIssue -Title "[S1] Implémenter le socle Spring Security : utilisateurs, rôles RBAC, BCrypt et double SecurityFilterChain" `
    -Milestone $s1 -MemberName "Yassine Guermazi" -OwnerRole "Métier, Persistance & Docker" -IssueLabels @("yassine-guermazi-core-docker","security","priority:high") `
    -Branch "feature/s1-security-core-rbac" -Deps "#3" `
    -Criteria @(
        "Entité Utilisateur + Role (ADMIN/ENSEIGNANT/ETUDIANT) et mots de passe hachés avec BCrypt",
        "Double SecurityFilterChain : @Order(1) /api/** stateless sans CSRF (401/403 JSON) et @Order(2) /** session + CSRF activé",
        "Règles RBAC par URL/@PreAuthorize et comptes de démonstration dans DataInitializer"
    )

New-ProjectIssue -Title "[S2] Implémenter l'authentification JWT (API REST) et les Guards/Interceptor Angular" `
    -Milestone $s2 -MemberName "Youssef Trabelsi" -OwnerRole "API REST & CSR" -IssueLabels @("youssef-trabelsi-rest-csr","security","priority:high") `
    -Branch "feature/s2-security-jwt-angular" -Deps "#7, #8, #40" `
    -Criteria @(
        "JwtService (HMAC-SHA256), JwtAuthenticationFilter, /api/auth/login, /api/auth/me et schéma BearerAuth Swagger",
        "Angular AuthService, jwtInterceptor (Bearer + gestion 401/403), authGuard, roleGuard et LoginComponent",
        "Accès API REST non authentifié/non autorisé retourne 401/403 JSON ApiError"
    )

New-ProjectIssue -Title "[S3] Implémenter la sécurité SSR : pages Login/403, protection CSRF Thymeleaf et affichage par rôle" `
    -Milestone $s3 -MemberName "Mahdi Zouari" -OwnerRole "SSR & Interface Web" -IssueLabels @("mahdi-zouari-ssr","security","priority:high") `
    -Branch "feature/s3-security-ssr-csrf-login" -Deps "#4, #5, #40" `
    -Criteria @(
        "Pages Bootstrap 5 auth/login.html et error/403.html + redirection par rôle après connexion",
        "Protection CSRF active sur tous les formulaires POST SSR (y compris POST /logout)",
        "Navigation dynamique via sec:authorize (thymeleaf-extras-springsecurity6) et protection anti-IDOR"
    )

Write-Host "`nTerminé ! 11 labels, 4 milestones et 42 issues ont été créés sur $Repo." -ForegroundColor Green
