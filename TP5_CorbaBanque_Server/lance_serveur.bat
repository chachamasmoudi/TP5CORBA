@echo off
echo Démarrage du serveur CORBA Banque...
java -cp "target/classes" -Dorg.omg.CORBA.ORBInitialPort=1050 -Dorg.omg.CORBA.ORBInitialHost=localhost tn.univ.Corba.Main
pause