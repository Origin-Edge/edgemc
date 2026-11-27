@echo off
title EdgeMC Network Master Launcher
echo ========================================
echo    EDGEMC NETWORK BASLATILIYOR...
echo ========================================
start "EdgeMC - Velocity Proxy" cmd /k "cd /d %~dp0velocity && java -Xms512M -Xmx1024M -jar velocity.jar"
timeout /t 2 /nobreak >nul
start "EdgeMC - Lobi" cmd /k "cd /d %~dp0lobby && java -Xms1024M -Xmx2048M -XX:+UseG1GC -jar paper.jar --nogui"
timeout /t 2 /nobreak >nul
start "EdgeMC - SMP" cmd /k "cd /d %~dp0smp && java -Xms2048M -Xmx4096M -XX:+UseG1GC -jar paper.jar --nogui"
timeout /t 2 /nobreak >nul
start "EdgeMC - KitPvP" cmd /k "cd /d %~dp0kitpvp && java -Xms1024M -Xmx2048M -XX:+UseG1GC -jar paper.jar --nogui"
echo.
echo Tum sunucular ayri pencerelerde baslatildi!
echo Baglanti IP: localhost:25565
pause
