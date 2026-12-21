# Lancement rapide de CreatorHub sous Windows (PowerShell)
# Usage :  .\run.ps1                       (demande l'utilisateur et le mot de passe MySQL)
#          .\run.ps1 -DbUser root -DbPassword "xxx"
param(
    [string]$DbUser,
    [string]$DbPassword
)

# Maven et JDK deja presents sur ce poste (a adapter si besoin)
$maven = "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.9.16-bin\5grr65jo27hi51sujmtcldfovl\apache-maven-3.9.16\bin"
$jdk   = "C:\Program Files\Android\Android Studio\jbr"

if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { $env:Path = "$maven;" + $env:Path }
if (-not $env:JAVA_HOME) { $env:JAVA_HOME = $jdk }
$env:MAVEN_OPTS = "-Dnet.bytebuddy.experimental=true"

if (-not $DbUser) {
    $DbUser = Read-Host "Utilisateur MySQL (Entree = root)"
    if (-not $DbUser) { $DbUser = "root" }
}
if ($null -eq $DbPassword -or $DbPassword -eq "") {
    $secure = Read-Host "Mot de passe MySQL (Entree = aucun)" -AsSecureString
    $DbPassword = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
        [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure))
}
$env:DB_USER = $DbUser
$env:DB_PASSWORD = $DbPassword

Write-Host "Demarrage de CreatorHub sur http://localhost:8080/ (Ctrl+C pour arreter)"
mvn jetty:run
