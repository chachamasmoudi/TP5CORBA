@echo off
title CORBA TNAMESERV
cd /d "C:\Program Files\Java\jdk1.8.0_151\bin"
echo === SERVICE DE NOMS CORBA ===
echo Le service de noms CORBA démarre sur le port 900...
echo Ne fermez pas cette fenêtre !
tnameserv -ORBInitialPort 1050
pause