# Lancement rapide de CreatorHub sous Windows (PowerShell)
# Usage :  powershell -ExecutionPolicy Bypass -File .\run.ps1
#          powershell -ExecutionPolicy Bypass -File .\run.ps1 -DbUser root -DbPassword "xxx"
#
# Le script cherche tout seul un JDK 17+ et Maven sur le poste
# (installation normale, IntelliJ IDEA, Android Studio, wrapper Maven deja telecharge).
# Il faut aussi MySQL 8 demarre, avec database/schema.sql execute une fois.
param(
    [string]$DbUser,
    [string]$DbPassword
)

function Find-First([string[]]$patterns) {
    foreach ($p in $patterns) {
        # jdk1.x = Java 8 ou plus ancien : trop vieux pour ce projet
        $hit = Get-ChildItem -Path $p -ErrorAction SilentlyContinue |
            Where-Object { $_.FullName -notmatch 'jdk1\.' } |
            Sort-Object FullName -Descending | Select-Object -First 1
        if ($hit) { return $hit.FullName }
    }
    return $null
}

$pf   = $env:ProgramFiles
$home_ = $env:USERPROFILE

# ---------- Java (JDK avec javac) ----------
if (-not ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\javac.exe")))) {
    $javac = Find-First @(
        "$pf\Java\jdk*\bin\javac.exe",
        "$pf\Eclipse Adoptium\jdk*\bin\javac.exe",
        "$pf\Microsoft\jdk*\bin\javac.exe",
        "$pf\Zulu\zulu*\bin\javac.exe",
        "$home_\.jdks\*\bin\javac.exe",
        "$pf\Android\Android Studio\jbr\bin\javac.exe",
        "$pf\JetBrains\*\jbr\bin\javac.exe"
    )
    if (-not $javac) {
        $onPath = Get-Command javac -ErrorAction SilentlyContinue
        if ($onPath) { $javac = $onPath.Source }
    }
    if (-not $javac) {
        Write-Host "Aucun JDK trouve. Installez un JDK 17 ou plus recent (par exemple Temurin : https://adoptium.net), puis relancez." -ForegroundColor Red
        exit 1
    }
    $env:JAVA_HOME = Split-Path (Split-Path $javac -Parent) -Parent
}
Write-Host "Java  : $env:JAVA_HOME"

# ---------- Maven ----------
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    $mvn = Find-First @(
        "$home_\.m2\wrapper\dists\*\*\*\bin\mvn.cmd",
        "$pf\JetBrains\*\plugins\maven\lib\maven3\bin\mvn.cmd",
        "$pf\Apache\maven*\bin\mvn.cmd",
        "$pf\Maven\*\bin\mvn.cmd",
        "C:\apache-maven*\bin\mvn.cmd",
        "C:\maven*\bin\mvn.cmd"
    )
    if (-not $mvn) {
        Write-Host "Maven introuvable. Installez Maven (https://maven.apache.org/download.cgi) ou ouvrez le projet dans IntelliJ IDEA, puis relancez." -ForegroundColor Red
        exit 1
    }
    $env:Path = (Split-Path $mvn -Parent) + ";" + $env:Path
}
Write-Host "Maven : $((Get-Command mvn).Source)"

# Hibernate (Byte Buddy) accepte ainsi les JDK plus recents que ceux qu'il connait
$env:MAVEN_OPTS = "-Dnet.bytebuddy.experimental=true"

# ---------- Base de donnees ----------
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
Set-Location $PSScriptRoot
mvn jetty:run
