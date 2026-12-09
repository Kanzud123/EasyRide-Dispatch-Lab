param([string]$JavaHome = $env:JAVA_HOME)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    if ([string]::IsNullOrWhiteSpace($JavaHome)) {
        $standardJdk = Join-Path $env:ProgramFiles 'Java\jdk-17'
        if (Test-Path -LiteralPath (Join-Path $standardJdk 'bin\javac.exe')) { $JavaHome = $standardJdk }
        else { $JavaHome = Split-Path (Split-Path (Get-Command javac -ErrorAction Stop).Source) }
    }
    $compiler = Join-Path $JavaHome 'bin\javac.exe'
    $java = Join-Path $JavaHome 'bin\java.exe'
    $jar = Join-Path $JavaHome 'bin\jar.exe'
    if (-not (Test-Path -LiteralPath $compiler)) { throw 'Set -JavaHome to a JDK 17+ folder.' }
    $projectRoot = [IO.Path]::GetFullPath($PSScriptRoot)
    $buildRoot = [IO.Path]::GetFullPath((Join-Path $projectRoot 'target\manual'))
    if (-not $buildRoot.StartsWith($projectRoot + [IO.Path]::DirectorySeparatorChar, [StringComparison]::OrdinalIgnoreCase)) { throw 'Unsafe build directory.' }
    if (Test-Path -LiteralPath $buildRoot) { Remove-Item -LiteralPath $buildRoot -Recurse -Force }
    New-Item -ItemType Directory -Path 'target\manual\classes','target\manual\test-classes','dist' -Force | Out-Null
    $encoding = New-Object System.Text.UTF8Encoding($false)
    $sources = Get-ChildItem -LiteralPath 'src\main\java' -Recurse -Filter '*.java' | ForEach-Object { '"' + $_.FullName.Replace('\','/') + '"' }
    [IO.File]::WriteAllLines((Join-Path $buildRoot 'sources.txt'), [string[]]$sources, $encoding)
    & $compiler --release 17 -encoding UTF-8 -d 'target/manual/classes' '@target/manual/sources.txt'
    if ($LASTEXITCODE -ne 0) { throw 'Main compilation failed.' }
    Get-ChildItem -LiteralPath 'src\main\resources' -Force |
        Copy-Item -Destination 'target\manual\classes' -Recurse -Force
    $tests = Get-ChildItem -LiteralPath 'src\test\java' -Recurse -Filter '*.java' | ForEach-Object { '"' + $_.FullName.Replace('\','/') + '"' }
    [IO.File]::WriteAllLines((Join-Path $buildRoot 'tests.txt'), [string[]]$tests, $encoding)
    & $compiler --release 17 -encoding UTF-8 -cp 'target/manual/classes;lib/*;test-lib/*' -d 'target/manual/test-classes' '@target/manual/tests.txt'
    if ($LASTEXITCODE -ne 0) { throw 'Test compilation failed.' }
    & $java -cp 'target/manual/classes;target/manual/test-classes;lib/*;test-lib/*' org.junit.platform.console.ConsoleLauncher execute --scan-class-path --disable-ansi-colors --details=summary --reports-dir=target/test-reports
    if ($LASTEXITCODE -ne 0) { throw 'Tests failed. JAR was not rebuilt.' }
    & $jar "-J-Djava.io.tmpdir=$buildRoot" --create --file 'dist/easyride-dispatch-lab.jar' --main-class easyride.Main -C 'target/manual/classes' .
    if ($LASTEXITCODE -ne 0) { throw 'JAR packaging failed.' }
    Write-Host 'BUILD PASSED. Run Run-EasyRide.cmd or use the IntelliJ Main configuration.'
} finally { Pop-Location }
