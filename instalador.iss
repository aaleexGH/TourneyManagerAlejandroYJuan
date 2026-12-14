[Setup]
AppName=TourneyManager
AppVersion=1.0.0
AppPublisher=Juan y Alejandro
DefaultDirName={autopf}\TourneyManager
DefaultGroupName=TourneyManager
OutputDir=instalador
OutputBaseFilename=TourneyManager-1.0.0-setup
SetupIconFile=recursos\icono.ico
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible

[Languages]
Name: "es"; MessagesFile: "compiler:Languages\Spanish.isl"

[Tasks]
Name: "escritorio"; Description: "Acceso directo en el escritorio"

[Files]
Source: "salida\TourneyManager\*"; DestDir: "{app}"; Flags: recursesubdirs

[Icons]
Name: "{group}\TourneyManager"; Filename: "{app}\TourneyManager.exe"
Name: "{group}\Desinstalar"; Filename: "{uninstallexe}"
Name: "{autodesktop}\TourneyManager"; Filename: "{app}\TourneyManager.exe"; Tasks: escritorio

[Run]
Filename: "{app}\TourneyManager.exe"; Flags: postinstall nowait