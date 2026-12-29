@echo off
title AsadMods - AD AI Studio PC Launcher
cd /d "%~dp0"
python -m pip install --quiet flask requests pywebview >nul 2>&1
python pc_adai_studio.py
pause
