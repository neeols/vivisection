param(
    [string]$PrismInstanceName = "Cleanroom-MMC-instance-0.5.4-alpha",
    [string]$PrismInstancesRoot = "C:\Users\azaza\AppData\Roaming\PrismLauncher\instances",
    [string]$PrismExecutable = "C:\Users\azaza\AppData\Local\Programs\PrismLauncher\prismlauncher.exe",
    [string]$JavaHome = "C:\Program Files\Java\jdk-25.0.2",
    [string]$GTPersistenceWorkspaceRoot = "C:\Users\azaza\Gregorius-Drugworks\gregorius-drugworks-workspace",
    [string]$GTPersistenceDeployScript = "C:\Users\azaza\Gregorius-Drugworks\gregorius-drugworks-workspace\gregorius-drugworks-gtpersistence\deployToPrismAndRun.ps1",
    [string]$VivisectionRuntimeSourceRoot = "",
    [string[]]$VivisectionRuntimeSubpaths = @("config\vivisection", "groovy"),
    [string[]]$VivisectionRuntimeExcludeNames = @(),
    [string[]]$AdditionalJarRemovalPatterns = @(),
    [int]$PostStopDelaySeconds = 2,
    [int]$PreLaunchDelaySeconds = 2,
    [int]$LaunchWaitTimeoutSeconds = 30,
    [switch]$SkipGTPersistenceDeploy,
    [switch]$SkipPrismLaunch,
    [switch]$SkipProcessShutdown,
    [switch]$SkipRuntimeSync,
    [switch]$SkipDeploymentVerification,
    [switch]$KeepTerminalOpen
)

$ErrorActionPreference = "Stop"
Set-StrictMode -Version Latest

function Step([string]$Message) {
    Write-Host ""
    Write-Host "==> $Message" -ForegroundColor Cyan
}

function Require-Path([string]$Path, [string]$Label) {
    if (-not (Test-Path -LiteralPath $Path)) {
        throw "$Label not found: $Path"
    }
}

function Ensure-Directory([string]$Path) {
    if (-not (Test-Path -LiteralPath $Path)) {
        New-Item -ItemType Directory -Path $Path -Force | Out-Null
    }
}

function Invoke-Gradle([string]$WorkingDir, [string]$GradleCommand, [string[]]$Arguments) {
    Push-Location $WorkingDir
    try {
        Write-Host "Running: $GradleCommand $($Arguments -join ' ')" -ForegroundColor DarkGray
        & $GradleCommand @Arguments
        if ($LASTEXITCODE -ne 0) {
            throw "Gradle exited with code $LASTEXITCODE"
        }
    }
    finally {
        Pop-Location
    }
}

function Get-PrimaryJar([string]$Directory, [string]$Label) {
    Require-Path $Directory $Label

    $jar = Get-ChildItem -LiteralPath $Directory -File -Filter "*.jar" |
        Where-Object { $_.Name -notmatch '(?i)(-dev|sources|javadoc)' } |
        Sort-Object LastWriteTime -Descending |
        Select-Object -First 1

    if ($null -eq $jar) {
        throw "No primary jar found in $Directory"
    }

    return $jar
}

function Get-FileSha256([string]$Path) {
    Require-Path $Path "File for hashing"
    return (Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash
}

function Remove-MatchingJars([string]$ModsDir, [string[]]$Regexes) {
    Get-ChildItem -LiteralPath $ModsDir -File -Filter "*.jar" -ErrorAction SilentlyContinue |
        Where-Object {
            $name = $_.Name
            foreach ($regex in $Regexes) {
                if ($name -match $regex) {
                    return $true
                }
            }
            return $false
        } |
        ForEach-Object {
            Write-Host "Removing old jar: $($_.FullName)" -ForegroundColor Yellow
            Remove-Item -LiteralPath $_.FullName -Force
        }
}

function Copy-And-Verify([string]$SourcePath, [string]$DestinationDir) {
    Require-Path $SourcePath "Source jar"
    Require-Path $DestinationDir "Destination directory"

    $destinationPath = Join-Path $DestinationDir ([IO.Path]::GetFileName($SourcePath))
    Copy-Item -LiteralPath $SourcePath -Destination $destinationPath -Force

    if (-not (Test-Path -LiteralPath $destinationPath)) {
        throw "Copy failed: $destinationPath"
    }

    return $destinationPath
}

function Assert-SingleDeployedJar([string]$ModsDir, [string]$Regex, [string]$Label, [string]$ExpectedSourcePath) {
    $matches = @(Get-ChildItem -LiteralPath $ModsDir -File -Filter "*.jar" -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -match $Regex })

    if ($matches.Count -ne 1) {
        throw "Expected exactly one $Label jar in $ModsDir but found $($matches.Count)"
    }

    $expectedHash = Get-FileSha256 $ExpectedSourcePath
    $actualHash = Get-FileSha256 $matches[0].FullName
    if ($expectedHash -ne $actualHash) {
        throw "$Label jar hash mismatch. Expected $expectedHash but deployed jar has $actualHash"
    }

    return [PSCustomObject]@{
        Path = $matches[0].FullName
        Hash = $actualHash
    }
}

