# `.agents/` — Détection automatique de l'équipe & Configuration Agent

Ce dossier permet à **Antigravity** (et à tout agent IA lisant `AGENTS.md`) d'identifier automatiquement **qui** travaille sur le dépôt cloné (**Yassine**, **Mahdi** ou **Youssef**) par rapport à sa configuration **GitHub / Git**, et d'adapter immédiatement :

- son rôle et son périmètre de code (`.github/CODEOWNERS`),
- ses **14 issues GitHub** et leurs noms de branches exacts,
- ses règles techniques (Core/JPA/Docker, API REST/JWT/Angular, ou SSR Thymeleaf/CSRF),
- et ses vérifications d'environnement avant de coder.

---

## Comment fonctionne la détection GitHub / Git ?

À l'ouverture d'une session Antigravity, `.agents/hooks.json` exécute automatiquement `.agents/scripts/detect-member.js --hook` (avec fallback PowerShell `.ps1` sur Windows et `sh` `.sh` sur macOS/Linux).

L'ordre de détection est le suivant :
1. **Override local optionnel** : variable `GESTION_STAGES_MEMBER` ou `git config --local gestion-stages.member`
2. **GitHub CLI (`gh`)** : utilisateur connecté dans `hosts.yml` (`@YassineGuermazi`, `@mahdizouari`, `@yousseftrabelsii`)
3. **Config Git** : `git config github.user`, `git config user.email` (y compris les emails `...@users.noreply.github.com`), puis `git config user.name`
4. **URL distante avec utilisateur explicite** (`https://<user>@github.com/...` — n'utilise jamais le propriétaire du dépôt partagé)

> En cas de conflit entre le compte `gh` et `git config user.name/email`, le script affiche un avertissement pour éviter des commits attribués au mauvais compte GitHub.

---

## Commandes utiles après `git clone`

### Vérifier qui est détecté + vérifier l'environnement (Preflight Check)
```powershell
# Cross-platform (Node.js)
node .agents/scripts/detect-member.js --check

# Windows PowerShell natif (sans Node)
.\.agents\scripts\detect-member.ps1 -Check

# macOS / Linux / Git Bash
sh .agents/scripts/detect-member.sh --check
```

### Si votre machine affiche `UNKNOWN`
Configurez votre identité Git avec votre compte GitHub (recommandé — assure aussi la bonne attribution de vos commits sur GitHub) :
```bash
git config user.name "mahdizouari"          # ou "yousseftrabelsii" ou "YassineGuermazi"
git config user.email "votre-email@github"
```
Ou forcez localement pour ce clone uniquement (non commité dans Git) :
```bash
node .agents/scripts/detect-member.js --set mahdi    # yassine | mahdi | youssef | clear
```

---

## Contenu du dossier `.agents/`

| Fichier / Dossier | Rôle |
| :--- | :--- |
| `team.json` | Source de vérité unique : membres, handles GitHub, périmètres, outils requis et les 42 issues |
| `hooks.json` | Hook `SessionStart` Antigravity qui injecte automatiquement l'identité détectée |
| `scripts/detect-member.{js,ps1,sh}` | Scripts de détection GitHub/Git et preflight check multi-plateformes |
| `members/{yassine,mahdi,youssef}.md` | Briefs détaillés par membre (packages autorisés, 14 issues, contrats techniques) |
| `rules/team-conventions.md` | Règles d'équipe permanentes (Gitflow, sécurité, layering, CODEOWNERS) |
| `skills/whoami-check/SKILL.md` | Skill d'onboarding et de vérification d'environnement |
| `skills/sprint-workflow/SKILL.md` | Skill d'exécution propre d'une issue de sprint jusqu'à la PR |
