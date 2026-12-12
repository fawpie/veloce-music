; Veloce Music — Windows Native Installer (Inno Setup 6)
; Installs to per-user LocalAppData\Programs\Veloce with Desktop & Start Menu shortcuts + Add/Remove Programs.

#ifndef AppVersion
  #define AppVersion "1.0.0"
#endif
#ifndef SourceDir
  #define SourceDir "..\desktopApp\build\compose\binaries\main-release\app\Metrolist"
#endif
#ifndef OutputDir
  #define OutputDir "..\dist"
#endif

[Setup]
AppId={{8E74A2E5-51C2-4D9E-9A5E-6D2C7C0E9A11}
AppName=Veloce
AppVersion={#AppVersion}
AppVerName=Veloce {#AppVersion}
AppPublisher=fawpie (Built on Metrolist — GPL-3.0)
AppPublisherURL=https://github.com/fawpie/veloce-music
AppSupportURL=https://github.com/fawpie/veloce-music/issues
AppUpdatesURL=https://github.com/fawpie/veloce-music/releases
DefaultDirName={localappdata}\Programs\Veloce
DefaultGroupName=Veloce
DisableProgramGroupPage=yes
PrivilegesRequired=lowest
PrivilegesRequiredOverridesAllowed=dialog
OutputDir={#OutputDir}
OutputBaseFilename=Veloce-Setup-Windows-x64-v{#AppVersion}
SetupIconFile=..\desktopApp\src\desktopMain\resources\logo.ico
UninstallDisplayIcon={app}\Metrolist.exe
UninstallDisplayName=Veloce
Compression=lzma2/fast
SolidCompression=yes
WizardStyle=modern
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
CloseApplications=yes

[Languages]
Name: "english"; MessagesFile: "compiler:Default.isl"
Name: "turkish"; MessagesFile: "compiler:Languages\Turkish.isl"
Name: "german"; MessagesFile: "compiler:Languages\German.isl"
Name: "spanish"; MessagesFile: "compiler:Languages\Spanish.isl"
Name: "french"; MessagesFile: "compiler:Languages\French.isl"
Name: "russian"; MessagesFile: "compiler:Languages\Russian.isl"

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; GroupDescription: "{cm:AdditionalIcons}"

[Files]
Source: "{#SourceDir}\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{autoprograms}\Veloce"; Filename: "{app}\Metrolist.exe"; IconFilename: "{app}\Metrolist.exe"; Comment: "Veloce Music Client"
Name: "{autodesktop}\Veloce"; Filename: "{app}\Metrolist.exe"; IconFilename: "{app}\Metrolist.exe"; Tasks: desktopicon; Comment: "Veloce Music Client"

[Run]
Filename: "{app}\Metrolist.exe"; Description: "{cm:LaunchProgram,Veloce}"; Flags: nowait postinstall skipifsilent
