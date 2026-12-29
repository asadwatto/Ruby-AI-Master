@echo off
title Building AD_AI_Studio_PC.exe + AD_AI_Admin_Pro.exe
cd /d "%~dp0"
python -m pip install flask requests pywebview pyinstaller
python -m PyInstaller --noconfirm --onefile --windowed --name AD_AI_Studio_PC --icon app_icon.ico --add-data "pc_studio_ui.html;." --add-data "AD_AI_Admin_Panel.html;." pc_adai_studio.py
echo.
echo DONE! Check dist\AD_AI_Studio_PC.exe
pause
