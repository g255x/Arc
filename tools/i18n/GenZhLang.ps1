# Generate assets/arc/lang/zh_cn.json
#   primary source : tools/i18n/zh-reference.json (complete key -> Chinese, 5465 keys)
#   fallback       : tools/i18n/zh-values-*.tsv   (english value -> Chinese)
# ASCII-only on purpose: Windows PowerShell 5.1 reads BOM-less .ps1 as ANSI.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$i18nDir = Join-Path $root 'tools\i18n'
$langDir = Join-Path $root 'src\main\resources\assets\arc\lang'

$utf8 = New-Object System.Text.UTF8Encoding($false)
$en = [System.IO.File]::ReadAllText((Join-Path $langDir 'en_us.json'), [System.Text.Encoding]::UTF8) | ConvertFrom-Json

# 1) reference table: key -> chinese
$byKey = New-Object 'System.Collections.Generic.Dictionary[string,string]' ([System.StringComparer]::OrdinalIgnoreCase)
$refPath = Join-Path $i18nDir 'zh-reference.json'
if (Test-Path $refPath) {
    $ref = [System.IO.File]::ReadAllText($refPath, [System.Text.Encoding]::UTF8) | ConvertFrom-Json
    foreach ($p in $ref.PSObject.Properties) {
        if ($p.Name -eq 'client-name') { continue }
        $byKey[$p.Name] = [string]$p.Value
    }
}

# 2) value table: english value -> chinese (fallback for keys the reference lacks)
$byValue = New-Object 'System.Collections.Generic.Dictionary[string,string]' ([System.StringComparer]::OrdinalIgnoreCase)
$tab = [char]9
foreach ($file in 'zh-values-modules.tsv', 'zh-values-config.tsv') {
    $path = Join-Path $i18nDir $file
    if (-not (Test-Path $path)) { continue }
    foreach ($line in [System.IO.File]::ReadAllLines($path, [System.Text.Encoding]::UTF8)) {
        if ([string]::IsNullOrWhiteSpace($line)) { continue }
        $idx = $line.IndexOf($tab)
        if ($idx -lt 1) { continue }
        $byValue[$line.Substring(0, $idx)] = $line.Substring($idx + 1)
    }
}

# 3) emit in en_us.json key order
$out = [ordered]@{}
$stat = @{}
foreach ($p in $en.PSObject.Properties) {
    $key = $p.Name
    $value = [string]$p.Value
    if ($key -match '-module\.description$') { $cat = 'module.description' }
    elseif ($key -match '-module$') { $cat = 'module' }
    elseif ($key -match '-config\.description$') { $cat = 'config.description' }
    elseif ($key -match '-config$') { $cat = 'config' }
    else { $cat = 'other' }
    if (-not $stat.ContainsKey($cat)) { $stat[$cat] = @{ total = 0; hit = 0 } }
    $stat[$cat].total++

    if ($key -eq 'client-name') { $out[$key] = 'Arc'; $stat[$cat].hit++; continue }
    if ($value -eq '') { $out[$key] = ''; $stat[$cat].hit++; continue }
    if ($byKey.ContainsKey($key)) {
        $refVal = $byKey[$key]
        # ref value empty while english is not: keep falling through to the value table
        if ($refVal -ne '' -or $value -eq '') { $out[$key] = $refVal; $stat[$cat].hit++; continue }
    }
    if ($value -ne '' -and $byValue.ContainsKey($value)) { $out[$key] = $byValue[$value]; $stat[$cat].hit++ }
}

# 4) explicit key table (enum options and other keys that have no en_us entry)
$keysPath = Join-Path $i18nDir 'zh-keys.tsv'
$extraKeys = 0
if (Test-Path $keysPath) {
    foreach ($line in [System.IO.File]::ReadAllLines($keysPath, [System.Text.Encoding]::UTF8)) {
        if ([string]::IsNullOrWhiteSpace($line)) { continue }
        $idx = $line.IndexOf($tab)
        if ($idx -lt 1) { continue }
        $key = $line.Substring(0, $idx)
        if (-not $out.Contains($key)) { $extraKeys++ }
        $out[$key] = $line.Substring($idx + 1)
    }
}
'extra keys from zh-keys.tsv: ' + $extraKeys

$json = $out | ConvertTo-Json -Depth 3
[System.IO.File]::WriteAllText((Join-Path $langDir 'zh_cn.json'), $json, $utf8)

$total = 0; $hit = 0
foreach ($k in $stat.Keys) {
    $total += $stat[$k].total
    $hit += $stat[$k].hit
    '{0,-20} {1,5} / {2,5}  ({3}%)' -f $k, $stat[$k].hit, $stat[$k].total,
        [Math]::Round(100.0 * $stat[$k].hit / [Math]::Max(1, $stat[$k].total), 1)
}
'{0,-20} {1,5} / {2,5}  ({3}%)' -f 'TOTAL', $hit, $total, [Math]::Round(100.0 * $hit / [Math]::Max(1, $total), 1)
$missing = @($en.PSObject.Properties | Where-Object { -not $out.Contains($_.Name) } | ForEach-Object { $_.Name })
'missing keys: ' + $missing.Count
$missing | Select-Object -First 20
