$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$appRoot = Join-Path $projectRoot "app"
$buildRoot = Join-Path $projectRoot "build"
$sdkRoot = Join-Path $env:LOCALAPPDATA "Android\Sdk"
$buildTools = Join-Path $sdkRoot "build-tools\36.1.0"
$platformJar = Join-Path $sdkRoot "platforms\android-36\android.jar"
$javaBin = "C:\Program Files\Common Files\Oracle\Java\javapath\java.exe"
$javacBin = "C:\Program Files\Common Files\Oracle\Java\javapath\javac.exe"
$aapt2 = Join-Path $buildTools "aapt2.exe"
$aapt = Join-Path $buildTools "aapt.exe"
$d8 = Join-Path $buildTools "d8.bat"
$zipalign = Join-Path $buildTools "zipalign.exe"
$apksigner = Join-Path $buildTools "apksigner.bat"

$manifest = Join-Path $appRoot "AndroidManifest.xml"
$resDir = Join-Path $appRoot "res"
$srcDir = Join-Path $appRoot "src"
$compiledResZip = Join-Path $buildRoot "compiled_res.zip"
$genDir = Join-Path $buildRoot "gen"
$classesDir = Join-Path $buildRoot "classes"
$dexDir = Join-Path $buildRoot "dex"
$unsignedApk = Join-Path $buildRoot "jaga-sehat-unsigned.apk"
$alignedApk = Join-Path $buildRoot "jaga-sehat-aligned.apk"
$signedApk = Join-Path $projectRoot "JagaSehat-release.apk"
$compatApk = Join-Path $projectRoot "JagaSehat-compat.apk"
$keystore = Join-Path $env:USERPROFILE ".android\debug.keystore"

if (Test-Path $buildRoot) {
    Remove-Item -LiteralPath $buildRoot -Recurse -Force
}
New-Item -ItemType Directory -Path $buildRoot | Out-Null
New-Item -ItemType Directory -Path $genDir | Out-Null
New-Item -ItemType Directory -Path $classesDir | Out-Null
New-Item -ItemType Directory -Path $dexDir | Out-Null

& $aapt2 compile --dir $resDir -o $compiledResZip

& $aapt2 link `
    -o $unsignedApk `
    -I $platformJar `
    --manifest $manifest `
    --java $genDir `
    --auto-add-overlay `
    --min-sdk-version 21 `
    --target-sdk-version 36 `
    --version-code 1 `
    --version-name 1.0 `
    -R $compiledResZip

$javaFiles = Get-ChildItem -Path $srcDir, $genDir -Recurse -Filter *.java | Select-Object -ExpandProperty FullName

& $javacBin `
    -encoding UTF-8 `
    -classpath $platformJar `
    -d $classesDir `
    $javaFiles

$classFiles = Get-ChildItem -Path $classesDir -Recurse -Filter *.class | Select-Object -ExpandProperty FullName
& $d8 --lib $platformJar --output $dexDir $classFiles

Push-Location $dexDir
& $aapt add $unsignedApk classes.dex
Pop-Location

& $zipalign -f 4 $unsignedApk $alignedApk

& $apksigner sign `
    --ks $keystore `
    --ks-pass pass:android `
    --key-pass pass:android `
    --ks-key-alias androiddebugkey `
    --v1-signing-enabled true `
    --v2-signing-enabled true `
    --v3-signing-enabled true `
    --out $signedApk `
    $alignedApk

Copy-Item -LiteralPath $signedApk -Destination $compatApk -Force

& $apksigner verify $signedApk

Write-Output "APK generated at: $signedApk"
Write-Output "Compatibility APK generated at: $compatApk"
