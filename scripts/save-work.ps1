param(
    [Parameter(Mandatory = $true)][string]$Message,
    [string]$BackendRoot = 'E:\TRAE项目\ruoyi\ruoyi',
    [switch]$Push
)

# Commit pending work in both repos. Never pushes unless -Push is given.
# Saved as UTF-8 with BOM so Windows PowerShell 5.1 reads the Chinese path correctly.

$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8

$repos = @(
    @{ Name = 'Android'; Path = (Split-Path $PSScriptRoot -Parent) },
    @{ Name = 'Backend'; Path = $BackendRoot }
)

$msgFile = Join-Path $env:TEMP ("campus-commit-" + [guid]::NewGuid().ToString("N") + ".txt")
[System.IO.File]::WriteAllText($msgFile, $Message, (New-Object System.Text.UTF8Encoding($false)))

foreach ($repo in $repos) {
    if (-not (Test-Path (Join-Path $repo.Path '.git'))) {
        Write-Host "[skip]   $($repo.Name): not a git repository"
        continue
    }
    Push-Location $repo.Path
    try {
        $changes = @(git status --porcelain)
        if ($changes.Count -eq 0) {
            Write-Host "[clean]  $($repo.Name): nothing to commit"
            continue
        }
        git add -A
        git commit -q -F $msgFile
        if ($LASTEXITCODE -ne 0) { throw "commit failed in $($repo.Name)" }
        Write-Host "[commit] $($repo.Name): $(git log --oneline -1)"
        if ($Push) {
            git push
            if ($LASTEXITCODE -ne 0) { Write-Host "[warn]   $($repo.Name): push failed, commit is local only" }
        }
    }
    finally {
        Pop-Location
    }
}
Remove-Item $msgFile -Force -ErrorAction SilentlyContinue
