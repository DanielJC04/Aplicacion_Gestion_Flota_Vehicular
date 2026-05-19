Param(
    [string]$MainClass = "com.mycompany.Main"
)

$userHome = $env:USERPROFILE
$m2 = Join-Path $userHome ".m2\repository\org\openjfx"
if (!(Test-Path $m2)) {
    Write-Error "No se encontraron artefactos de JavaFX en el repositorio Maven local (~/.m2).\nEjecute 'mvn compile' o 'mvn javafx:run' para descargar dependencias primero."
    exit 1
}

$controlsDir = Join-Path $m2 "javafx-controls"
if (!(Test-Path $controlsDir)) {
    Write-Error "No se encontró 'javafx-controls' en ${m2}. Ejecute 'mvn compile' primero."
    exit 1
}

# Obtener la versión más reciente disponible
$ver = Get-ChildItem -Directory -Path $controlsDir | Sort-Object Name -Descending | Select-Object -First 1 -ExpandProperty Name
Write-Host "JavaFX versión detectada: $ver"

# Determinar sufijo por plataforma
$osClassifier = if ($env:OS -eq "Windows_NT") { "win" } elseif ($env:OS -match "Darwin") { "mac" } else { "linux" }

$artifacts = @("javafx-base","javafx-controls","javafx-graphics","javafx-fxml","javafx-swing")
$jarPaths = @()
foreach ($a in $artifacts) {
    $jarWithClassifier = Join-Path $m2 "$a\$ver\$($a)-$ver-$osClassifier.jar"
    $jarPlain = Join-Path $m2 "$a\$ver\$($a)-$ver.jar"
    if (Test-Path $jarWithClassifier) {
        $jarPaths += $jarWithClassifier
    } elseif (Test-Path $jarPlain) {
        $jarPaths += $jarPlain
    } else {
        Write-Warning "No se encontró $a para la versión $ver (buscado con y sin sufijo de plataforma)."
    }
}

if ($jarPaths.Count -eq 0) {
    Write-Error "No se encontraron JARs de JavaFX. Ejecute 'mvn compile' para descargar dependencias.";
    exit 1
}

$modulePath = $jarPaths -join ";"
Write-Host "Module path preparado. JAR count: $($jarPaths.Count)"

# Detectar ejecutable java
$java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME "bin\java.exe" } else { "java" }

$addModules = "javafx.controls,javafx.fxml,javafx.swing"
$cp = "target\classes"

Write-Host "Ejecutando: $java --enable-native-access=javafx.graphics --module-path <javafx-jars> --add-modules $addModules -cp $cp $MainClass"
& $java --enable-native-access=javafx.graphics --module-path $modulePath --add-modules $addModules -cp $cp $MainClass
