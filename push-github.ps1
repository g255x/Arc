# One-click GitHub upload for this repository.
# Stage everything, commit when there are changes, then push the current branch.
#
# Usage:
#   powershell -NoProfile -ExecutionPolicy Bypass -File push-github.ps1
#   powershell -NoProfile -ExecutionPolicy Bypass -File push-github.ps1 -Message "feat: ..."
#   powershell -NoProfile -ExecutionPolicy Bypass -File push-github.ps1 -Force
param(
    [string]$Message = "",
    [string]$Branch = "",
    [switch]$Force
)

Set-Location -LiteralPath $PSScriptRoot

$inside = (& git rev-parse --is-inside-work-tree 2>$null)
if ($LASTEXITCODE -ne 0 -or "$inside".Trim() -ne "true") {
    Write-Host "Not a git repository: $PSScriptRoot"
    exit 1
}

if (-not $Branch) {
    $Branch = (& git rev-parse --abbrev-ref HEAD 2>$null)
    $Branch = "$Branch".Trim()
    if (-not $Branch -or $Branch -eq "HEAD") {
        Write-Host "Detached HEAD; switch to a branch first."
        exit 1
    }
}

$changes = (& git status --porcelain)
if ($changes) {
    if (-not $Message) {
        $Message = "chore: update " + (Get-Date -Format "yyyy-MM-dd HH:mm:ss")
    }
    & git add -A
    & git commit -m $Message
    if ($LASTEXITCODE -ne 0) {
        Write-Host "git commit failed."
        exit 1
    }
} else {
    Write-Host "No local changes; pushing $Branch directly..."
}

if ($Force) {
    & git push --force-with-lease origin $Branch
} else {
    & git push origin $Branch
}
if ($LASTEXITCODE -ne 0) {
    Write-Host "git push failed (network / login / remote branch)."
    exit 1
}

Write-Host "Pushed to GitHub: $Branch"
