#define MyAppName "UnimaStock"
#define MyAppVersion "1.0.0"
#define MyAppPublisher "UNIMATICA"
#define MyAppURL "https://unimatica.ma"
#define MyAppExeName "UnimaStock.bat"
#define MyAppJarName "unimastock-1.0.0.jar"

[Setup]
AppId={{B8E5F8A0-1234-5678-9ABC-DEF012345678}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppPublisher={#MyAppPublisher}
AppPublisherURL={#MyAppURL}
AppSupportURL={#MyAppURL}
AppUpdatesURL={#MyAppURL}
DefaultDirName={autopf}\{#MyAppName}
DefaultGroupName={#MyAppName}
AllowNoIcons=yes
LicenseFile=LICENSE.txt
InfoBeforeFile=README-INSTALLATION.txt
OutputDir=Output
OutputBaseFilename=UnimaStock-Setup-{#MyAppVersion}
Compression=lzma
SolidCompression=yes
WizardStyle=modern
PrivilegesRequired=admin
MinVersion=6.1
ArchitecturesAllowed=x64
ArchitecturesInstallIn64BitMode=x64

[Languages]
Name: "french"; MessagesFile: "compiler:Languages\French.isl"
Name: "english"; MessagesFile: "compiler:Default.isl"

[CustomMessages]
french.DatabaseConfigTitle=Configuration de la Base de Données
french.DatabaseConfigSubtitle=Choisissez l'emplacement de stockage des données
french.LocalMode=Local (un seul ordinateur)
french.NetworkMode=Réseau partagé (plusieurs ordinateurs)
french.NetworkPath=Chemin réseau (ex: \\serveur\partage):
french.BrowseFolder=Parcourir...
french.JavaNotFound=Java 17+ requis pour UnimaStock
french.JavaInstallPrompt=Voulez-vous télécharger Java maintenant ?

english.DatabaseConfigTitle=Database Configuration
english.DatabaseConfigSubtitle=Choose the data storage location
english.LocalMode=Local (single computer)
english.NetworkMode=Network shared (multiple computers)
english.NetworkPath=Network path (ex: \\server\share):
english.BrowseFolder=Browse...
english.JavaNotFound=Java 17+ required for UnimaStock
english.JavaInstallPrompt=Do you want to download Java now?

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; GroupDescription: "{cm:AdditionalIcons}"; Flags: unchecked
Name: "quicklaunchicon"; Description: "{cm:CreateQuickLaunchIcon}"; GroupDescription: "{cm:AdditionalIcons}"; Flags: unchecked; OnlyBelowVersion: 6.1
Name: "startmenuicon"; Description: "Créer un raccourci dans le menu Démarrer"; GroupDescription: "{cm:AdditionalIcons}"

[Files]
Source: "{#MyAppJarName}"; DestDir: "{app}"; Flags: ignoreversion
Source: "database\*"; DestDir: "{app}\database"; Flags: ignoreversion recursesubdirs createallsubdirs
Source: "facture.properties"; DestDir: "{app}"; Flags: ignoreversion
Source: "LICENSE.txt"; DestDir: "{app}"; Flags: ignoreversion
Source: "README-INSTALLATION.txt"; DestDir: "{app}"; Flags: ignoreversion
Source: "VERSION.txt"; DestDir: "{app}"; Flags: ignoreversion

[Dirs]
Name: "{app}\factures"; Permissions: users-full
Name: "{app}\database"; Permissions: users-full
Name: "{app}\logs"; Permissions: users-full

[Icons]
Name: "{group}\{#MyAppName}"; Filename: "{app}\{#MyAppExeName}"; WorkingDir: "{app}"; IconFilename: "{app}\{#MyAppExeName}"; Comment: "Lancer UnimaStock"
Name: "{group}\Configuration des Factures"; Filename: "{app}\{#MyAppExeName}"; Parameters: "--config"; WorkingDir: "{app}"; Comment: "Configurer les informations de facture"
Name: "{group}\{cm:UninstallProgram,{#MyAppName}}"; Filename: "{uninstallexe}"
Name: "{autodesktop}\{#MyAppName}"; Filename: "{app}\{#MyAppExeName}"; WorkingDir: "{app}"; Tasks: desktopicon; Comment: "Lancer UnimaStock"
Name: "{userappdata}\Microsoft\Internet Explorer\Quick Launch\{#MyAppName}"; Filename: "{app}\{#MyAppExeName}"; WorkingDir: "{app}"; Tasks: quicklaunchicon
Name: "{userstartmenu}\{#MyAppName}"; Filename: "{app}\{#MyAppExeName}"; WorkingDir: "{app}"; Tasks: startmenuicon

[Run]
Filename: "{app}\{#MyAppExeName}"; Description: "{cm:LaunchProgram,{#SetupSetting("AppName")}}"; Flags: nowait postinstall skipifsilent; WorkingDir: "{app}"

[UninstallDelete]
Type: filesandordirs; Name: "{app}\logs"
Type: files; Name: "{app}\*.log"

[Code]
var
  DatabaseModePage: TInputOptionWizardPage;
  DatabasePathPage: TInputDirWizardPage;

function IsJavaInstalled: Boolean;
var
  JavaVersion: string;
  JavaPath: string;
begin
  // Vérifier Java 17+ dans différents emplacements
  Result := RegQueryStringValue(HKLM, 'SOFTWARE\JavaSoft\JDK', 'CurrentVersion', JavaVersion) or
            RegQueryStringValue(HKLM, 'SOFTWARE\JavaSoft\Java Runtime Environment', 'CurrentVersion', JavaVersion) or
            RegQueryStringValue(HKLM, 'SOFTWARE\WOW6432Node\JavaSoft\JDK', 'CurrentVersion', JavaVersion) or
            RegQueryStringValue(HKLM, 'SOFTWARE\WOW6432Node\JavaSoft\Java Runtime Environment', 'CurrentVersion', JavaVersion);
  
  // Vérifier aussi dans le PATH
  if not Result then
  begin
    JavaPath := GetEnv('JAVA_HOME');
    Result := (JavaPath <> '') and FileExists(JavaPath + '\bin\java.exe');
  end;
end;

function InitializeSetup(): Boolean;
begin
  Result := True;
  
  // Vérifier Java au début de l'installation
  if not IsJavaInstalled then
  begin
    if MsgBox(ExpandConstant('{cm:JavaNotFound}') + #13#10 + 
              ExpandConstant('{cm:JavaInstallPrompt}'), 
              mbConfirmation, MB_YESNO) = IDYES then
    begin
      ShellExec('open', 'https://adoptium.net/temurin/releases/?version=17', '', '', SW_SHOWNORMAL, ewNoWait, Result);
    end;
    
    MsgBox('Veuillez installer Java 17+ avant de continuer l''installation d''UnimaStock.', mbInformation, MB_OK);
    Result := False;
  end;
end;

procedure InitializeWizard;
begin
  // Page de sélection du mode de base de données
  DatabaseModePage := CreateInputOptionPage(wpSelectDir,
    ExpandConstant('{cm:DatabaseConfigTitle}'),
    ExpandConstant('{cm:DatabaseConfigSubtitle}'),
    'Sélectionnez le mode de stockage qui convient à votre installation.' + #13#10 + #13#10 +
    'Mode Local : Base de données stockée localement (recommandé pour un seul utilisateur)' + #13#10 +
    'Mode Réseau : Base de données partagée sur le réseau (pour plusieurs utilisateurs)',
    True, False);
  
  DatabaseModePage.Add(ExpandConstant('{cm:LocalMode}'));
  DatabaseModePage.Add(ExpandConstant('{cm:NetworkMode}'));
  DatabaseModePage.Values[0] := True;

  // Page de sélection du chemin réseau
  DatabasePathPage := CreateInputDirPage(DatabaseModePage.ID,
    'Emplacement Réseau',
    'Spécifiez l''emplacement du dossier partagé',
    'Choisissez un dossier réseau accessible à tous les utilisateurs d''UnimaStock :' + #13#10 +
    'Exemple : \\serveur\partage\UnimaStock',
    False, '');
  DatabasePathPage.Add('');
end;

function ShouldSkipPage(PageID: Integer): Boolean;
begin
  Result := False;
  // Ignorer la page de chemin réseau si mode local sélectionné
  if (PageID = DatabasePathPage.ID) and DatabaseModePage.Values[0] then
    Result := True;
end;

procedure CurStepChanged(CurStep: TSetupStep);
begin
  if CurStep = ssPostInstall then
  begin
    CreateConfigurationFile();
    CreateLauncher();
    SetupDirectoryPermissions();
  end;
end;

procedure CreateConfigurationFile();
var
  ConfigContent: TArrayOfString;
  ConfigPath: string;
  I: Integer;
begin
  ConfigPath := ExpandConstant('{app}\unimastock.properties');
  
  SetArrayLength(ConfigContent, 20);
  I := 0;
  
  ConfigContent[I] := '# Configuration UnimaStock - Générée par l''installateur'; Inc(I);
  ConfigContent[I] := '# ' + GetDateTimeString('dd/mm/yyyy hh:nn:ss', #0, #0); Inc(I);
  ConfigContent[I] := ''; Inc(I);
  ConfigContent[I] := '# Version de l''application'; Inc(I);
  ConfigContent[I] := 'app.version=1.0.0'; Inc(I);
  ConfigContent[I] := ''; Inc(I);
  
  if DatabaseModePage.Values[0] then
  begin
    // Mode local
    ConfigContent[I] := '# Configuration Base de Données - Mode Local'; Inc(I);
    ConfigContent[I] := 'mode.stockage=LOCAL'; Inc(I);
    ConfigContent[I] := 'db.path=database/stock.db'; Inc(I);
    ConfigContent[I] := 'db.type=sqlite'; Inc(I);
  end
  else
  begin
    // Mode réseau
    ConfigContent[I] := '# Configuration Base de Données - Mode Réseau'; Inc(I);
    ConfigContent[I] := 'mode.stockage=RESEAU'; Inc(I);
    ConfigContent[I] := 'db.path=' + DatabasePathPage.Values[0] + '\UnimaStock\stock.db'; Inc(I);
    ConfigContent[I] := 'db.type=sqlite'; Inc(I);
    ConfigContent[I] := 'reseau.chemin=' + DatabasePathPage.Values[0]; Inc(I);
  end;
  
  Inc(I);
  ConfigContent[I] := ''; Inc(I);
  ConfigContent[I] := '# Configuration des factures'; Inc(I);
  ConfigContent[I] := 'factures.path=factures/'; Inc(I);
  
  SaveStringsToFile(ConfigPath, ConfigContent, False);
end;

procedure CreateLauncher();
var
  LauncherContent: TArrayOfString;
  LauncherPath: string;
  I: Integer;
begin
  LauncherPath := ExpandConstant('{app}\UnimaStock.bat');
  
  SetArrayLength(LauncherContent, 35);
  I := 0;
  
  LauncherContent[I] := '@echo off'; Inc(I);
  LauncherContent[I] := 'title UnimaStock v1.0.0 - UNIMATICA'; Inc(I);
  LauncherContent[I] := 'cd /d "%~dp0"'; Inc(I);
  LauncherContent[I] := ''; Inc(I);
  LauncherContent[I] := 'echo ========================================'; Inc(I);
  LauncherContent[I] := 'echo       UNIMASTOCK v1.0.0 - Demarrage'; Inc(I);
  LauncherContent[I] := 'echo ========================================'; Inc(I);
  LauncherContent[I] := 'echo.'; Inc(I);
  LauncherContent[I] := ''; Inc(I);
  LauncherContent[I] := 'REM Verifier si Java est installe'; Inc(I);
  LauncherContent[I] := 'java -version >nul 2>&1'; Inc(I);
  LauncherContent[I] := 'if %errorlevel% neq 0 ('; Inc(I);
  LauncherContent[I] := '    echo ERREUR: Java n''est pas installe ou non trouve dans le PATH'; Inc(I);
  LauncherContent[I] := '    echo Veuillez installer Java 17 ou superieur'; Inc(I);
  LauncherContent[I] := '    echo.'; Inc(I);
  LauncherContent[I] := '    pause'; Inc(I);
  LauncherContent[I] := '    exit /b 1'; Inc(I);
  LauncherContent[I] := ')'; Inc(I);
  LauncherContent[I] := ''; Inc(I);
  LauncherContent[I] := 'REM Creer les dossiers necessaires'; Inc(I);
  LauncherContent[I] := 'if not exist "factures" mkdir factures'; Inc(I);
  LauncherContent[I] := 'if not exist "logs" mkdir logs'; Inc(I);
  LauncherContent[I] := ''; Inc(I);
  LauncherContent[I] := 'REM Lancer UnimaStock'; Inc(I);
  LauncherContent[I] := 'echo Lancement d''UnimaStock...'; Inc(I);
  LauncherContent[I] := 'echo.'; Inc(I);
  LauncherContent[I] := 'java -jar ' + ExpandConstant('{#MyAppJarName}'); Inc(I);
  LauncherContent[I] := ''; Inc(I);
  LauncherContent[I] := 'REM En cas d''erreur'; Inc(I);
  LauncherContent[I] := 'if %errorlevel% neq 0 ('; Inc(I);
  LauncherContent[I] := '    echo.'; Inc(I);
  LauncherContent[I] := '    echo ERREUR: Impossible de lancer l''application'; Inc(I);
  LauncherContent[I] := '    echo Code d''erreur: %errorlevel%'; Inc(I);
  LauncherContent[I] := '    echo.'; Inc(I);
  LauncherContent[I] := '    pause'; Inc(I);
  LauncherContent[I] := ')'; Inc(I);
  
  SaveStringsToFile(LauncherPath, LauncherContent, False);
end;

procedure SetupDirectoryPermissions();
begin
  // Donner les permissions complètes aux dossiers de données
  // Ceci est important pour que l'application puisse écrire dans ces dossiers
end;