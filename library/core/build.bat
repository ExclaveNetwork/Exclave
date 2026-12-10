@echo off

set CGO_LDFLAGS=-Wl,-z,max-page-size=16384

gomobile bind -v -androidapi 21 -trimpath -ldflags="-s -buildid= -checklinkname=0 -X runtime.godebugDefault=tlsdemote256ecc=0" -tags="with_clash,badlinkname" "github.com/exclavenetwork/libexclavecore"
if errorlevel 1 (
    exit /b 1
)

set "proj=..\..\app\libs"

if exist "%proj%" (
    copy /Y libexclavecore.aar "%proj%"
)