function Sync-DirectoryContents([string]$SourceDir, [string]$DestinationDir, [string[]]$ExcludeNames) {
    if (-not (Test-Path -LiteralPath $SourceDir)) {
        Write-Host "Skipping missing runtime path: $SourceDir" -ForegroundColor DarkYellow
        return
    }

    Ensure-Directory $DestinationDir

    Get-ChildItem -LiteralPath $DestinationDir -Force -ErrorAction SilentlyContinue |
        Where-Object { $ExcludeNames -notcontains $_.Name } |
        ForEach-Object { Remove-Item -LiteralPath $_.FullName -Recurse -Force }

    Get-ChildItem -LiteralPath $SourceDir -Force -ErrorAction SilentlyContinue |
        Where-Object { $ExcludeNames -notcontains $_.Name } |
        ForEach-Object {
            Copy-Item -LiteralPath $_.FullName -Destination (Join-Path $DestinationDir $_.Name) -Recurse -Force
        }
}

function Get-PrismManagedProcesses([string]$InstancesRoot, [string]$InstanceDir, [string]$InstanceName) {
    $instancesPattern = [Regex]::Escape($InstancesRoot)
    $instancePattern = [Regex]::Escape($InstanceDir)
    $instanceNamePattern = [Regex]::Escape($InstanceName)

    @(Get-CimInstance Win32_Process | Where-Object {
        if ($_.Name -match '^(?i)prismlauncher\.exe$') {
            return $true
        }

        if ($_.Name -notmatch '^(?i)javaw?\.exe$') {
            return $false
        }

        $cmd = [string]$_.CommandLine
        return $cmd -and (
            $cmd -match $instancePattern -or
            $cmd -match $instancesPattern -or
            $cmd -match $instanceNamePattern
        )
    })
}

function Stop-PrismEnvironment([string]$InstancesRoot, [string]$InstanceDir, [string]$InstanceName) {
    Step "Stopping Prism-managed Minecraft processes"
    $managed = @(Get-PrismManagedProcesses $InstancesRoot $InstanceDir $InstanceName)
    foreach ($process in $managed) {
        Write-Host "Stopping PID $($process.ProcessId): $($process.Name)" -ForegroundColor Yellow
        Stop-Process -Id $process.ProcessId -Force -ErrorAction SilentlyContinue
    }
    Start-Sleep -Seconds $PostStopDelaySeconds
}

function Wait-ForPrismLaunch([string]$InstancesRoot, [string]$InstanceDir, [string]$InstanceName, [int]$TimeoutSeconds) {
    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    while ((Get-Date) -lt $deadline) {
        $running = @(Get-PrismManagedProcesses $InstancesRoot $InstanceDir $InstanceName)
        if ($running.Count -gt 0) {
            return $true
        }
        Start-Sleep -Seconds 1
    }
    return $false
}

$workspace = $PSScriptRoot
$gradleWrapper = Join-Path $workspace "gradlew.bat"
$defaultVivisectionRuntimeRoot = Join-Path $workspace "run"
if ([string]::IsNullOrWhiteSpace($VivisectionRuntimeSourceRoot)) {
    $VivisectionRuntimeSourceRoot = $defaultVivisectionRuntimeRoot
}

$instanceDir = Join-Path $PrismInstancesRoot $PrismInstanceName
$minecraftDir = Join-Path $instanceDir ".minecraft"
$modsDir = Join-Path $minecraftDir "mods"
$versionedModsDir = Join-Path $modsDir "1.12.2"
$jarCleanupDirs = @($modsDir)
if (Test-Path -LiteralPath $versionedModsDir) {
    $jarCleanupDirs += $versionedModsDir
}

$gtPersistenceProject = Join-Path $GTPersistenceWorkspaceRoot "gtpersistence"
$oldJavaHome = $env:JAVA_HOME
$oldPath = $env:Path
$scriptSucceeded = $false

