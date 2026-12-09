param([string]$Base = "http://localhost:8080", [string]$Email = "hope@test.local", [string]$Password = "password123")

$script:pass = 0; $script:fail = 0

function Call($method, $url, $body, $token) {
  $headers = @{}
  if ($token) { $headers["Authorization"] = "Bearer $token" }
  $p = @{ Uri = "$Base$url"; Method = $method; Headers = $headers; ContentType = "application/json"; UseBasicParsing = $true }
  if ($body) { $p.Body = ($body | ConvertTo-Json -Compress) }
  try {
    $r = Invoke-WebRequest @p
    return @{ Code = [int]$r.StatusCode; Json = ($r.Content | ConvertFrom-Json) }
  } catch {
    return @{ Code = [int]$_.Exception.Response.StatusCode; Json = $null }
  }
}

function Check($label, $expected, $actual) {
  if ($expected -eq $actual) { $script:pass++; Write-Host "PASS  $label -> $actual" -ForegroundColor Green }
  else { $script:fail++; Write-Host "FAIL  $label -> expected $expected, got $actual" -ForegroundColor Red }
}

$login = Call "POST" "/api/auth/login" @{ email = $Email; password = $Password }
$token = $login.Json.token
Check "login as administrator" 200 $login.Code

$new = @{ name = "CRUD Test Desk"; type = "HOT_DESK"; location = "Test"; capacity = 1; status = "ACTIVE"; pricePerHour = 5 }

$c = Call "POST" "/api/resources" $new $token
Check "CREATE workspace" 201 $c.Code
$id = $c.Json.id

Check "READ workspace" 200 (Call "GET" "/api/resources/$id").Code
Check "READ missing workspace" 404 (Call "GET" "/api/resources/999999").Code

$upd = @{ name = "CRUD Test Desk Renamed"; type = "HOT_DESK"; location = "Test"; capacity = 2; status = "ACTIVE"; pricePerHour = 6 }
$u = Call "PUT" "/api/resources/$id" $upd $token
Check "UPDATE workspace" 200 $u.Code
Check "UPDATE is visible" "CRUD Test Desk Renamed" $u.Json.name

Check "PATCH status" 200 (Call "PATCH" "/api/resources/$id/status?status=MAINTENANCE" $null $token).Code

Check "CREATE rejects capacity 0" 400 (Call "POST" "/api/resources" (@{ name = "Bad"; type = "HOT_DESK"; capacity = 0 }) $token).Code
Check "CREATE without login" 401 (Call "POST" "/api/resources" $new $null).Code
Check "CREATE by non-admin is refused" 403 (Call "POST" "/api/resources" $new (Call "POST" "/api/auth/register" @{ email = ("crud.member." + [DateTimeOffset]::UtcNow.ToUnixTimeSeconds() + "@test.local"); password = "password123"; fullName = "Member"; category = "FREELANCER" }).Json.token).Code

Check "DELETE workspace" 204 (Call "DELETE" "/api/resources/$id" $null $token).Code
Check "READ after DELETE" 404 (Call "GET" "/api/resources/$id").Code
Check "DELETE missing workspace" 404 (Call "DELETE" "/api/resources/$id" $null $token).Code

Write-Host ""
Write-Host "Result: $script:pass passed, $script:fail failed" -ForegroundColor Cyan