try {
    Step "Checking paths"
    Require-Path $workspace "Vivisection workspace"
    Require-Path $gradleWrapper "Vivisection Gradle wrapper"
    Require-Path $JavaHome "Java home"
    Require-Path $PrismExecutable "Prism executable"
    Require-Path $instanceDir "Prism instance"
    Require-Path $gtPersistenceProject "gtpersistence project"
    Require-Path $GTPersistenceDeployScript "gtpersistence deploy script"

    Step "Setting Java"
    $env:JAVA_HOME = $JavaHome
    $env:Path = "$JavaHome\bin;$oldPath"
    Write-Host "JAVA_HOME = $env:JAVA_HOME" -ForegroundColor Green

    Ensure-Directory $modsDir

    if (-not $SkipProcessShutdown) {
        Stop-PrismEnvironment $PrismInstancesRoot $instanceDir $PrismInstanceName
    }

    if (-not $SkipGTPersistenceDeploy) {
        Step "Deploying gtpersistence baseline into Prism"
        $gtArgs = @{
            PrismInstanceName = $PrismInstanceName
            PrismInstancesRoot = $PrismInstancesRoot
            PrismExecutable = $PrismExecutable
            JavaHome = $JavaHome
            SkipPrismLaunch = $true
            SkipProcessShutdown = $true
        }
        if ($SkipRuntimeSync) {
            $gtArgs.SkipRuntimeSync = $true
        }
        if ($SkipDeploymentVerification) {
            $gtArgs.SkipDeploymentVerification = $true
        }
        if ($KeepTerminalOpen) {
            $gtArgs.KeepTerminalOpen = $true
        }

        & $GTPersistenceDeployScript @gtArgs
    }

    Step "Rebuilding Vivisection"
    Invoke-Gradle $workspace $gradleWrapper @("--no-daemon", "--rerun-tasks", "assemble", "--console=plain")

    Step "Resolving Vivisection artifact"
    $vivisectionJar = Get-PrimaryJar (Join-Path $workspace "build\libs") "Vivisection build/libs"
    Write-Host "Vivisection jar: $($vivisectionJar.FullName)" -ForegroundColor Green

    $jarRemovalPatterns = @(
        '^(?i)vivisection-.*\.jar$'
    ) + $AdditionalJarRemovalPatterns

    Step "Removing old Vivisection jars from Prism"
    foreach ($cleanupDir in $jarCleanupDirs) {
        Remove-MatchingJars $cleanupDir $jarRemovalPatterns
    }

    Step "Copying Vivisection into Prism"
    $copiedVivisection = Copy-And-Verify $vivisectionJar.FullName $modsDir
    Write-Host "Copied Vivisection jar: $copiedVivisection" -ForegroundColor Green

    if (-not $SkipRuntimeSync) {
        Step "Syncing Vivisection runtime content into Prism"
        foreach ($subpath in $VivisectionRuntimeSubpaths) {
            $sourcePath = Join-Path $VivisectionRuntimeSourceRoot $subpath
            $targetPath = Join-Path $minecraftDir $subpath
            Sync-DirectoryContents $sourcePath $targetPath $VivisectionRuntimeExcludeNames
            Write-Host "Synced runtime path: $sourcePath -> $targetPath" -ForegroundColor Green
        }
    }

    if (-not $SkipDeploymentVerification) {
        Step "Verifying deployed Vivisection jar"
        $verifiedVivisection = Assert-SingleDeployedJar $modsDir '^(?i)vivisection-.*\.jar$' "Vivisection" $vivisectionJar.FullName
        Write-Host "Verified Vivisection jar: $($verifiedVivisection.Path)" -ForegroundColor Green
        Write-Host "Vivisection SHA-256:     $($verifiedVivisection.Hash)" -ForegroundColor DarkGreen
    }

    if (-not $SkipPrismLaunch) {
        Step "Launching Prism instance"
        Start-Process -FilePath $PrismExecutable -ArgumentList @("--launch", $PrismInstanceName) | Out-Null
        Start-Sleep -Seconds $PreLaunchDelaySeconds

        if (-not (Wait-ForPrismLaunch $PrismInstancesRoot $instanceDir $PrismInstanceName $LaunchWaitTimeoutSeconds)) {
            throw "Prism instance did not appear to launch within $LaunchWaitTimeoutSeconds seconds"
        }

        Write-Host "Prism instance launch detected for $PrismInstanceName" -ForegroundColor Green
    }

    Step "Done"
    $scriptSucceeded = $true
}
finally {
    $env:JAVA_HOME = $oldJavaHome
    $env:Path = $oldPath
}

if ($scriptSucceeded -and -not $SkipPrismLaunch -and -not $KeepTerminalOpen) {
    Start-Sleep -Milliseconds 750
    Stop-Process -Id $PID -Force
}
